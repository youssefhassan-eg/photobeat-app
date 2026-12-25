package com.photobeat.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import com.photobeat.app.domain.effects.EffectSpecs
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.engine.effects.PhotoStyler
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * Decodes photos at the size the video actually needs, applies the EXIF rotation so portrait
 * photos never come out sideways, and keeps the memory cost predictable: a 12 megapixel photo
 * never becomes a 48 megabyte bitmap.
 */
@UnstableApi
class ExifScaledBitmapLoader(
    private val context: Context,
    private val maxDimensionPx: Int,
    /** When set, the photo is drawn with the user's chosen look at the video size. */
    private val videoWidth: Int = 0,
    private val videoHeight: Int = 0,
    private val settings: AppSettings? = null
) : BitmapLoader {

    override fun supportsMimeType(mimeType: String): Boolean = mimeType.startsWith("image/")

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> {
        val bitmap = try {
            decorate(decode(ByteArrayInputStream(data), data.size.toLong()))
        } catch (error: Exception) {
            androidx.core.graphics.createBitmap(2, 2)
        }
        return Futures.immediateFuture(bitmap)
    }

    override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
        val bitmap = try {
            decorate(
                context.contentResolver.openInputStream(uri)?.use { stream -> decode(stream, -1L) }
                    ?: androidx.core.graphics.createBitmap(2, 2)
            )
        } catch (error: Exception) {
            androidx.core.graphics.createBitmap(2, 2)
        }
        return Futures.immediateFuture(bitmap)
    }

    /** Applies the look, if the user chose one; an untouched photo costs nothing extra. */
    private fun decorate(bitmap: Bitmap): Bitmap {
        val chosen = settings ?: return bitmap
        if (videoWidth <= 0 || videoHeight <= 0) return bitmap
        val spec = EffectSpecs.forSettings(chosen)
        if (spec.isNeutral) return bitmap
        return PhotoStyler.style(bitmap, spec, videoWidth, videoHeight)
    }

    private fun decode(stream: InputStream, length: Long): Bitmap {
        val bytes = stream.readBytes()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalArgumentException("not an image")
        }
        // Longest side only: a 4000x3000 photo must come down, not stay at 48 megabytes.
        var sample = 1
        val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (longestSide / (sample * 2) >= maxDimensionPx) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?: throw IllegalArgumentException("could not decode image")
        val rotation = try {
            val exif = ExifInterface(ByteArrayInputStream(bytes))
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (error: Exception) {
            0f
        }
        if (rotation == 0f) return decoded
        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated != decoded) decoded.recycle()
        return rotated
    }
}
