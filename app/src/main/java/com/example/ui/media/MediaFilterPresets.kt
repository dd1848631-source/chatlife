package com.example.ui.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * 18 free, Instagram/Snapchat-grade live camera & photo filters powered by Android
 * ColorMatrix (applied on GPU during preview AND baked into exported JPEGs).
 */
data class MediaFilterPreset(
    val id: String,
    val name: String,
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    val brightness: Float = 0f,
    val warmth: Float = 0f,
    val fade: Float = 0f,
    val vignette: Float = 0f,
    val tintHex: Long? = null,
    val tintAlpha: Float = 0f,
    val isSepia: Boolean = false
)

data class MediaAdjustments(
    val brightness: Float = 0f,   // -0.4..0.4
    val contrast: Float = 1f,     // 0.6..1.6
    val saturation: Float = 1f,   // 0..2
    val warmth: Float = 0f,       // -0.4..0.4
    val fade: Float = 0f,         // 0..0.4
    val vignette: Float = 0f,     // 0..0.7
    val beautyGlow: Float = 0f,   // 0..0.5
    val rotationDeg: Int = 0,     // 0, 90, 180, 270
    val flipHorizontal: Boolean = false
)

data class EditorTextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val colorArgb: Int = android.graphics.Color.WHITE,
    val hasBackgroundPill: Boolean = true,
    val sizeSp: Float = 24f,
    val fontStyleId: String = "poppins",
    val normX: Float = 0.5f,
    val normY: Float = 0.4f
)

data class EditorStickerOverlay(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String,
    val sizeSp: Float = 44f,
    val normX: Float = 0.5f,
    val normY: Float = 0.55f
)

data class DrawStroke(
    val points: List<Pair<Float, Float>>, // normalized 0..1 coordinates
    val colorArgb: Int,
    val strokeWidthNorm: Float = 0.012f
)

object MediaFilterCatalog {

    val filters: List<MediaFilterPreset> = listOf(
        MediaFilterPreset("normal", "Normal"),
        MediaFilterPreset("vivid", "Vivid", saturation = 1.45f, contrast = 1.12f, brightness = 0.03f),
        MediaFilterPreset("bollywood", "Bollywood", saturation = 1.38f, contrast = 1.15f, warmth = 0.22f, vignette = 0.2f),
        MediaFilterPreset("warm_gold", "Golden", saturation = 1.25f, warmth = 0.30f, brightness = 0.04f),
        MediaFilterPreset("clarendon", "Clarendon", saturation = 1.32f, contrast = 1.25f, brightness = 0.05f, tintHex = 0xFF7DD3FC, tintAlpha = 0.08f),
        MediaFilterPreset("sunset", "Sunset", saturation = 1.3f, warmth = 0.28f, tintHex = 0xFFFB7185, tintAlpha = 0.16f, vignette = 0.18f),
        MediaFilterPreset("cinema", "Cinema", saturation = 0.92f, contrast = 1.22f, tintHex = 0xFF0E7490, tintAlpha = 0.14f, vignette = 0.32f),
        MediaFilterPreset("moody", "Moody", saturation = 0.72f, contrast = 1.25f, brightness = -0.07f, vignette = 0.42f),
        MediaFilterPreset("noir", "Noir B&W", saturation = 0f, contrast = 1.32f, brightness = -0.02f, vignette = 0.28f),
        MediaFilterPreset("sepia", "Sepia", isSepia = true, contrast = 1.08f, vignette = 0.22f),
        MediaFilterPreset("vintage", "90s Retro", saturation = 0.85f, warmth = 0.18f, fade = 0.18f, vignette = 0.25f),
        MediaFilterPreset("cyber", "Cyberpunk", saturation = 1.5f, contrast = 1.2f, tintHex = 0xFFC026D3, tintAlpha = 0.18f),
        MediaFilterPreset("pastel", "Soft Pink", saturation = 1.1f, brightness = 0.08f, fade = 0.12f, tintHex = 0xFFF472B6, tintAlpha = 0.14f),
        MediaFilterPreset("emerald", "Emerald", saturation = 1.22f, contrast = 1.1f, tintHex = 0xFF10B981, tintAlpha = 0.14f),
        MediaFilterPreset("arctic", "Arctic", saturation = 0.85f, brightness = 0.06f, warmth = -0.26f, tintHex = 0xFF38BDF8, tintAlpha = 0.12f),
        MediaFilterPreset("drama", "Drama", saturation = 0.65f, contrast = 1.42f, brightness = -0.05f, vignette = 0.35f),
        MediaFilterPreset("fade", "Matte Fade", saturation = 0.8f, contrast = 0.9f, fade = 0.24f),
        MediaFilterPreset("glow", "Soft Glow", saturation = 1.15f, contrast = 0.95f, brightness = 0.11f, fade = 0.08f)
    )

