package com.photobeat.app.domain.schedule

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.DistributionPlan
import com.photobeat.app.domain.model.SlotTiming
import com.photobeat.app.domain.model.SyncMode
import kotlin.math.abs

/**
 * Turns a photo list and a song length into per-photo timings.
 *
 * Rules:
 *  - The sequence always ends exactly with the song.
 *  - The starting duration for every photo comes from the settings, then the whole
 *    sequence is rebalanced so the total matches the song length.
 *  - No photo stays on screen less than [MIN_SLOT_MS]; photos beyond the song's capacity
 *    are dropped and reported, never flashed.
 *  - In beat mode the cut points snap to detected beats, but only when the beat analysis
 *    is confident; otherwise the caller falls back to even timing.
 *
 * Pure Kotlin: no Android types, unit tested on the JVM.
 */
object AdaptiveScheduler {

    const val MIN_SLOT_MS = 800L
    const val KEN_BURNS_THRESHOLD_MS = 2_200L
    private const val BAR_SNAP_TOLERANCE_MS = 140L

    fun plan(
        photoCount: Int,
        songMs: Long,
        beatsMs: List<Long>,
        beatConfident: Boolean,
        settings: AppSettings
    ): DistributionPlan? {
        if (photoCount <= 0 || songMs <= 0L) return null

        val capacity = (songMs / MIN_SLOT_MS).toInt().coerceAtLeast(1)
        val used = minOf(photoCount, capacity)
        val dropped = photoCount - used

        val base = List(used) { settings.initialPhotoMs }
        val durations = DistributionEditor.rebalance(base, songMs).toMutableList()
        if (durations.any { it < MIN_SLOT_MS }) {
            val even = songMs / used
            for (index in durations.indices) durations[index] = even
            durations[durations.lastIndex] = songMs - even * (used - 1)
        }

        val useBeats = settings.syncMode == SyncMode.BEAT && beatConfident && beatsMs.isNotEmpty()
        val cuts = if (useBeats) snapCuts(durations, beatsMs, songMs) else runningCuts(durations)

        val timings = ArrayList<SlotTiming>(used)
        var start = 0L
        for (index in cuts.indices) {
            val end = cuts[index].coerceAtLeast(start)
            timings += SlotTiming(
                startMs = start,
                durationMs = end - start,
                zoomIn = index % 2 == 0
            )
            start = end
        }
        return DistributionPlan(
            timings = timings,
            songDurationMs = songMs,
            droppedPhotos = dropped,
            beatCount = beatsMs.size,
            usedBeats = useBeats
        )
    }

    private fun runningCuts(durations: List<Long>): List<Long> {
        var running = 0L
        return durations.map { duration ->
            running += duration
            running
        }
    }

    private fun snapCuts(durations: List<Long>, beats: List<Long>, songMs: Long): List<Long> {
        val ordered = beats.filter { it in 0 until songMs }.sorted()
        if (ordered.isEmpty()) return runningCuts(durations)
        val cuts = ArrayList<Long>(durations.size)
        var previous = 0L
        var ideal = 0L
        for ((index, duration) in durations.withIndex()) {
            ideal += duration
            val isLast = index == durations.lastIndex
            if (isLast) {
                cuts += songMs
                break
            }
            val earliest = previous + MIN_SLOT_MS
            val latest = songMs - MIN_SLOT_MS * (durations.size - 1 - index)
            // A cut that cannot fit between the two limits falls back to the earliest point
            // that still leaves room, instead of an empty range that would throw.
            val snapped = nearestBeat(ordered, ideal, earliest, latest)
                ?: if (earliest <= latest) ideal.coerceIn(earliest, latest) else earliest
            cuts += snapped
            previous = snapped
        }
        return cuts
    }

    private fun nearestBeat(beats: List<Long>, ideal: Long, earliest: Long, latest: Long): Long? {
        var best: Long? = null
        var bestDistance = Long.MAX_VALUE
        var bestBar: Long? = null
        var bestBarDistance = Long.MAX_VALUE
        for ((index, beat) in beats.withIndex()) {
            if (beat < earliest || beat > latest) continue
            val distance = abs(beat - ideal)
            if (distance < bestDistance) {
                bestDistance = distance
                best = beat
            }
            if (index % 4 == 0 && distance < bestBarDistance) {
                bestBarDistance = distance
                bestBar = beat
            }
        }
        val snapped = best ?: return null
        val bar = bestBar
        return if (bar != null && abs(bar - snapped) <= BAR_SNAP_TOLERANCE_MS) bar else snapped
    }
}
