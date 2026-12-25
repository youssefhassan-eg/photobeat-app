package com.photobeat.app.engine.beat

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The signal maths behind beat detection, in plain Kotlin with no Android types, so it can be
 * unit tested on the JVM with signals whose tempo is known in advance.
 *
 * Two onset views are offered because they fail on different music: the energy envelope hears
 * drums on a steady beat, and the spectral flux hears a melody change that carries no energy
 * change. The caller keeps whichever is more confident.
 */
object OnsetDsp {

    /** Magnitude spectrum of one window. [samples] must be a power of two long. */
    fun magnitudes(samples: FloatArray): FloatArray {
        val size = samples.size
        require(size > 1 && size and (size - 1) == 0) { "window must be a power of two" }
        val real = FloatArray(size)
        val imaginary = FloatArray(size)
        samples.copyInto(real)

        // Bit reversal permutation.
        var j = 0
        for (i in 1 until size) {
            var bit = size shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j or bit
            if (i < j) {
                val tempReal = real[i]
                real[i] = real[j]
                real[j] = tempReal
                val tempImaginary = imaginary[i]
                imaginary[i] = imaginary[j]
                imaginary[j] = tempImaginary
            }
        }

        var length = 2
        while (length <= size) {
            val angle = -2.0 * PI / length
            val stepReal = cos(angle).toFloat()
            val stepImaginary = sin(angle).toFloat()
            var start = 0
            while (start < size) {
                var currentReal = 1f
                var currentImaginary = 0f
                for (offset in 0 until length / 2) {
                    val left = start + offset
                    val right = left + length / 2
                    val rightReal = real[right] * currentReal - imaginary[right] * currentImaginary
                    val rightImaginary = real[right] * currentImaginary + imaginary[right] * currentReal
                    real[right] = real[left] - rightReal
                    imaginary[right] = imaginary[left] - rightImaginary
                    real[left] += rightReal
                    imaginary[left] += rightImaginary
                    val nextReal = currentReal * stepReal - currentImaginary * stepImaginary
                    currentImaginary = currentReal * stepImaginary + currentImaginary * stepReal
                    currentReal = nextReal
                }
                start += length
            }
            length = length shl 1
        }

        val out = FloatArray(size / 2)
        for (index in out.indices) {
            out[index] = sqrt(real[index] * real[index] + imaginary[index] * imaginary[index])
        }
        return out
    }

    /** Hann-windowed magnitude spectrum, the frame the flux is computed from. */
    fun windowedMagnitudes(samples: FloatArray): FloatArray {
        val window = FloatArray(samples.size)
        for (index in samples.indices) {
            val weight = (0.5 - 0.5 * cos(2.0 * PI * index / (samples.size - 1))).toFloat()
            window[index] = samples[index] * weight
        }
        return magnitudes(window)
    }

    /**
     * Spectral flux: how much the spectrum grew since the previous window. Rising energy in
     * any band shows up here even when the total loudness does not move.
     */
    fun spectralFlux(samples: FloatArray, windowSize: Int = 1024, hop: Int = 512): FloatArray {
        if (samples.size < windowSize) return FloatArray(0)
        val frames = (samples.size - windowSize) / hop + 1
        val flux = FloatArray(frames)
        var previous: FloatArray? = null
        val window = FloatArray(windowSize)
        for (frame in 0 until frames) {
            val offset = frame * hop
            for (index in 0 until windowSize) {
                // Hann window: without it every frame edge looks like an onset.
                val weight = (0.5 - 0.5 * cos(2.0 * PI * index / (windowSize - 1))).toFloat()
                window[index] = samples[offset + index] * weight
            }
            val spectrum = magnitudes(window)
            val prior = previous
            var sum = 0f
            if (prior != null) {
                for (bin in spectrum.indices) {
                    // Log compression keeps one loud cymbal from hiding everything else.
                    val now = ln(1f + spectrum[bin])
                    val before = ln(1f + prior[bin])
                    val difference = now - before
                    if (difference > 0f) sum += difference
                }
            }
            flux[frame] = sum
            previous = spectrum
        }
        return flux
    }

