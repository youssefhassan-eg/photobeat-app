package com.photobeat.app.engine.beat

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnsetDspTest {

    private val sampleRate = 22_050

    /** A click every [beatMs] milliseconds, the simplest signal with a known tempo. */
    private fun clickTrack(beatMs: Double, seconds: Double): FloatArray {
        val samples = FloatArray((seconds * sampleRate).toInt())
        var beat = 0.0
        while (beat * beatMs / 1000.0 < seconds) {
            val start = (beat * beatMs / 1000.0 * sampleRate).toInt()
            for (offset in 0 until 64) {
                val index = start + offset
                if (index < samples.size) {
                    samples[index] = (1.0 - offset / 64.0).toFloat()
                }
            }
            beat += 1.0
        }
        return samples
    }

    private fun tone(frequency: Double, seconds: Double): FloatArray {
        val samples = FloatArray((seconds * sampleRate).toInt())
        for (index in samples.indices) {
            samples[index] = (0.8 * sin(2.0 * PI * frequency * index / sampleRate)).toFloat()
        }
        return samples
    }

    @Test
    fun aPureTonePeaksAtItsOwnFrequency() {
        val size = 1024
        val samples = FloatArray(size) { index ->
            sin(2.0 * PI * 8 * index / size).toFloat()
        }
        val spectrum = OnsetDsp.magnitudes(samples)
        val peak = spectrum.indices.maxByOrNull { spectrum[it] } ?: -1
        assertEquals(8, peak)
    }

    @Test
    fun silenceHasNoOnsets() {
        val flux = OnsetDsp.spectralFlux(FloatArray(sampleRate * 3), windowSize = 1024, hop = 512)
        val onsets = OnsetDsp.onsets(flux, hopMs = 512f * 1000f / sampleRate)
        assertTrue(onsets.isEmpty())
    }

    @Test
    fun aClickTrackIsDetectedAtItsTempo() {
        val beatMs = 500.0 // 120 beats per minute
        val samples = clickTrack(beatMs, seconds = 8.0)
        val flux = OnsetDsp.spectralFlux(samples, windowSize = 1024, hop = 512)
        val hopMs = 512f * 1000f / sampleRate
        val onsets = OnsetDsp.onsets(flux, hopMs)
        assertTrue("expected onsets, got ${onsets.size}", onsets.size >= 8)
        val tempo = OnsetDsp.tempoFromOnsets(onsets)
        assertEquals(120f, tempo, 12f)
        assertTrue(OnsetDsp.confidence(onsets, tempo) > 0.5f)
    }

    @Test
    fun aSteadyToneHasNoTempo() {
        val samples = tone(440.0, seconds = 4.0)
        val flux = OnsetDsp.spectralFlux(samples, windowSize = 1024, hop = 512)
        val hopMs = 512f * 1000f / sampleRate
        val onsets = OnsetDsp.onsets(flux, hopMs)
        val tempo = OnsetDsp.tempoFromOnsets(onsets)
        assertTrue(OnsetDsp.confidence(onsets, tempo) < 0.4f)
    }

    @Test
    fun theGridStaysInsideTheSong() {
        val onsets = listOf(500f, 1_000f, 1_500f, 2_000f)
        val grid = OnsetDsp.snapToGrid(onsets, tempoBpm = 120f, songMs = 2_400L)
        assertTrue(grid.isNotEmpty())
        assertTrue(grid.all { it <= 2_400L })
        assertTrue(grid.all { it % 500L < 20L })
    }
}
