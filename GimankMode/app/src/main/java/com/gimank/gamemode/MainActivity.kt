package com.gimank.gamemode

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        val uri = data?.data ?: return
        if (request != 7 || result != RESULT_OK) return
        contentResolver.openInputStream(uri)?.use { input -> mascotFile().outputStream().use { input.copyTo(it) } }
        recreate()
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(DARK)
            setPadding(dp(32), dp(32), dp(32), dp(32))
        }
        box.addView(TextView(this).apply { text = "GIMANK MODE"; textSize = 32f; setTextColor(ACCENT); gravity = Gravity.CENTER })
        fun add(t: String, on: Boolean, f: () -> Unit) =
            box.addView(button(t, on) { f() }, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(16) })
        add("AKTIFKAN PANEL", true) {
            Root.run("appops set $packageName SYSTEM_ALERT_WINDOW allow") { ok, _ ->
                runOnUiThread {
                    if (ok) startForegroundService(Intent(this, PanelService::class.java))
                    else Toast.makeText(this, "Akses root ditolak. Izinkan di KernelSU.", Toast.LENGTH_LONG).show()
                }
            }
        }
        add("MATIKAN", false) { stopService(Intent(this, PanelService::class.java)) }
        val log = TextView(this).apply { setTextColor(android.graphics.Color.LTGRAY); textSize = 11f; setTextIsSelectable(true) }
        add("TES FITUR", false) {
            log.text = "mengetes..."
            kotlin.concurrent.thread {
                val report = listOf(
                    "id",
                    "cmd notification set_dnd off",
                    "cat /sys/devices/system/cpu/cpufreq/policy0/scaling_available_governors",
                    "cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
                    "dumpsys SurfaceFlinger --timestats -enable",
                    "dumpsys SurfaceFlinger --timestats -dump -maxlayers 1 | grep totalFrames",
                    "settings get secure accessibility_display_inversion_enabled",
                    "settings get system peak_refresh_rate"
                ).joinToString("\n\n") { val r = Root.exec(it); "[${if (r.first) "OK" else "GAGAL"}] $it\n${r.second.take(200)}" }
                runOnUiThread { log.text = report }
            }
        }
        box.addView(log, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        for (i in 0 until box.childCount) box.getChildAt(i).apply {
            alpha = 0f; translationY = dp(30).toFloat()
            animate().alpha(1f).translationY(0f).setStartDelay(i * 90L).setDuration(350)
        }
        add("PILIH MASKOT", false) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 7)
        }
        mascotView()?.let { box.addView(it, 0, LinearLayout.LayoutParams(dp(140), dp(140)).apply { bottomMargin = dp(12) }) }
        setContentView(ScrollView(this).apply { isFillViewport = true; setBackgroundColor(DARK); addView(box) })
    }
}
