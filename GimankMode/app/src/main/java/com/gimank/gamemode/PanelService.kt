package com.gimank.gamemode

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.view.animation.OvershootInterpolator
import android.widget.*
import kotlin.concurrent.thread

private const val GOV = "/sys/devices/system/cpu/cpufreq/policy*/scaling_governor"
private const val SAVE = "/data/local/tmp/gimank_gov"
private const val NORMAL = "for f in $GOV; do [ -f $SAVE ] && cat $SAVE > \$f; done; cmd power set-mode 0"

private const val KEYS = "back_gesture_inset_scale_left back_gesture_inset_scale_right one_handed_mode_enabled"
private const val LOCK = "for k in $KEYS; do f=/data/local/tmp/gimank_\$k; [ -f \$f ] || settings get secure \$k > \$f; settings put secure \$k 0; done; cmd statusbar send-disable-flag home recents statusbar-expansion notification-peek"
private const val UNLOCK = "cmd statusbar send-disable-flag none; for k in $KEYS; do f=/data/local/tmp/gimank_\$k; [ -f \$f ] || continue; v=\$(cat \$f); if [ \"\$v\" = null ]; then settings delete secure \$k; else settings put secure \$k \"\$v\"; fi; rm \$f; done"

class PanelService : Service() {
    private lateinit var wm: WindowManager
    private val main = Handler(Looper.getMainLooper())
    private var handle: View? = null
    private var panel: FrameLayout? = null
    private var cross: View? = null
    private var hud: TextView? = null
    private var stats = listOf<TextView>()
    private var info: TextView? = null
    private val on = mutableSetOf<String>()
    private var mode = "DINAMIS"
    private var busy = false
    private var music: MusicCard? = null
    private var filter = 0
    private val filters = listOf("Filter", "Inversi", "B/W")
    @Volatile private var alive = true

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WindowManager::class.java)
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("p", "Panel", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "p").setContentTitle("Gimank Mode aktif")
            .setSmallIcon(android.R.drawable.ic_media_play).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
        Root.run(UNLOCK) // jaga-jaga kalau app sebelumnya mati saat terkunci
        showHandle()
        Root.run("cmd notification allow_listener $packageName/$packageName.MediaListener")
        thread {
            val m = Monitor()
            while (alive) {
                if (panel != null || hud != null || pill != null) {
                    val s = m.read()
                    main.post { update(s) }
                }
                Thread.sleep(1000)
            }
        }
    }

    private fun update(s: Stats) {
        pillFps?.text = s.fps?.toString() ?: "FPS"
        stats.zip(listOf(s.fps, s.cpu, s.gpu)).forEach { (t, v) -> t.text = v?.toString() ?: "-" }
        val b = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = (b?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10
        val level = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        music?.refresh()
        info?.text = "$temp°C  ·  Baterai $level%"
        hud?.text = "FPS ${s.fps ?: "-"}  CPU ${s.cpu ?: "-"}%  GPU ${s.gpu ?: "-"}%  $temp°"
    }

    private fun params(w: Int, h: Int, g: Int, touch: Boolean = true, full: Boolean = false) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            (if (touch) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = g
        if (!touch) alpha = 0.8f
        if (full) {
            flags = flags or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            if (Build.VERSION.SDK_INT >= 30) {
                fitInsetsTypes = 0
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }
    }

    private var pill: View? = null
    private var pillFps: TextView? = null
    private var locked = false

    private fun showHandle() {
        if (handle != null) return
        val tab = TextView(this).apply {
            text = "›"; textSize = 16f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#D917191F"))
                val r = dp(10).toFloat()
                cornerRadii = floatArrayOf(0f, 0f, r, r, r, r, 0f, 0f)
            }
        }
        tab.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            v.systemGestureExclusionRects = listOf(Rect(0, 0, v.width, v.height))
        }
        tab.setOnClickListener { main.post { openPill() } }
        handle = tab
        wm.addView(tab, params(dp(16), dp(42), Gravity.TOP or Gravity.START, true, true).apply { y = dp(56) })
    }

    private fun hidePill() {
        pill?.let { wm.removeView(it) }
        pill = null; pillFps = null
    }

    private fun openPill() {
        if (pill != null || panel != null) return
        handle?.let { wm.removeView(it) }
        handle = null
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = round(Color.parseColor("#E617191F"), 18)
            setPadding(0, dp(4), 0, dp(4))
        }
        fun add(v: View) = box.addView(v, LinearLayout.LayoutParams(dp(36), dp(34)))
        val fps = label("FPS", 11f).apply { typeface = Typeface.MONOSPACE }
        fps.setOnClickListener {
            setHud(hud == null)
            hidePill(); showHandle()
        }
        pillFps = fps
        add(fps)
        add(Icon(this, false, false).apply { setOnClickListener { hidePill(); open() } })
        val lock = Icon(this, true, locked)
        lock.setOnClickListener { setLock(!locked) { lock.closed = locked; lock.invalidate() } }
        add(lock)
        box.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_OUTSIDE) { hidePill(); showHandle() }
            false
        }
        box.translationX = -dp(38).toFloat()
        box.animate().translationX(0f).setDuration(180)
        pill = box
        wm.addView(box, params(-2, -2, Gravity.TOP or Gravity.START).apply {
            flags = flags or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
            x = dp(6); y = dp(46)
        })
    }

    private fun setLock(on: Boolean, done: () -> Unit) {
        Root.run(if (on) LOCK else UNLOCK) { ok, out -> main.post {
            if (ok) { locked = on; done() }
            say(if (!ok) "Kunci gagal: ${out.take(120)}" else if (on) "Terkunci" else "Kunci dibuka")
        } }
    }

    private fun say(t: String) = main.post { Toast.makeText(this, t, Toast.LENGTH_SHORT).show() }

    private fun round(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun label(t: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
        text = t; textSize = size; setTextColor(color); gravity = Gravity.CENTER
    }

    private fun tile(glyph: String, name: String, active: Boolean, click: (TextView, TextView) -> Unit): View {
        val icon = label(glyph, 17f)
        val caption = label(name, 10f, Color.parseColor("#C9CDD6"))
        light(icon, active)
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            addView(caption)
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                icon.scaleX = 0.8f; icon.scaleY = 0.8f
                icon.animate().scaleX(1f).scaleY(1f).setDuration(180)
                click(icon, caption)
            }
        }
    }

    private fun light(v: TextView, active: Boolean) {
        v.background = round(if (active) ACCENT else Color.parseColor("#26FFFFFF"), 21)
    }

    private fun toggle(glyph: String, name: String, start: String, stop: String) = tile(glyph, name, name in on) { icon, _ ->
        val turnOn = name !in on
        Root.run(if (turnOn) start else stop) { ok, out ->
            main.post {
                if (ok) { if (turnOn) on.add(name) else on.remove(name); light(icon, turnOn) }
                else say("$name gagal: ${out.take(120)}")
            }
        }
    }

    private fun setCross(show: Boolean) {
        cross?.let { wm.removeView(it) }; cross = null
        if (!show) return
        cross = object : View(this) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.GREEN; strokeWidth = dp(2).toFloat() }
            override fun onDraw(c: Canvas) {
                val m = width / 2f
                val g = width / 8f
                c.drawLine(0f, m, m - g, m, p); c.drawLine(m + g, m, width.toFloat(), m, p)
                c.drawLine(m, 0f, m, m - g, p); c.drawLine(m, m + g, m, width.toFloat(), p)
            }
        }.also { wm.addView(it, params(dp(32), dp(32), Gravity.CENTER, false, true)) }
    }

    private fun setHud(show: Boolean) {
        hud?.let { wm.removeView(it) }; hud = null
        if (!show) return
        hud = TextView(this).apply {
            text = "membaca..."; setTextColor(Color.WHITE); typeface = Typeface.MONOSPACE; textSize = 12f
            skin(this, false); setTextColor(Color.WHITE)
            setPadding(dp(14), dp(5), dp(14), dp(5))
        }.also { wm.addView(it, params(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL, false)) }
    }

    private fun nextFilter() {
        filter = (filter + 1) % filters.size
        Root.run(filterCommand(filter)) { ok, out -> if (!ok) say("Filter gagal: ${out.take(120)}") }
    }

    private fun filterCommand(f: Int) =
        "settings put secure accessibility_display_inversion_enabled ${if (f == 1) 1 else 0} && " +
        "settings put secure accessibility_display_daltonizer 0 && " +
        "settings put secure accessibility_display_daltonizer_enabled ${if (f == 2) 1 else 0}"

    private fun close() {
        panel?.let { wm.removeView(it) }
        panel = null; stats = listOf(); info = null; music = null
        hud?.visibility = View.VISIBLE
        showHandle()
    }

    private fun open() {
        handle?.let { wm.removeView(it) }
        handle = null
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = round(Color.parseColor("#EB17191F"), 22)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        fun add(v: View, top: Int = 10) = card.addView(v, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) })

        val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date())
        val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        mascotView()?.let { head.addView(it, LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(10) }) }
        head.addView(label(time, 14f).apply { gravity = Gravity.START }, LinearLayout.LayoutParams(0, -2, 1f))
        val battery = label("", 12f, Color.parseColor("#C9CDD6"))
        info = battery
        head.addView(battery)
        add(head, 0)

        val row = LinearLayout(this)
        stats = listOf("FPS", "CPU %", "GPU %").map { name ->
            val value = label("-", 22f)
            row.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = round(Color.parseColor("#14FFFFFF"), 12)
                setPadding(0, dp(4), 0, dp(4))
                addView(value, LinearLayout.LayoutParams(-1, -2))
                addView(label(name, 9f, Color.parseColor("#8E95A3")), LinearLayout.LayoutParams(-1, -2))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
            value
        }
        add(row)

        val modes = LinearLayout(this)
        val all = mutableListOf<TextView>()
        listOf(
            Triple("SENYAP", "Hemat", "$NORMAL; cmd power set-mode 1"),
            Triple("DINAMIS", "Seimbang", NORMAL),
            Triple("X-MODE", "Turbo", "[ -f $SAVE ] || cat $GOV | head -1 > $SAVE; cmd power set-mode 0; for f in $GOV; do echo performance > \$f; done")
        ).forEach { (key, name, cmd) ->
            val b = button(name, key == mode) { v ->
                if (busy || key == mode) return@button
                busy = true
                Root.run(cmd) { ok, out -> main.post {
                    busy = false
                    if (ok) { mode = key; all.forEach { skin(it, it === v) } }
                    else say("$name gagal: ${out.take(120)}")
                } }
            }
            b.textSize = 11f
            all.add(b)
            modes.addView(b, LinearLayout.LayoutParams(0, dp(32), 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        add(modes)
        music = MusicCard(this).also { add(it.view); it.refresh() }

        fun line(vararg tiles: View) = add(LinearLayout(this).apply {
            tiles.forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
        })
        line(
            toggle("☾", "DND", "cmd notification set_dnd priority", "cmd notification set_dnd off"),
            toggle("●", "Rekam", "nohup screenrecord /sdcard/Movies/gimank_${System.currentTimeMillis()}.mp4 >/dev/null 2>&1 &", "pkill -INT screenrecord"),
            tile("▣", "Foto", false) { _, _ ->
                close()
                main.postDelayed({ Root.run("screencap -p /sdcard/Pictures/gimank_${System.currentTimeMillis()}.png") { ok, _ -> say(if (ok) "Tersimpan di Pictures" else "Foto gagal") } }, 500)
            },
            tile("◐", filters[filter], filter != 0) { icon, caption ->
                nextFilter(); light(icon, filter != 0); caption.text = filters[filter]
            }
        )
        line(
            toggle("120", "120 Hz", "settings put system peak_refresh_rate 120.0 && settings put system min_refresh_rate 120.0", "settings put system min_refresh_rate 0.0"),
            tile("✛", "Bidik", cross != null) { icon, _ -> setCross(cross == null); light(icon, cross != null) },
            tile("≡", "HUD", hud != null) { icon, _ -> setHud(hud == null); hud?.visibility = View.GONE; light(icon, hud != null) },
            tile("✕", "Tutup", false) { _, _ -> close() }
        )

        val root = FrameLayout(this)
        root.addView(ScrollView(this).apply { addView(card) }, FrameLayout.LayoutParams(dp(270), -2))
        root.setOnTouchListener { _, e -> if (e.action == MotionEvent.ACTION_OUTSIDE) close(); false }
        card.alpha = 0f; card.translationX = -dp(270).toFloat()
        card.animate().alpha(1f).translationX(0f).setDuration(240).setInterpolator(android.view.animation.DecelerateInterpolator())
        var downX = 0f
        card.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) downX = e.rawX
            if (e.action == MotionEvent.ACTION_UP && downX - e.rawX > dp(40)) close()
            true
        }
        hud?.visibility = View.GONE
        panel = root
        wm.addView(root, params(-2, -2, Gravity.TOP or Gravity.START).apply {
            flags = flags or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
            x = dp(8); y = dp(12)
        })
    }

    override fun onDestroy() {
        alive = false
        Root.run("dumpsys SurfaceFlinger --timestats -disable; $NORMAL; pkill -INT screenrecord; ${filterCommand(0)}")
        Root.run(UNLOCK)
        hidePill()
        setCross(false); setHud(false)
        listOf(panel, handle).forEach { v -> v?.let { wm.removeView(it) } }
        panel = null
        super.onDestroy()
    }
}

/** Ikon kotak-kotak atau gembok, digambar sendiri. */
class Icon(c: Context, private val isLock: Boolean, var closed: Boolean) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val u = width / 24f
        c.translate(0f, (height - width) / 2f)
        fun box(l: Float, t: Float, r: Float, b: Float) = c.drawRoundRect(l * u, t * u, r * u, b * u, u, u, p)
        p.style = Paint.Style.FILL
        p.color = if (isLock && closed) ACCENT else Color.WHITE
        if (!isLock) {
            box(6f, 6f, 11f, 13f); box(13f, 6f, 18f, 10f)
            box(6f, 15f, 11f, 18f); box(13f, 12f, 18f, 18f)
            return
        }
        box(6.5f, 11f, 17.5f, 19f)
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.8f * u
        c.drawArc(8.5f * u, 5f * u, 15.5f * u, 12f * u, 180f, 180f, false, p)
        c.drawLine(8.5f * u, 8.5f * u, 8.5f * u, 11f * u, p)
        if (closed) c.drawLine(15.5f * u, 8.5f * u, 15.5f * u, 11f * u, p)
    }
}
