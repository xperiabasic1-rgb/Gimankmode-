package com.gimank.gamemode

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Outline
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import java.io.File

fun Context.mascotFile() = File(filesDir, "maskot")

/** Gambar maskot pilihan pengguna, dipotong bulat. Null kalau belum dipilih. */
fun Context.mascotView(): ImageView? {
    val path = mascotFile().takeIf { it.exists() }?.path ?: return null
    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, size)
    val opts = BitmapFactory.Options().apply { inSampleSize = maxOf(1, minOf(size.outWidth, size.outHeight) / 300) }
    val bitmap = BitmapFactory.decodeFile(path, opts) ?: return null
    return ImageView(this).apply {
        setImageBitmap(bitmap)
        scaleType = ImageView.ScaleType.CENTER_CROP
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, o: Outline) = o.setOval(0, 0, v.width, v.height)
        }
        clipToOutline = true
    }
}
