package com.gimankmode

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * GimankMode reconstruction bootstrap.
 *
 * This screen is an original-source placeholder for integration work.
 * It is NOT claimed to be decompiled Oplus UI. Original layouts/assets
 * will replace these views after the private APK archive is analyzed.
 */
class GimankHomeActivity : Activity() {
    private val bg = 0xFF090A0C.toInt()
    private val panel = 0xFF17191D.toInt()
    private val primary = 0xFFF4F4F5.toInt()
    private val muted = 0xFF9A9DA6.toInt()
    private val accent = 0xFFFF3B30.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        setContentView(buildContent())
    }

    private fun buildContent(): View {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(root)

        root.addView(label("GIMANKMODE", 12f, accent, true))
        root.addView(label("Game Assistant", 30f, primary, true).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        root.addView(label("AOSP compatibility build · early reconstruction", 13f, muted, false))
        root.addView(space(22))

        val hero = card()
        hero.addView(label("GAME SPACE", 11f, accent, true))
        hero.addView(label("Your games,\none place.", 27f, primary, true).apply {
            setPadding(0, dp(10), 0, dp(8))
        })
        hero.addView(label("Game library integration is being prepared. Additions from the original Oplus package are not connected yet.", 13f, muted, false))
        hero.addView(space(16))
        hero.addView(action("OPEN GAME LIBRARY") {
            showMessage("Game library", "The original Oplus game database and launcher flow will be connected after APK reconstruction.")
        })
        root.addView(hero)

        root.addView(space(14))
        root.addView(label("ASSISTANT TOOLS", 12f, muted, true))
        root.addView(space(8))
        root.addView(toolCard("Performance overview", "CPU and GPU telemetry adapters are experimental; measured in-game FPS is not available yet.") {
            showMessage("Performance overview", "Read-only telemetry integration is in progress. No tuning or thermal controls are enabled.")
        })
        root.addView(space(9))
        root.addView(toolCard("Game sidebar", "Original in-game dock and floating panel integration is not connected yet.") {
            showMessage("Game sidebar", "The original GameDockService and floating-window flow still require OEM dependency analysis.")
        })
        root.addView(space(9))
        root.addView(toolCard("Game settings", "Compatibility and permission status.") {
            showMessage("Game settings", "AOSP compatibility settings will be added as each capability is verified.")
        })

        root.addView(space(18))
        root.addView(action("ENGINEERING DIAGNOSTICS") {
            startActivity(Intent(this, MainActivity::class.java))
        })
        root.addView(space(12))
        root.addView(label("BOOTSTRAP BUILD — NOT THE ORIGINAL OPLUS APK PORT. UI, assets and feature flows remain subject to reconstruction from the private source archive.", 11f, muted, false))
        return scroll
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(panel, dp(20))
    }

    private fun toolCard(title: String, detail: String, click: () -> Unit): View {
        val box = card()
        box.addView(label(title, 17f, primary, true))
        box.addView(label(detail, 12f, muted, false).apply { setPadding(0, dp(7), 0, dp(13)) })
        box.addView(action("OPEN") { click() })
        return box
    }

    private fun action(title: String, click: () -> Unit): TextView = TextView(this).apply {
        text = title
        textSize = 11f
        letterSpacing = 0.08f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(primary)
        background = rounded(0xFF292C32.toInt(), dp(12))
        setPadding(dp(14), dp(13), dp(14), dp(13))
        isClickable = true
        isFocusable = true
        setOnClickListener { click() }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun rounded(color: Int, radius: Int) =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }

    private fun showMessage(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
