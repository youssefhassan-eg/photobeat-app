package com.photobeat.app

import android.content.Intent
import android.os.Build
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.photobeat.app.domain.export.ExportRequest
import com.photobeat.app.domain.export.ExportStatus
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.service.ExportService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The service itself: it starts, it publishes a result, and cancelling stops it. */
@RunWith(AndroidJUnit4::class)
class ExportServiceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val app get() = context.applicationContext as PhotoBeatApp
    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun closeApp() {
        runCatching { scenario?.close() }
        scenario = null
    }

    @Test
    fun theServiceExportsAndPublishesTheResult() {
        val request = request(songMs = 10_000L, photoCount = 3)
        start(request)
        val state = runBlocking {
            withTimeout(180_000) {
                app.container.exportSession.state.first { it.status == ExportStatus.DONE || it.status == ExportStatus.FAILED }
            }
        }
        assertEquals(ExportStatus.DONE, state.status)
        assertTrue("no output path", !state.outputPath.isNullOrEmpty())
        assertTrue(java.io.File(state.outputPath!!).exists())
    }

    @Test
    fun cancellingStopsTheExport() {
        val request = request(songMs = 60_000L, photoCount = 20)
        start(request)
        runBlocking {
            withTimeout(60_000) {
                app.container.exportSession.state.first { it.status == ExportStatus.RUNNING }
            }
        }
        context.startService(ExportService.cancelIntent(context))
        val state = runBlocking {
            withTimeout(60_000) {
                app.container.exportSession.state.first { it.status == ExportStatus.CANCELLED }
            }
        }
        assertEquals(ExportStatus.CANCELLED, state.status)
    }

    private fun request(songMs: Long, photoCount: Int): ExportRequest {
        val audio = TestMediaFactory.tone(context, seconds = (songMs / 1000).toInt())
        val photos = TestMediaFactory.photos(context, photoCount)
        return ExportRequest(
            audioUri = audio.toString(),
            slots = TestMediaFactory.slots(photos, songMs),
            songDurationMs = songMs,
            settings = AppSettings()
        )
    }

    private fun start(request: ExportRequest) {
        // Android 15 only lets an app start a media processing foreground service while it is
        // visible, so the test opens the app first, exactly like a person tapping the button.
        scenario = ActivityScenario.launch(MainActivity::class.java)
        val intent = ExportService.startIntent(context, request)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        assertTrue(intent.hasExtra(ExportService.EXTRA_REQUEST) || intent.action == ExportService.ACTION_START)
    }
}
