package com.photobeat.app.engine

import com.photobeat.app.domain.schedule.DistributionEditor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistributionEditorTest {

    @Test
    fun addingASecondKeepsTheTotalEqual() {
        val durations = listOf(10_000L, 10_000L, 10_000L)
        val result = DistributionEditor.adjust(durations, 0, 1_000L, 30_000L)
        assertEquals(30_000L, result.durations.sum())
        assertEquals(11_000L, result.durations[0])
        assertTrue(result.rebalanced)
    }

    @Test
    fun removingASecondsGivesItBackToTheOthers() {
        val durations = listOf(10_000L, 10_000L, 10_000L)
        val result = DistributionEditor.adjust(durations, 2, -1_000L, 30_000L)
        assertEquals(30_000L, result.durations.sum())
        assertEquals(9_000L, result.durations[2])
    }

    @Test
    fun aPhotoNeverGoesBelowTheFloor() {
        val durations = listOf(1_000L, 29_000L)
        val result = DistributionEditor.adjust(durations, 0, -5_000L, 30_000L)
        assertEquals(DistributionEditor.MIN_SLOT_MS, result.durations[0])
        assertEquals(30_000L, result.durations.sum())
    }

    @Test
    fun rebalanceFixesADrift() {
        val fixed = DistributionEditor.rebalance(listOf(10_000L, 10_000L), 30_000L)
        assertEquals(30_000L, fixed.sum())
    }

    @Test
    fun singlePhotoCoversTheWholeSong() {
        val result = DistributionEditor.adjust(listOf(30_000L), 0, 1_000L, 30_000L)
        assertEquals(listOf(30_000L), result.durations)
    }
}
