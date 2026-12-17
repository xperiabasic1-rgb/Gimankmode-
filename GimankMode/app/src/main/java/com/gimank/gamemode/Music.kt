package com.gimank.gamemode

import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.*

class MusicCard(private val c: Context) {
    private var controller: MediaController? = null
    private val art = ImageView(c).apply { scaleType = ImageView.ScaleType.CENTER_CROP; setBackgroundColor(Color.parseColor("#33FFFFFF")) }
    private val title = line(12f, Color.WHITE)
    private val artist = line(10f, Color.parseColor("#AEB4C0"))
    private val play = key("▶") {
        val t = controller?.transportControls
        if (controller?.playbackState?.state == PlaybackState.STATE_PLAYING) t?.pause() else t?.play()
    }

    val view = LinearLayout(c).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = GradientDrawable().apply { setColor(Color.parseColor("#14FFFFFF")); cornerRadius = c.dp(14).toFloat() }
        setPadding(c.dp(8), c.dp(6), c.dp(4), c.dp(6))
        visibility = View.GONE
        addView(art, LinearLayout.LayoutParams(c.dp(40), c.dp(40)))
        addView(LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            addView(title); addView(artist)
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = c.dp(8) })
        addView(key("◀◀") { controller?.transportControls?.skipToPrevious() })
        addView(play)
        addView(key("▶▶") { controller?.transportControls?.skipToNext() })
    }

    private fun line(size: Float, color: Int) = TextView(c).apply {
        textSize = size; setTextColor(color); maxLines = 1; ellipsize = TextUtils.TruncateAt.END
    }

    private fun key(glyph: String, click: () -> Unit) = TextView(c).apply {
        text = glyph; textSize = 12f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        minWidth = c.dp(32); minHeight = c.dp(36)
        setOnClickListener { click(); postDelayed({ refresh() }, 300) }
    }

    fun refresh() {
        val sessions = try {
            c.getSystemService(MediaSessionManager::class.java)
                .getActiveSessions(ComponentName(c, MediaListener::class.java))
        } catch (e: SecurityException) { emptyList<MediaController>() }
        controller = sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: sessions.firstOrNull()
        val meta = controller?.metadata
        val name = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
        view.visibility = if (name == null) View.GONE else View.VISIBLE
        if (meta == null || name == null) return
        title.text = name
        artist.text = meta.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
        art.setImageBitmap(meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART))
        play.text = if (controller?.playbackState?.state == PlaybackState.STATE_PLAYING) "❚❚" else "▶"
    }
}