    val trendyStickers: List<String> = listOf(
        "🔥", "❤️", "✨", "🇮🇳", "🎶", "😍", "💯", "👑",
        "🌸", "🦋", "🎉", "🙏", "😎", "⚡", "🌟", "💫",
        "📍", "☀️", "🌙", "🎬", "🎧", "💃", "🕺", "📸"
    )

    val brushColors: List<Color> = listOf(
        Color.White,
        Color.Black,
        Color(0xFFFF2F68),
        Color(0xFFF59E0B),
        Color(0xFF10B981),
        Color(0xFF06B6D4),
        Color(0xFF3B82F6),
        Color(0xFF8B5CF6),
        Color(0xFFEC4899),
        Color(0xFFEAB308)
    )

    fun buildAndroidColorMatrix(
        filter: MediaFilterPreset,
        adj: MediaAdjustments = MediaAdjustments()
    ): ColorMatrix {
        val result = ColorMatrix()

        // Sepia base if needed
        if (filter.isSepia) {
            val sepia = ColorMatrix().apply { setSaturation(0f) }
            val sepiaScale = ColorMatrix(
                floatArrayOf(
                    1.0f, 0f, 0f, 0f, 0f,
                    0f, 0.95f, 0f, 0f, 0f,
                    0f, 0f, 0.82f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            sepia.postConcat(sepiaScale)
            result.postConcat(sepia)
        }

        // Saturation
        val sat = (filter.saturation * adj.saturation).coerceIn(0f, 2.5f)
        if (sat != 1f) {
            val satM = ColorMatrix().apply { setSaturation(sat) }
            result.postConcat(satM)
        }

        // Contrast + brightness + fade + warmth
        val contrast = (filter.contrast * adj.contrast).coerceIn(0.4f, 2.2f)
        val brightness = ((filter.brightness + adj.brightness + adj.beautyGlow * 0.25f) * 255f).coerceIn(-120f, 120f)
        val fadeLift = ((filter.fade + adj.fade) * 70f).coerceIn(0f, 65f)
        val warmth = (filter.warmth + adj.warmth).coerceIn(-0.6f, 0.6f)
        val rWarm = warmth * 42f
        val bWarm = -warmth * 42f
        val offset = (1f - contrast) * 128f + brightness + fadeLift

        val toneM = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, offset + rWarm,
                0f, contrast, 0f, 0f, offset,
                0f, 0f, contrast, 0f, offset + bWarm,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(toneM)
        return result
    }

    fun buildComposeColorMatrix(
        filter: MediaFilterPreset,
        adj: MediaAdjustments = MediaAdjustments()
    ): androidx.compose.ui.graphics.ColorMatrix {
        return androidx.compose.ui.graphics.ColorMatrix(buildAndroidColorMatrix(filter, adj).array)
    }

    /**
     * Bakes filters, adjustments, rotation, horizontal flip, vignette, tint,
     * freehand strokes, emoji stickers, and text overlays into a real JPEG file.
     */
    suspend fun exportEditedImage(
        context: Context,
        sourceUri: Uri,
        filter: MediaFilterPreset,
        adjustments: MediaAdjustments,
        strokes: List<DrawStroke>,
        texts: List<EditorTextOverlay>,
        stickers: List<EditorStickerOverlay>,
        prefix: String = "edited"
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val rawBitmap = decodeSampledBitmap(context, sourceUri, maxDim = 1440) ?: return@withContext null

            // Rotation / Flip transform
            val matrix = Matrix().apply {
                if (adjustments.rotationDeg % 360 != 0) {
                    postRotate(adjustments.rotationDeg.toFloat())
                }
                if (adjustments.flipHorizontal) {
                    postScale(-1f, 1f)
                }
            }
            val transformed = if (!matrix.isIdentity) {
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
            } else rawBitmap

            val out = Bitmap.createBitmap(transformed.width, transformed.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val w = out.width.toFloat()
            val h = out.height.toFloat()

            // Base filtered image
            val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(buildAndroidColorMatrix(filter, adjustments))
            }
            canvas.drawBitmap(transformed, 0f, 0f, imgPaint)

            // Filter tint overlay
            if (filter.tintHex != null && filter.tintAlpha > 0f) {
                val c = Color(filter.tintHex).copy(alpha = filter.tintAlpha).toArgb()
                canvas.drawColor(c)
            }

            // Beauty soft glow overlay
            if (adjustments.beautyGlow > 0.02f) {
                val glow = Color.White.copy(alpha = (adjustments.beautyGlow * 0.22f).coerceIn(0f, 0.16f)).toArgb()
                canvas.drawColor(glow)
            }

            // Vignette overlay
            val vig = (filter.vignette + adjustments.vignette).coerceIn(0f, 0.85f)
            if (vig > 0.02f) {
                val radius = maxOf(w, h) * 0.72f
                val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        w / 2f, h / 2f, radius,
                        intArrayOf(android.graphics.Color.TRANSPARENT, Color.Black.copy(alpha = vig).toArgb()),
                        floatArrayOf(0.42f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w, h, vigPaint)
            }

            // Freehand strokes
            strokes.forEach { stroke ->
                if (stroke.points.size >= 2) {
                    val path = Path()
                    val first = stroke.points.first()
                    path.moveTo(first.first * w, first.second * h)
                    for (i in 1 until stroke.points.size) {
                        val pt = stroke.points[i]
                        path.lineTo(pt.first * w, pt.second * h)
                    }
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        color = stroke.colorArgb
                        strokeWidth = stroke.strokeWidthNorm * minOf(w, h)
                    }
                    canvas.drawPath(path, p)
                }
            }

            // Emoji Stickers
            stickers.forEach { st ->
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = (st.sizeSp / 360f) * minOf(w, h)
                    textAlign = Paint.Align.CENTER
                }
                val fm = p.fontMetrics
                val cy = st.normY * h - (fm.descent + fm.ascent) / 2f
                canvas.drawText(st.emoji, st.normX * w, cy, p)
            }

            // Text Overlays
            texts.forEach { txt ->
                if (txt.text.isNotBlank()) {
                    val textPx = (txt.sizeSp / 360f) * minOf(w, h)
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = txt.colorArgb
                        textSize = textPx
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val maxWidth = (w * 0.84f).toInt().coerceAtLeast(100)
                    val layout = StaticLayout.Builder.obtain(txt.text, 0, txt.text.length, tp, maxWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .build()

                    val left = txt.normX * w - layout.width / 2f
                    val top = txt.normY * h - layout.height / 2f
                    if (txt.hasBackgroundPill) {
                        val padH = textPx * 0.45f
                        val padV = textPx * 0.28f
                        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (txt.colorArgb == android.graphics.Color.BLACK) {
                                android.graphics.Color.argb(210, 255, 255, 255)
                            } else {
                                android.graphics.Color.argb(170, 0, 0, 0)
                            }
                        }
                        canvas.drawRoundRect(
                            left - padH, top - padV,
                            left + layout.width + padH, top + layout.height + padV,
                            textPx * 0.4f, textPx * 0.4f, bgPaint
                        )
                    }
                    canvas.save()
                    canvas.translate(left, top)
                    layout.draw(canvas)
                    canvas.restore()
                }
            }

            val dir = File(context.filesDir, "studio_exports").apply { mkdirs() }
            val outFile = File(dir, "${prefix}_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                out.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                fos.flush()
            }
            if (transformed !== rawBitmap) rawBitmap.recycle()
            transformed.recycle()
            out.recycle()
            Uri.fromFile(outFile)
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (_: Exception) {
            null
        }
    }
}
