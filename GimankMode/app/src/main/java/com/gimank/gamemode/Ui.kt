package com.gimank.gamemode

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.TextView
import java.util.concurrent.Executors

val ACCENT = Color.parseColor("#2F7BFF")
val DARK = Color.parseColor("#F217191F")
val TILE = Color.parseColor("#1D1D22")

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()

object Root {
    private val pool = Executors.newSingleThreadExecutor()
    fun exec(cmd: String): Pair<Boolean, String> = try {
        val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText().trim()
        (p.waitFor() == 0) to out
    } catch (e: Exception) { false to (e.message ?: "su tidak ada") }
    fun run(cmd: String, done: (Boolean, String) -> Unit = { _, _ -> }) =
        pool.execute { val r = exec(cmd); done(r.first, r.second) }
}

fun Context.button(text: String, on: Boolean = false, click: (TextView) -> Unit) = TextView(this).apply {
    this.text = text
    gravity = Gravity.CENTER
    typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    skin(this, on)
    setOnTouchListener { v, e ->
        val s = if (e.action == MotionEvent.ACTION_DOWN) 0.9f else 1f
        if (e.action != MotionEvent.ACTION_MOVE) v.animate().scaleX(s).scaleY(s).setDuration(100).start()
        false
    }
    setOnClickListener {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        click(this)
    }
}

fun skin(v: TextView, on: Boolean) {
    v.setTextColor(Color.WHITE)
    v.background = GradientDrawable().apply {
        setColor(if (on) ACCENT else Color.parseColor("#1FFFFFFF"))
        cornerRadius = v.context.dp(12).toFloat()
    }
}
