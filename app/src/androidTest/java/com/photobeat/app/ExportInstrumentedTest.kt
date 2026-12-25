package com.photobeat.app

import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.media3.common.util.UnstableApi
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.engine.VideoComposer
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Builds a real MP4 on a device: generated images plus a generated tone, through the same
 * engine the app uses.
 */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class ExportInstrumentedTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun exportsAThirtySecondVideoWithAudio() = runExport(photoCount = 5, songMs = 30_000L)

    @Test
    fun exportsTwentyPhotos() = runExport(photoCount = 20, songMs = 30_000L)

    @Test
    fun exportsASinglePhoto() = runExport(photoCount = 1, songMs = 10_000L)

    private fun runExport(photoCount: Int, songMs: Long) {
        val audio = TestMediaFactory.tone(context, seconds = (songMs / 1000).toInt())
        val photos = TestMediaFactory.photos(context, photoCount)
        val slots = TestMediaFactory.slots(photos, songMs)

        val output = kotlinx.coroutines.runBlocking {
            VideoComposer(context).compose(slots, audio, AppSettings(), onProgress = {})
        }

        assertTrue("output file missing", output.exists())
        assertTrue("output too small: ${output.length()}", output.length() > 100_000L)

        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(output.absolutePath)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        retriever.release()
        assertTrue("duration $durationMs differs from song $songMs", abs(durationMs - songMs) < 100L)

        val extractor = MediaExtractor()
        extractor.setDataSource(output.absolutePath)
        var hasAudio = false
        var hasVideo = false
        for (index in 0 until extractor.trackCount) {
            val format: MediaFormat = extractor.getTrackFormat(index)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) hasAudio = true
            if (mime.startsWith("video/")) hasVideo = true
        }
        extractor.release()
        assertTrue("no audio track", hasAudio)
        assertTrue("no video track", hasVideo)
        println("EXPORT_REPORT size=${output.length()} durationMs=$durationMs audio=$hasAudio video=$hasVideo")
    }
}
