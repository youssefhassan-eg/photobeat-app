package com.photobeat.app.engine

import com.photobeat.app.domain.export.ExportPlanBuilder
import com.photobeat.app.domain.model.SlotTiming
import com.photobeat.app.domain.model.Transition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportPlanBuilderTest {

    private fun timings(count: Int, eachMs: Long) = List(count) { index ->
        SlotTiming(startMs = index * eachMs, durationMs = eachMs, zoomIn = index % 2 == 0)
    }

    @Test
    fun cutTransitionKeepsOneItemPerPhoto() {
        val items = ExportPlanBuilder.build(timings(5, 6_000), Transition.CUT)
        assertEquals(5, items.size)
        assertEquals(30_000L, ExportPlanBuilder.totalMs(items))
    }

    @Test
    fun fadeAddsFramesWithoutChangingTheTotal() {
        val items = ExportPlanBuilder.build(timings(5, 6_000), Transition.FADE)
        // Four fades between five photos, three steps each, never one after the last photo.
        assertEquals(5 + 4 * ExportPlanBuilder.FADE_STEPS, items.size)
        assertEquals(30_000L, ExportPlanBuilder.totalMs(items))
        assertTrue(items.any { it.isFadeFrame })
    }

    @Test
    fun everyFadeStepMovesTowardsTheNextPhoto() {
        val items = ExportPlanBuilder.build(timings(3, 6_000), Transition.FADE)
        val blends = items.filter { it.isFadeFrame }
        assertEquals(ExportPlanBuilder.FADE_STEPS * 2, blends.size)
        assertTrue(blends.all { it.nextPhotoIndex == it.photoIndex + 1 })
        assertTrue(blends.all { it.blend > 0f && it.blend < 1f })
        assertTrue(blends.zipWithNext().all { (a, b) -> a.photoIndex < b.photoIndex || a.blend < b.blend })
    }

    @Test
    fun theVideoEndsOnTheLastPhotoNeverOnBlack() {
        val items = ExportPlanBuilder.build(timings(6, 5_000), Transition.FADE)
        assertFalse(items.last().isFadeFrame)
        assertEquals(5, items.last().photoIndex)
        assertEquals(30_000L, ExportPlanBuilder.totalMs(items))
    }

    @Test
    fun shortSlotsSkipTheFadeSoTheyNeverFlash() {
        val items = ExportPlanBuilder.build(timings(3, 600), Transition.FADE)
        assertFalse(items.any { it.isFadeFrame })
        assertEquals(1_800L, ExportPlanBuilder.totalMs(items))
    }

    @Test
    fun photoOrderIsPreserved() {
        val items = ExportPlanBuilder.build(timings(4, 5_000), Transition.CUT)
        assertEquals(listOf(0, 1, 2, 3), items.map { it.photoIndex })
    }
}
