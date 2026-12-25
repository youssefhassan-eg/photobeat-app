package com.photobeat.app.domain.schedule

/**
 * Manual editing of the photo timings. Every edit must leave the total equal to the song
 * length, so the last photo always ends with the song.
 *
 * Pure Kotlin: no Android types, unit tested on the JVM.
 */
object DistributionEditor {

    const val MIN_SLOT_MS = 800L

    data class Result(
        val durations: List<Long>,
        val rebalanced: Boolean
    )

    /** Adds [deltaMs] to one photo and takes the difference from the photos after it. */
    fun adjust(
        durations: List<Long>,
        index: Int,
        deltaMs: Long,
        songMs: Long
    ): Result {
        if (index !in durations.indices || durations.size == 1) {
            return Result(durations, rebalanced = false)
        }
        val floor = MIN_SLOT_MS
        val maxForThis = songMs - floor * (durations.size - 1)
        val wanted = (durations[index] + deltaMs).coerceIn(floor, maxForThis.coerceAtLeast(floor))
        val applied = wanted - durations[index]
        if (applied == 0L) return Result(durations, rebalanced = false)

        val updated = durations.toMutableList()
        updated[index] = wanted
        val residual = -applied
        val spread = spreadOverOthers(updated, index, residual, songMs)
        return Result(spread, rebalanced = true)
    }

    /** Forces the durations to add up to [songMs] without dropping below the floor. */
    fun rebalance(durations: List<Long>, songMs: Long): List<Long> {
        if (durations.isEmpty()) return durations
        val total = durations.sum()
        if (total == songMs) return durations
        val updated = durations.toMutableList()
        val residual = songMs - total
        return spreadOverOthers(updated, pivot = -1, residual = residual, songMs = songMs)
    }

    private fun spreadOverOthers(
        durations: MutableList<Long>,
        pivot: Int,
        residual: Long,
        songMs: Long
    ): List<Long> {
        if (residual == 0L) return durations
        val targets = durations.indices.filter { it != pivot }.ifEmpty { durations.indices.toList() }
        var remaining = residual
        var guard = 0
        while (remaining != 0L && guard < targets.size * 4) {
            guard++
            val share = remaining / targets.size
            val rest = remaining - share * targets.size
            for ((position, target) in targets.withIndex()) {
                if (remaining == 0L) break
                val addition = share + if (position == 0) rest else 0L
                if (addition == 0L) continue
                val current = durations[target]
                val next = (current + addition).coerceIn(MIN_SLOT_MS, songMs)
                val appliedNow = next - current
                durations[target] = next
                remaining -= appliedNow
            }
        }
        return durations
    }
}
