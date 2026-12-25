package com.photobeat.app.engine.effects

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.photobeat.app.domain.effects.EffectSpec

/**
 * Draws the chosen look onto a photo. Everything here is one pass over one bitmap at the size
 * the video needs, so a filter costs a few milliseconds, not a second pass over the song.
 */
object PhotoStyler {

    private const val BACKDROP = 0xFF0D1117.toInt()
    private const val BORDER = 0xFFFFB300.toInt()

    fun style(source: Bitmap, spec: EffectSpec, width: Int, height: Int): Bitmap {
        val target = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(target)
        if (spec.circular || spec.cornerFraction > 0f) {
            canvas.drawColor(BACKDROP)
        }

        val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrixFor(spec))
        }
        val shape = shapePath(spec, width, height)

        val previousClip = if (shape != null) {
            canvas.save()
            canvas.clipPath(shape)
            true
        } else {
            false
        }
        drawCropped(canvas, source, width, height, photoPaint)
        if (previousClip) canvas.restore()

        if (spec.border && shape != null) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = maxOf(4f, width * 0.006f)
                color = BORDER
            }
            canvas.drawPath(shape, borderPaint)
        }
        if (spec.vignette) drawVignette(canvas, width, height)
        if (spec.gradient) drawGradient(canvas, width, height)
        return target
    }

    private fun matrixFor(spec: EffectSpec): ColorMatrix {
        val saturation = ColorMatrix().apply { setSaturation(spec.saturation) }
        val contrast = ColorMatrix(
            floatArrayOf(
                spec.contrast, 0f, 0f, 0f, (1f - spec.contrast) * 127.5f,
                0f, spec.contrast, 0f, 0f, (1f - spec.contrast) * 127.5f,
                0f, 0f, spec.contrast, 0f, (1f - spec.contrast) * 127.5f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val warmth = ColorMatrix(
            floatArrayOf(
                1f + spec.warmth, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f - spec.warmth, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        contrast.postConcat(saturation)
        warmth.postConcat(contrast)
        return warmth
    }

    private fun shapePath(spec: EffectSpec, width: Int, height: Int): Path? {
        if (spec.circular) {
            return Path().apply { addOval(RectF(0f, 0f, width.toFloat(), height.toFloat()), Path.Direction.CW) }
        }
        if (spec.cornerFraction > 0f) {
            val radius = minOf(width, height) * spec.cornerFraction
            return Path().apply {
                addRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), radius, radius, Path.Direction.CW)
            }
        }
        return null
    }

    private fun drawCropped(canvas: Canvas, bitmap: Bitmap, width: Int, height: Int, paint: Paint) {
        val scale = maxOf(width.toFloat() / bitmap.width, height.toFloat() / bitmap.height)
        val drawnWidth = bitmap.width * scale
        val drawnHeight = bitmap.height * scale
        val left = (width - drawnWidth) / 2f
        val top = (height - drawnHeight) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawnWidth, top + drawnHeight), paint)
    }

    private fun drawVignette(canvas: Canvas, width: Int, height: Int) {
        val radius = maxOf(width, height) * 0.75f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width / 2f,
                height / 2f,
                radius,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, 0x66000000),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun drawGradient(canvas: Canvas, width: Int, height: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(0x33FFB300, Color.TRANSPARENT, 0x33101722),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
