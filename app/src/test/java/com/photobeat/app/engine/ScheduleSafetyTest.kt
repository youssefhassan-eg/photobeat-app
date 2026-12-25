package com.photobeat.app.engine

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.SyncMode
import com.photobeat.app.domain.schedule.AdaptiveScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The distribution must survive any beat list a real song can produce. A cut that cannot fit
 * between its limits used to fall into an empty range, which throws; these tests keep that
 * path dead.
 */
class ScheduleSafetyTest {

    private val beatSettings = AppSettings(syncMode = SyncMode.BEAT)

    @Test
    fun crowdedBeatsNeverProduceNegativeDurations() {
        val song = 60_000L
        val beats = (0 until 400).map { ((it * 173L) % song) }.sorted()
        val plan = AdaptiveScheduler.plan(150, song, beats, beatConfident = true, settings = beatSettings)
            ?: error("no plan for a crowded beat list")
        assertTrue("a slot went negative", plan.timings.all { it.durationMs >= 0L })
        assertTrue("the plan ran past the song", plan.totalMs <= song)
    }

    @Test
    fun unevenBeatsStillEndOnTheSong() {
        val song = 95_000L
        val beats = listOf(500L, 1_400L, 2_900L, 4_100L, 9_800L, 15_200L, 31_000L, 62_000L, 94_500L)
        val plan = AdaptiveScheduler.plan(12, song, beats, beatConfident = true, settings = beatSettings)
            ?: error("no plan for uneven beats")
        assertTrue("a slot went negative", plan.timings.all { it.durationMs >= 0L })
        assertEquals(song, plan.totalMs)
        assertEquals(song, plan.timings.last().endMs)
    }

    @Test
    fun noBeatsFallsBackToEvenTiming() {
        val song = 40_000L
        val plan = AdaptiveScheduler.plan(8, song, emptyList(), beatConfident = true, settings = beatSettings)
            ?: error("no plan without beats")
        assertEquals(false, plan.usedBeats)
        assertEquals(song, plan.totalMs)
        assertEquals(8, plan.timings.size)
    }

    @Test
    fun morePhotosThanTheSongCanHoldIsDroppedNotCrashed() {
        val song = 9_000L
        val plan = AdaptiveScheduler.plan(50, song, emptyList(), beatConfident = false, settings = AppSettings())
            ?: error("no plan for too many photos")
        assertEquals(50 - plan.timings.size, plan.droppedPhotos)
        assertTrue("more slots than the song can hold", plan.timings.size <= 11)
        assertEquals(song, plan.totalMs)
    }

    @Test
    fun everySlotIsAtLeastTheMinimumLength() {
        val song = 240_000L
        val beats = (0 until 800).map { ((it * 311L) % song) }.sorted()
        val plan = AdaptiveScheduler.plan(40, song, beats, beatConfident = true, settings = beatSettings)
            ?: error("no plan for the minimum length test")
        assertTrue(
            "a slot is shorter than the minimum",
            plan.timings.dropLast(1).all { it.durationMs >= AdaptiveScheduler.MIN_SLOT_MS }
        )
    }
}
