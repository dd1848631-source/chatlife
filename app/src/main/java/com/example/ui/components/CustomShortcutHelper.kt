package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import java.io.File

/**
 * Pins a real Home-Screen shortcut icon for ChatVibe using the user's custom gallery photo Bitmap.
 *
 * Note: Android OS forbids replacing the main app-drawer launcher icon with arbitrary runtime
 * gallery images, so pinned shortcuts are the official Android way to display a user's own
 * custom photo right on the Home Screen.
 */
object CustomShortcutHelper {

    private const val SHORTCUT_ID = "chatvibe_custom_vip_icon"

    fun pinCustomIconShortcut(
        context: Context,
        label: String,
        imagePath: String?,
        onResult: (ok: Boolean, message: String) -> Unit
    ) {
        if (imagePath.isNullOrBlank()) {
            onResult(false, "Pehle apna photo select karein.")
            return
        }
        val file = File(imagePath)
        if (!file.exists() || file.length() <= 0L) {
            onResult(false, "Custom photo file nahi mili, dobara photo lagayein.")
            return
        }
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            onResult(false, "Aapka launcher custom home-screen shortcuts support nahi karta.")
            return
        }

        val bitmap = runCatching { buildGoldFramedIcon(file) }.getOrNull()
        if (bitmap == null) {
            onResult(false, "Photo icon banane mein error aaya.")
            return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val shortcut = ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel(label.ifBlank { "ChatVibe" }.take(20))
            .setLongLabel("$label VIP")
            .setIcon(IconCompat.createWithBitmap(bitmap))
            .setIntent(launchIntent)
            .build()

        val pinned = runCatching {
            ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        }.getOrDefault(false)

        if (pinned) {
            onResult(true, "Home screen popup khula hai — 'Add' tap karke apna photo icon bahar lagayein!")
        } else {
            onResult(false, "Shortcut pin request start nahi ho paya.")
        }
    }

    private fun buildGoldFramedIcon(file: File): Bitmap {
        val raw = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Unable to decode image file")
        val targetSize = 256
        val minEdge = minOf(raw.width, raw.height)
        val srcLeft = (raw.width - minEdge) / 2
        val srcTop = (raw.height - minEdge) / 2
        val cropped = Bitmap.createBitmap(raw, srcLeft, srcTop, minEdge, minEdge)
        val scaled = Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)

        val output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val corner = targetSize * 0.24f
        val rect = RectF(6f, 6f, targetSize - 6f, targetSize - 6f)

        canvas.drawRoundRect(rect, corner, corner, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, Rect(0, 0, targetSize, targetSize), rect, paint)
        paint.xfermode = null

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = android.graphics.Color.parseColor("#FFFFB300")
        }
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        if (cropped !== raw) cropped.recycle()
        if (scaled !== cropped && scaled !== raw) scaled.recycle()
        raw.recycle()
        return output
    }
}
