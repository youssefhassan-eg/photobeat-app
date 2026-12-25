package com.photobeat.app.engine

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.schedule.AdaptiveScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveSchedulerTest {

    private fun beats(songMs: Long, everyMs: Long): List<Long> =
        generateSequence(everyMs) { it + everyMs }.takeWhile { it < songMs }.toList()

    private fun plan(
        photos: Int,
        songMs: Long,
        beatsMs: List<Long> = beats(songMs, 500),
        confident: Boolean = true,
        settings: AppSettings = AppSettings()
    ) = AdaptiveScheduler.plan(photos, songMs, beatsMs, confident, settings)!!

    @Test
    fun timingsAlwaysCoverTheWholeSong() {
        val result = plan(12, 180_000)
        assertEquals(180_000L, result.totalMs)
        assertEquals(12, result.timings.size)
        assertEquals(0L, result.timings.first().startMs)
        assertEquals(180_000L, result.timings.last().endMs)
    }

    @Test
    fun timingsAreContiguous() {
        val result = plan(20, 120_000)
        for (index in 1 until result.timings.size) {
            assertEquals(result.timings[index - 1].endMs, result.timings[index].startMs)
        }
    }

    @Test
    fun cutsLandOnBeatsWhenBeatSyncIsOn() {
        val songMs = 60_000L
        val beatList = beats(songMs, 500)
        val result = plan(10, songMs, beatList, confident = true, settings = AppSettings(syncMode = SyncMode.BEAT))
        assertTrue(result.usedBeats)
        for (timing in result.timings.dropLast(1)) {
            assertTrue("cut at ${timing.endMs} should be a beat", beatList.contains(timing.endMs))
        }
    }

    @Test
    fun unconfidentBeatAnalysisFallsBackToEvenTiming() {
        val result = plan(10, 60_000, beats(60_000, 500), confident = false, settings = AppSettings(syncMode = SyncMode.BEAT))
        assertFalse(result.usedBeats)
        assertEquals(6_000L, result.timings.first().durationMs)
    }

    @Test
    fun evenModeIgnoresBeats() {
        val result = plan(10, 60_000, settings = AppSettings(syncMode = SyncMode.EVEN))
        assertEquals(6_000L, result.timings.first().durationMs)
        assertEquals(6_000L, result.timings[5].durationMs)
    }

    @Test
    fun fewPhotosGetLongHolds() {
        val result = plan(3, 180_000)
        assertEquals(3, result.timings.size)
        assertTrue(result.timings.all { it.durationMs >= 55_000L })
        assertEquals(180_000L, result.totalMs)
    }

    @Test
    fun aSinglePhotoCoversTheWholeSong() {
        val result = plan(1, 42_000)
        assertEquals(1, result.timings.size)
        assertEquals(42_000L, result.timings.single().durationMs)
    }

    @Test
    fun shortSongStillEndsExactly() {
        val result = plan(5, 9_000)
        assertEquals(9_000L, result.totalMs)
        assertTrue(result.timings.all { it.durationMs >= AdaptiveScheduler.MIN_SLOT_MS })
    }

    @Test
    fun tooManyPhotosAreDroppedInsteadOfFlashing() {
        val result = plan(500, 60_000)
        assertTrue(result.droppedPhotos > 0)
        assertTrue(result.timings.all { it.durationMs >= AdaptiveScheduler.MIN_SLOT_MS })
        assertEquals(60_000L, result.totalMs)
    }

    @Test
    fun noBeatsFallsBackToEvenDistribution() {
        val result = plan(5, 50_000, beatsMs = emptyList())
        assertEquals(50_000L, result.totalMs)
        assertEquals(10_000L, result.timings.first().durationMs)
    }

    @Test
    fun anEmptyPlanIsRefusedInsteadOfThrowing() {
        org.junit.Assert.assertNull(AdaptiveScheduler.plan(0, 30_000, emptyList(), false, AppSettings()))
        org.junit.Assert.assertNull(AdaptiveScheduler.plan(3, 0, emptyList(), false, AppSettings()))
    }

    @Test
    fun zoomDirectionAlternates() {
        val result = plan(6, 60_000)
        assertEquals(true, result.timings[0].zoomIn)
        assertEquals(false, result.timings[1].zoomIn)
        assertEquals(true, result.timings[2].zoomIn)
    }
}
