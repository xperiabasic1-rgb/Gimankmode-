package com.gimank.gamemode

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.view.View
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var testLog: TextView

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        val uri = data?.data ?: return
        if (request != 7 || result != RESULT_OK) return
        contentResolver.openInputStream(uri)?.use { input ->
            mascotFile().outputStream().use { output -> input.copyTo(output) }
        }
        recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 15, 24)
        window.navigationBarColor = Color.rgb(12, 15, 24)
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 15, 24))
            setPadding(dp(18), dp(14), dp(18), dp(28))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        brand.addView(text("GIMANK", 27f, Color.WHITE, true))
        brand.addView(text("MODE  /  GAMING ASSISTANT", 11f, ACCENT, true))
        top.addView(brand)
        top.addView(text("● READY", 11f, Color.rgb(119, 207, 157), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = shape(Color.rgb(25, 48, 43), dp(20))
        })
        page.addView(top)

        // The selected mascot is used as a dashboard wallpaper, never as a profile/avatar.
        val hero = FrameLayout(this).apply {
            background = shape(Color.rgb(19, 31, 55), dp(22))
            clipToOutline = true
        }
        val wallpaper = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.58f
            val file = mascotFile()
            if (file.exists()) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 1200)
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                setImageBitmap(BitmapFactory.decodeFile(file.path, options))
            }
        }
        hero.addView(wallpaper, FrameLayout.LayoutParams(-1, -1))
        hero.addView(View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(10, 15, 26), Color.argb(165, 10, 18, 34), Color.argb(65, 10, 18, 34))
            )
        }, FrameLayout.LayoutParams(-1, -1))
        val heroContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        heroContent.addView(text("GAMING EXPERIENCE", 11f, Color.rgb(145, 190, 255), true))
        heroContent.addView(text("Main lebih fokus.\\nPerforma dalam kendali.", 23f, Color.WHITE, true).apply {
            setPadding(0, dp(9), 0, dp(8))
        })
        heroContent.addView(text("Dashboard GimankMode untuk perangkat Android.", 12f, Color.LTGRAY))
        hero.addView(heroContent, FrameLayout.LayoutParams(-1, -1))
        page.addView(hero, LinearLayout.LayoutParams(-1, dp(210)).apply { topMargin = dp(18) })

        val panelTitle = sectionTitle("KONTROL PANEL", "Kelola overlay game")
        page.addView(panelTitle, margin(top = 22, bottom = 10))

        val activate = actionButton("▶   AKTIFKAN PANEL", true)
        page.addView(activate, LinearLayout.LayoutParams(-1, dp(54)))
        activate.setOnClickListener {
            Root.run("appops set $packageName SYSTEM_ALERT_WINDOW allow") { ok, _ ->
                runOnUiThread {
                    if (ok) {
                        startForegroundService(Intent(this, PanelService::class.java))
                        Toast.makeText(this, "Panel GimankMode diaktifkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Akses root ditolak. Izinkan GimankMode di KernelSU.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        val secondary = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val stop = actionButton("MATIKAN", false)
        val choose = actionButton("PILIH MASKOT", false)
        secondary.addView(stop, LinearLayout.LayoutParams(0, dp(48), 1f).apply { rightMargin = dp(6) })
        secondary.addView(choose, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(6) })
        page.addView(secondary, margin(top = 10))
        stop.setOnClickListener {
            stopService(Intent(this, PanelService::class.java))
            Toast.makeText(this, "Panel dihentikan", Toast.LENGTH_SHORT).show()
        }
        choose.setOnClickListener {
            startActivityForResult(
                Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),
                7
            )
        }

        page.addView(sectionTitle("DEVICE OVERVIEW", "Informasi perangkat"), margin(top = 24, bottom = 10))
        val device = card(Color.rgb(22, 26, 38), dp(18)).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
        }
        device.addView(text("${Build.MANUFACTURER} ${Build.MODEL}", 16f, Color.WHITE, true))
        device.addView(text("Android ${Build.VERSION.RELEASE}  •  SDK ${Build.VERSION.SDK_INT}", 12f, Color.LTGRAY).apply {
            setPadding(0, dp(5), 0, dp(12))
        })
        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metrics.addView(metric("FPS", "Belum diukur"), LinearLayout.LayoutParams(0, -2, 1f))
        metrics.addView(metric("CPU / GPU", "Belum diukur"), LinearLayout.LayoutParams(0, -2, 1f))
        metrics.addView(metric("RAM", "Belum diukur"), LinearLayout.LayoutParams(0, -2, 1f))
        device.addView(metrics)
        device.addView(text("Metrik akan ditampilkan saat sumber pembacaan tersedia. Tidak memakai angka simulasi.", 10f, Color.GRAY).apply {
            setPadding(0, dp(12), 0, 0)
        })
        page.addView(device)

        page.addView(sectionTitle("TOOLS", "Pemeriksaan dan personalisasi"), margin(top = 24, bottom = 10))
        val toolsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val test = actionButton("▦   TES FITUR", false)
        val info = actionButton("⚙   INFO APLIKASI", false)
        toolsRow.addView(test, LinearLayout.LayoutParams(0, dp(48), 1f).apply { rightMargin = dp(6) })
        toolsRow.addView(info, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(6) })
        page.addView(toolsRow)
        info.setOnClickListener {
            Toast.makeText(this, "GimankMode • Universal Gaming Assistant", Toast.LENGTH_SHORT).show()
        }

        testLog = text("Hasil tes fitur akan muncul di sini.", 11f, Color.LTGRAY).apply {
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = shape(Color.rgb(20, 24, 34), dp(14))
            setTextIsSelectable(true)
        }
        page.addView(testLog, margin(top = 10))
        test.setOnClickListener { runFeatureTest() }

        page.addView(text("GIMANKMODE  •  BUILT FOR ANDROID", 10f, Color.GRAY, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(26), 0, 0)
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(page)
        }
        setContentView(scroll)
        page.alpha = 0f
        page.translationY = dp(16).toFloat()
        page.animate().alpha(1f).translationY(0f).setDuration(300).start()
    }

    private fun runFeatureTest() {
        testLog.text = "Menjalankan pemeriksaan..."
        thread {
            val commands = listOf(
                "id",
                "cmd notification set_dnd off",
                "cat /sys/devices/system/cpu/cpufreq/policy0/scaling_available_governors",
                "cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
                "dumpsys SurfaceFlinger --timestats -enable",
                "dumpsys SurfaceFlinger --timestats -dump -maxlayers 1 | grep totalFrames",
                "settings get secure accessibility_display_inversion_enabled",
                "settings get system peak_refresh_rate"
            )
            val report = commands.joinToString("\n\n") { command ->
                val result = Root.exec(command)
                "[${if (result.first) "OK" else "GAGAL"}] $command\n${result.second.take(200)}"
            }
            runOnUiThread { testLog.text = report }
        }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun card(color: Int, radius: Int) = LinearLayout(this).apply {
        background = shape(color, radius)
    }

    private fun shape(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun actionButton(label: String, primary: Boolean) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 13f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setTextColor(Color.WHITE)
        background = if (primary) {
            GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.rgb(35, 119, 255), Color.rgb(27, 83, 211))).apply {
                cornerRadius = dp(16).toFloat()
            }
        } else shape(Color.rgb(29, 34, 48), dp(15))
        isClickable = true
        isFocusable = true
        setOnTouchListener { view, event ->
            if (event.action == android.view.MotionEvent.ACTION_DOWN) view.animate().scaleX(.98f).scaleY(.98f).setDuration(80).start()
            if (event.action == android.view.MotionEvent.ACTION_UP || event.action == android.view.MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
            false
        }
    }

    private fun sectionTitle(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(title, 12f, Color.rgb(125, 169, 245), true))
        addView(text(subtitle, 11f, Color.GRAY).apply { setPadding(0, dp(3), 0, 0) })
    }

    private fun metric(title: String, value: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(8), dp(9), dp(4), dp(9))
        background = shape(Color.rgb(31, 38, 54), dp(11))
        addView(text(title, 10f, Color.rgb(151, 184, 239), true))
        addView(text(value, 10f, Color.WHITE).apply { setPadding(0, dp(4), 0, 0) })
    }

    private fun margin(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top); bottomMargin = dp(bottom) }
}
