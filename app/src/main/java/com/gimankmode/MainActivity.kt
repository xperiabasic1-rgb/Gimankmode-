package com.gimankmode

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var rootStatus: TextView
    private lateinit var packageStatus: TextView
    private lateinit var serviceStatus: TextView
    private lateinit var apiStatus: TextView
    private lateinit var aospStatus: TextView
    private lateinit var runtimeStatus: TextView
    private lateinit var cpuStatus: TextView
    private lateinit var telemetryState: TextView
    private lateinit var gameStatus: TextView
    private val gameSessionMonitor by lazy { GameSessionMonitor(this) }
    private val preferences by lazy { getSharedPreferences("gimankmode", MODE_PRIVATE) }
    private var selectedGamePackage: String? = null

    private val telemetrySampler = TelemetrySampler()
    private val gpuTelemetrySampler = GpuTelemetrySampler()
    private val telemetryHandler = Handler(Looper.getMainLooper())
    private val telemetryTick = object : Runnable {
        override fun run() { updateTelemetry(); telemetryHandler.postDelayed(this, 1000L) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF101114.toInt()
        window.navigationBarColor = 0xFF101114.toInt()
        selectedGamePackage = preferences.getString("selected_game_package", null)
        buildScreen()
        refreshBasicDiagnostics()
    }

    override fun onResume() { super.onResume(); telemetryHandler.removeCallbacks(telemetryTick); telemetryHandler.post(telemetryTick) }
    override fun onPause() { telemetryHandler.removeCallbacks(telemetryTick); super.onPause() }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(0xFF101114.toInt()) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }
        scroll.addView(content)
        content.addView(text("GimankMode", 30f, 0xFFFFFFFF.toInt()).apply {
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        content.addView(text("OPLUS GAME ASSISTANT · AOSP COMPATIBILITY", 11f, 0xFF8F929B.toInt()).apply {
            setPadding(0, dp(5), 0, dp(22))
        })
        section("DEVICE", Build.MANUFACTURER + " " + Build.MODEL + "\nAndroid " +
            Build.VERSION.RELEASE + " · SDK " + Build.VERSION.SDK_INT + "\nBuild: " + Build.DISPLAY)
        cpuStatus = text("CPU  —", 24f, 0xFFFFFFFF.toInt())
        telemetryState = text("GPU: probing read-only sysfs…\nFPS: N/A · no verified per-game frame source", 13f, 0xFFB7BAC3.toInt())
        val telemetryCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            setBackgroundColor(0xFF1B1D22.toInt())
        }
        telemetryCard.addView(text("LIVE TELEMETRY", 11f, 0xFF8EAFFF.toInt()).apply { typeface = Typeface.DEFAULT_BOLD })
        telemetryCard.addView(cpuStatus, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        telemetryCard.addView(telemetryState, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        telemetryCard.addView(text("CPU uses /proc/stat. GPU reads only known sysfs nodes when exposed by the kernel. FPS is not inferred from display refresh rate.", 11f, 0xFF9699A2.toInt()).apply { setPadding(0, dp(10), 0, 0) })
        content.addView(telemetryCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        gameStatus = text("No game selected.", 14f, 0xFFE7E7EA.toInt())
        sectionView("GAME SESSION", gameStatus)
        content.addView(Button(this).apply {
            text = "SELECT GAME"
            setOnClickListener { showGamePicker() }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(8) })
        content.addView(Button(this).apply {
            text = "GRANT USAGE ACCESS"
            setOnClickListener { openUsageAccessSettings() }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(12) })

        packageStatus = text("Scanning installed OEM packages…", 14f, 0xFFE7E7EA.toInt())
        sectionView("OEM COMPONENTS", packageStatus)
        serviceStatus = text("Service inventory not scanned yet.", 14f, 0xFFE7E7EA.toInt())
        sectionView("ANDROID SERVICES", serviceStatus)
        apiStatus = text("Framework API scan not run yet.", 14f, 0xFFE7E7EA.toInt())
        sectionView("OPLUS FRAMEWORK API", apiStatus)
        aospStatus = text("AOSP capability scan not run yet.", 14f, 0xFFE7E7EA.toInt())
        sectionView("AOSP COMPATIBILITY", aospStatus)
        runtimeStatus = text("Oplus component inventory not scanned yet.", 14f, 0xFFE7E7EA.toInt())
        sectionView("OPLUS RUNTIME COMPONENTS", runtimeStatus)
        rootStatus = text("Root status has not been checked.", 14f, 0xFFE7E7EA.toInt())
        sectionView("KERNELSU / ROOT", rootStatus)

        content.addView(Button(this).apply {
            text = "SCAN DEVICE"
            setOnClickListener { refreshBasicDiagnostics() }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18) })
        content.addView(Button(this).apply {
            text = "CHECK ROOT ACCESS"
            setOnClickListener { checkRoot() }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8) })
        content.addView(text(
            "Engineering diagnostic build, not the original Oplus UI port. CPU and any exposed GPU sysfs values are read-only; per-game FPS, overlay, and game controls are not implemented. No performance settings are changed.",
            12f, 0xFF9699A2.toInt()
        ).apply { setPadding(0, dp(18), 0, 0) })
        setContentView(scroll)
    }

    private fun updateTelemetry() {
        val sample = telemetrySampler.sampleCpu()
        cpuStatus.text = sample.utilizationPercent?.let { "CPU  " + String.format(java.util.Locale.US, "%.1f", it) + "%" } ?: "CPU  —"
        val frequency = sample.frequencySummary ?: "frequency N/A"
        val gpu = gpuTelemetrySampler.sample()
        val gpuLoad = gpu.loadPercent?.let { "$it%" } ?: "N/A"
        val gpuClock = gpu.frequencyMhz?.let { "$it MHz" } ?: "N/A"
        telemetryState.text = "CPU " + frequency + " · " + sample.status +
            "\nGPU load: $gpuLoad · clock: $gpuClock" +
            "\nGPU source: " + gpu.source + " · " + gpu.status +
            "\nFPS: N/A · no verified per-game frame source"
        updateGameSession()
    }

    private fun showGamePicker() {
        val games = try {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
                .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        } catch (_: Exception) { emptyList() }

        if (games.isEmpty()) {
            gameStatus.text = "No launchable apps found."
            return
        }
        val labels = games.map { packageManager.getApplicationLabel(it).toString() }.toTypedArray()
        val current = games.indexOfFirst { it.packageName == selectedGamePackage }
        AlertDialog.Builder(this)
            .setTitle("Select a game")
            .setSingleChoiceItems(labels, current) { dialog, which ->
                selectedGamePackage = games[which].packageName
                preferences.edit().putString("selected_game_package", selectedGamePackage).apply()
                dialog.dismiss()
                updateGameSession()
            }
            .setNegativeButton("CANCEL", null)
            .setNeutralButton("CLEAR") { _, _ ->
                selectedGamePackage = null
                preferences.edit().remove("selected_game_package").apply()
                updateGameSession()
            }
            .show()
    }

    private fun openUsageAccessSettings() {
        try {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        } catch (_: Exception) {
            gameStatus.text = "Usage Access settings are unavailable on this ROM."
        }
    }

    private fun updateGameSession() {
        val state = gameSessionMonitor.inspect(selectedGamePackage)
        val label = selectedGamePackage?.let { pkg ->
            try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }
            catch (_: Exception) { pkg }
        } ?: "No game selected"
        gameStatus.text = "$label\n" + state.detail +
            if (!state.hasAccess) "\nTap GRANT USAGE ACCESS, then enable GimankMode." else ""
    }

    private fun section(title: String, body: String) {
        sectionView(title, text(body, 14f, 0xFFE7E7EA.toInt()))
    }

    private fun sectionView(title: String, body: View) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            setBackgroundColor(0xFF1B1D22.toInt())
        }
        card.addView(text(title, 11f, 0xFF8EAFFF.toInt()).apply { typeface = Typeface.DEFAULT_BOLD })
        card.addView(body, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun text(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.START
    }

    private fun refreshBasicDiagnostics() {
        val matches = try {
            @Suppress("DEPRECATION")
            packageManager.getInstalledPackages(PackageManager.GET_META_DATA)
                .map { it.packageName }
                .filter { name ->
                    val n = name.lowercase()
                    n.contains("oplus") || n.contains("oppo") || n.contains("coloros") ||
                        n.contains("gamespace") || n.contains("heytap")
                }.distinct().sorted()
        } catch (_: Exception) { emptyList() }
        packageStatus.text = if (matches.isEmpty()) {
            "No matching OEM packages were visible to this app. This does not prove the services are absent."
        } else matches.joinToString("\n")
        apiStatus.text = probeFrameworkClasses()
        aospStatus.text = AospCapabilityProbe.inspect(this).joinToString("\n\n") { item ->
            "${item.state}  ${item.name}\n${item.detail}"
        }
        runtimeStatus.text = OplusRuntimeProbe.inspect(this)

        serviceStatus.text = "Reading Android service registry…"
        Thread {
            val result = runCommand(listOf("sh", "-c", "service list"), 2500)
            runOnUiThread {
                serviceStatus.text = if (result.isBlank()) {
                    "Service listing unavailable on this build."
                } else {
                    val lines = result.lineSequence().filter { line ->
                        val n = line.lowercase()
                        n.contains("oplus") || n.contains("oppo") || n.contains("color") ||
                            n.contains("game") || n.contains("power") || n.contains("thermal")
                    }.take(35).toList()
                    if (lines.isEmpty()) "No Oplus / game-related service names found in filtered listing."
                    else lines.joinToString("\n")
                }
            }
        }.start()
    }

    private fun probeFrameworkClasses(): String {
        val candidates = listOf(
            "com.oplus.content.OplusFeatureConfigManager",
            "com.oplus.os.OplusBuild",
            "com.oplus.inner.view.ViewWrapper",
            "com.oplus.colorx.IColorxCallBack",
            "com.oplus.cosa.gamemanagersdk.ICosaGameSdkService",
            "com.oplus.os.IOplusPowerManager"
        )
        return candidates.joinToString("\n") { name ->
            try {
                Class.forName(name, false, classLoader)
                "PRESENT  $name"
            } catch (_: ClassNotFoundException) {
                "MISSING  $name"
            } catch (_: SecurityException) {
                "BLOCKED  $name"
            } catch (_: LinkageError) {
                "LINKAGE ERROR  $name"
            } catch (_: Throwable) {
                "UNKNOWN  $name"
            }
        } + "\n\nClass visibility only; this does not prove a Binder service or feature is usable."
    }

    private fun checkRoot() {
        rootStatus.text = "Checking whether KernelSU / su grants access…"
        Thread {
            val result = runCommand(listOf("su", "-c", "id"), 5000)
            runOnUiThread {
                rootStatus.text = when {
                    result.contains("uid=0") ->
                        "Root available: " + result + "\nThis app only checked access; it has not changed the system."
                    result.isBlank() ->
                        "No root response. Check KernelSU manager and its permission prompt."
                    else -> "Root not confirmed: " + result
                }
            }
        }.start()
    }

    private fun runCommand(command: List<String>, timeoutMs: Long): String {
        return try {
            val process = ProcessBuilder(command).redirectErrorStream(true).start()
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly()
                return ""
            }
            BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
        } catch (_: Exception) { "" }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