    /** Peak picking on an onset curve, returned as times in milliseconds. */
    fun onsets(values: FloatArray, hopMs: Float, minimumGapMs: Float = 120f): List<Float> {
        if (values.isEmpty()) return emptyList()
        val peak = values.max()
        // Nothing to find in silence, and a steady sound must not produce onsets out of
        // floating point noise.
        if (peak <= 1e-6f) return emptyList()
        val average = values.average().toFloat()
        val variance = values.sumOf { value -> ((value - average) * (value - average)).toDouble() } / values.size
        val threshold = maxOf(average + 1.5f * sqrt(variance).toFloat(), peak * 0.1f)
        val result = ArrayList<Float>()
        var lastMs = -minimumGapMs * 2
        for (index in values.indices) {
            val value = values[index]
            val previous = if (index > 0) values[index - 1] else Float.NEGATIVE_INFINITY
            val next = if (index < values.lastIndex) values[index + 1] else Float.NEGATIVE_INFINITY
            val timeMs = index * hopMs
            if (value >= threshold && value >= previous && value >= next && timeMs - lastMs >= minimumGapMs) {
                result += timeMs
                lastMs = timeMs
            }
        }
        return result
    }

    /**
     * The tempo the onsets themselves imply: the typical gap between two neighbouring
     * onsets, in beats per minute. Using the onsets rather than the raw curve avoids the
     * half tempo answer a correlation gives when a beat repeats every two bars.
     */
    fun tempoFromOnsets(onsets: List<Float>, minBpm: Float = 60f, maxBpm: Float = 200f): Float {
        if (onsets.size < 4) return 0f
        val minGap = 60_000f / maxBpm
        val maxGap = 60_000f / minBpm
        val gaps = ArrayList<Float>()
        for (index in 1 until onsets.size) {
            val gap = onsets[index] - onsets[index - 1]
            if (gap in minGap..maxGap) gaps += gap
        }
        if (gaps.size < 3) return 0f
        gaps.sort()
        val median = gaps[gaps.size / 2]
        if (median <= 0f) return 0f
        return (60_000f / median).coerceIn(minBpm, maxBpm)
    }

    /**
     * How much to trust a result, 0..1. Regular spacing of the onsets and a strong tempo peak
     * both raise it; a handful of scattered onsets keeps it low.
     */
    fun confidence(onsets: List<Float>, tempoBpm: Float): Float {
        if (onsets.size < 4 || tempoBpm <= 0f) return 0f
        val beatMs = 60_000f / tempoBpm
        var onBeat = 0
        for (time in onsets) {
            val phase = time % beatMs
            val distance = minOf(phase, beatMs - phase)
            if (distance <= beatMs * 0.25f) onBeat += 1
        }
        val regularity = onBeat.toFloat() / onsets.size
        val density = (onsets.size.toFloat() / 32f).coerceAtMost(1f)
        return (regularity * 0.7f + density * 0.3f).coerceIn(0f, 1f)
    }

    /** Snaps onset times to the nearest beat of the detected tempo, keeping the song's grid. */
    fun snapToGrid(onsets: List<Float>, tempoBpm: Float, songMs: Long): List<Long> {
        if (tempoBpm <= 0f) return emptyList()
        val beatMs = 60_000f / tempoBpm
        val grid = ArrayList<Long>()
        var beat = 0
        while (beat * beatMs <= songMs) {
            val time = (beat * beatMs).toLong()
            grid += time
            beat += 1
        }
        // Keep a beat when an onset lands close to it: the grid stays even and the music
        // still drives it.
        val tolerance = beatMs * 0.3f
        return grid.filter { time ->
            onsets.any { onset -> abs(onset - time) <= tolerance }
        }
    }
}
