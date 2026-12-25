package com.photobeat.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.PhotoRef
import com.photobeat.app.domain.model.PlannedSlot
import com.photobeat.app.domain.schedule.AdaptiveScheduler
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sin

/** Generates the photos and the tone the instrumented tests use, so no assets are shipped. */
object TestMediaFactory {

    /**
     * Patterned photos, not flat colours: a zoom or a transition on a solid colour is
     * invisible, so a pixel comparison could never tell whether the effect ran.
     */
    fun photos(context: Context, count: Int): List<PhotoRef> {
        val colors = listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.MAGENTA)
        return (0 until count).map { index ->
            val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            val paint = android.graphics.Paint().apply { color = colors[index % colors.size] }
            canvas.drawRect(0f, 0f, 1080f, 1920f, paint)
            paint.color = Color.WHITE
            val step = 120
            var y = 0
            while (y < 1920) {
                var x = 0
                while (x < 1080) {
                    if (((x / step) + (y / step)) % 2 == 0) {
                        canvas.drawRect(x.toFloat(), y.toFloat(), (x + step).toFloat(), (y + step).toFloat(), paint)
                    }
                    x += step
                }
                y += step
            }
            val file = File(context.cacheDir, "test-photo-$index.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            PhotoRef(Uri.fromFile(file), file.name)
        }
    }

    fun slots(photos: List<PhotoRef>, songMs: Long): List<PlannedSlot> {
        val plan = AdaptiveScheduler.plan(
            photoCount = photos.size,
            songMs = songMs,
            beatsMs = emptyList(),
            beatConfident = false,
            settings = AppSettings()
        ) ?: error("plan refused")
        return plan.timings.mapIndexed { index, timing ->
            PlannedSlot(photos[index], timing.startMs, timing.durationMs, timing.zoomIn)
        }
    }

    /** A 440 Hz tone in a plain WAV file. */
    fun tone(context: Context, seconds: Int): Uri {
        val sampleRate = 44_100
        val total = sampleRate * seconds
        val data = ByteBuffer.allocate(total * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (index in 0 until total) {
            val value = (sin(2.0 * Math.PI * 440.0 * index / sampleRate) * 8_000).toInt().toShort()
            data.putShort(value)
        }
        val file = File(context.cacheDir, "test-tone-$seconds.wav")
        FileOutputStream(file).use { out ->
            val pcm = data.array()
            out.write("RIFF".toByteArray())
            out.write(intLe(36 + pcm.size))
            out.write("WAVE".toByteArray())
            out.write("fmt ".toByteArray())
            out.write(intLe(16))
            out.write(shortLe(1))
            out.write(shortLe(1))
            out.write(intLe(sampleRate))
            out.write(intLe(sampleRate * 2))
            out.write(shortLe(2))
            out.write(shortLe(16))
            out.write("data".toByteArray())
            out.write(intLe(pcm.size))
            out.write(pcm)
        }
        return Uri.fromFile(file)
    }

    private fun intLe(value: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    private fun shortLe(value: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value.toShort()).array()
}
