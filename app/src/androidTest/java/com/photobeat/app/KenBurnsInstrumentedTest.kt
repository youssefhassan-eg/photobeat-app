package com.photobeat.app

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.os.ParcelFileDescriptor
import androidx.media3.common.util.UnstableApi
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.engine.KenBurnsEffect
import com.photobeat.app.engine.VideoComposer
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The zoom is only real if the frames move inside one photo. This test takes a frame at 10%
 * and another at 90% of the second photo, compares pixels, and prints the timestamps the
 * engine actually sent so the timeline question is answered with numbers from a device.
 */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class KenBurnsInstrumentedTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theSecondPhotoChangesBetweenItsStartAndItsEnd() {
        val songMs = 12_000L
        val audio = TestMediaFactory.tone(context, seconds = 12)
        val photos = TestMediaFactory.photos(context, 2)
        val slots = TestMediaFactory.slots(photos, songMs)
        val second = slots[1]

        clearLogs()
        val output = kotlinx.coroutines.runBlocking {
            VideoComposer(context).compose(slots, audio, AppSettings(kenBurns = true), onProgress = {})
        }
        val logs = dumpLogs()
        println("=== KenBurns log ===")
        println(logs)
        println("=== end KenBurns log ===")

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(output.absolutePath)
        val startUs = (second.startMs + second.durationMs / 10) * 1000L
        val endUs = (second.startMs + second.durationMs * 9 / 10) * 1000L
        val first = retriever.getFrameAtTime(startUs, MediaMetadataRetriever.OPTION_CLOSEST)
        val last = retriever.getFrameAtTime(endUs, MediaMetadataRetriever.OPTION_CLOSEST)
        // Control: a frame from the first photo must differ from the second one, otherwise the
        // extraction itself is returning the same frame and the comparison proves nothing.
        val control = retriever.getFrameAtTime((second.startMs / 2) * 1000L, MediaMetadataRetriever.OPTION_CLOSEST)
        retriever.release()

        assertTrue("frames could not be decoded", first != null && last != null)
        val difference = averageDifference(first!!, last!!)
        val scales = Regex("scale=([0-9.]+)").findAll(logs).map { it.groupValues[1].toFloat() }.toList()
        val spread = if (scales.isEmpty()) 0f else scales.max() - scales.min()
        val controlDifference = if (control == null) -1.0 else averageDifference(control, last!!)
        val summary = "pixels=$difference controlPixels=$controlDifference " +
            "requestedUs=[$startUs,$endUs] " +
            "hashFirst=${first.hashCode()} hashLast=${last.hashCode()} " +
            "sizeFirst=${first.width}x${first.height} sizeLast=${last.width}x${last.height} " +
            "scaleSamples=${scales.size} scaleSpread=$spread " +
            "firstFrameLog=${logs.lineSequence().firstOrNull { it.contains("detect") } ?: "none"}"

        assertTrue("frame extraction returns the same frame for different photos: $summary", controlDifference > 1.0)
        assertTrue("the zoom effect never ran: $summary", scales.isNotEmpty())
        assertTrue("the zoom scale did not move: $summary", spread > 0.02f)
        assertTrue("the second photo looks identical at its start and its end: $summary", difference > 1.0)
    }

    private fun clearLogs() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("logcat -c").close()
    }

    private fun dumpLogs(): String {
        val descriptor: ParcelFileDescriptor = InstrumentationRegistry.getInstrumentation()
            .uiAutomation.executeShellCommand("logcat -d -s ${KenBurnsEffect.TAG}:D")
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText() }
    }

    private fun averageDifference(first: Bitmap, second: Bitmap): Double {
        val width = minOf(first.width, second.width)
        val height = minOf(first.height, second.height)
        var total = 0.0
        var samples = 0
        var x = 0
        while (x < width) {
            var y = 0
            while (y < height) {
                val a = first.getPixel(x, y)
                val b = second.getPixel(x, y)
                total += abs(((a shr 16 and 0xFF) - (b shr 16 and 0xFF))) +
                    abs(((a shr 8 and 0xFF) - (b shr 8 and 0xFF))) +
                    abs(((a and 0xFF) - (b and 0xFF)))
                samples++
                y += 16
            }
            x += 16
        }
        return if (samples == 0) 0.0 else total / samples
    }
}
