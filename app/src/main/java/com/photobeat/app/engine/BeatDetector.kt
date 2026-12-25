package com.photobeat.app.engine

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.photobeat.app.domain.model.BeatAnalysis
import com.photobeat.app.engine.beat.OnsetDsp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Reads the song, decodes it to PCM, and finds where the beats are.
 *
 * Only a per-hop energy envelope is kept in memory (a few thousand floats for a whole
 * song), never the full PCM stream, so a long song does not cost tens of megabytes.
 */
class BeatDetector(private val context: Context) {

    /**
     * Never throws for a file it cannot read: an unsupported codec, a device that runs out of
     * memory or a damaged file ends as an analysis with no beats, and the caller falls back to
     * even timing. The app must stay usable whatever the song is.
     */
    suspend fun analyze(uri: Uri): BeatAnalysis = withContext(Dispatchers.IO) {
        val durationMs = readDurationMs(uri)
        val envelope = try {
            decodeEnergyEnvelope(uri)
        } catch (error: Exception) {
            null
        }
        if (envelope == null || envelope.energies.size < 4) {
            return@withContext BeatAnalysis(
                durationMs = durationMs,
                beatsMs = emptyList(),
                bpm = 0,
                confidence = 0f
            )
        }
        val hopMs = envelope.hopMs
        val decodedMs = (envelope.energies.size * hopMs).toLong()

        // Two views of the same song. A steady drum pattern shows in the energy envelope; a
        // melody that changes without getting louder shows only in the spectrum. Keep the one
        // that is more sure of itself instead of trusting a single method.
        val energyOnsets = detectOnsets(envelope.energies)
        val fluxOnsets = OnsetDsp.onsets(envelope.flux, hopMs).map { it - envelope.fluxOffsetMs }
            .filter { it >= 0f }
        val energyTempo = OnsetDsp.tempoFromOnsets(energyOnsets.map { it * hopMs })
        val fluxTempo = OnsetDsp.tempoFromOnsets(fluxOnsets)
        val energyConfidence = OnsetDsp.confidence(energyOnsets.map { it * hopMs }, energyTempo)
        val fluxConfidence = OnsetDsp.confidence(fluxOnsets, fluxTempo)
        val useFlux = fluxConfidence > energyConfidence && fluxOnsets.size >= 4
        val onsets = if (useFlux) fluxOnsets else energyOnsets.map { it * hopMs }
        val beats = onsets.map { it.toLong() }
        BeatAnalysis(
            // The length comes from the file itself. The decoder stops after MAX_DECODE_MS on a
            // long song, so the decoded length is only a fallback for a container that reports
            // no duration; using it as the length would cut the video short.
            durationMs = if (durationMs > 0L) durationMs else decodedMs,
            beatsMs = beats,
            bpm = (if (useFlux) fluxTempo else energyTempo).toInt(),
            confidence = if (useFlux) fluxConfidence else energyConfidence
        )
    }

    /** The song length from the file itself, without decoding any audio. */
    suspend fun durationOf(uri: Uri): Long = withContext(Dispatchers.IO) { readDurationMs(uri) }

    private fun readDurationMs(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (error: Exception) {
            0L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private class Envelope(
        val energies: FloatArray,
        val flux: FloatArray,
        val hopMs: Float,
        /** Where the first flux frame sits, so its times line up with the energy curve. */
        val fluxOffsetMs: Float
    )

    private fun decodeEnergyEnvelope(uri: Uri): Envelope {
        val extractor = MediaExtractor()
        extractor.setDataSource(context, uri, null)
        var trackIndex = -1
        var format: MediaFormat? = null
        for (index in 0 until extractor.trackCount) {
            val candidate = extractor.getTrackFormat(index)
            val mime = candidate.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) {
                trackIndex = index
                format = candidate
                break
            }
        }
        require(trackIndex >= 0 && format != null) { "الملف مافيهوش مسار صوت" }
        extractor.selectTrack(trackIndex)

        val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
            format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        } else {
            44100
        }
        val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
            format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
        } else {
            2
        }
        val pcmFloat = format.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
            format.getInteger(MediaFormat.KEY_PCM_ENCODING) == android.media.AudioFormat.ENCODING_PCM_FLOAT

        val hopSamples = (sampleRate * HOP_SECONDS).toInt().coerceAtLeast(64)
        val windowSamples = nextPowerOfTwo(hopSamples * 4)
        val spectral = SpectralFluxTracker(windowSamples, hopSamples)
        val energies = ArrayList<Float>(1024)
        var accumulator = 0.0
        var accumulated = 0

        val codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
        codec.configure(format, null, null, 0)
        codec.start()
        val bufferInfo = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        val startedAt = System.currentTimeMillis()
        try {
            while (!outputDone) {
                if (System.currentTimeMillis() - startedAt > MAX_DECODE_MS) break
                if (!inputDone) {
                    val inputIndex = codec.dequeueInputBuffer(10_000)
                    if (inputIndex >= 0) {
                        val inputBuffer = codec.getInputBuffer(inputIndex)
                        val size = if (inputBuffer == null) {
                            -1
                        } else {
                            try {
                                extractor.readSampleData(inputBuffer, 0)
                            } catch (error: Exception) {
                                -1
                            }
                        }
                        if (size < 0) {
                            codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outputIndex = codec.dequeueOutputBuffer(bufferInfo, 10_000)
                if (outputIndex >= 0) {
                    val outputBuffer = codec.getOutputBuffer(outputIndex)
                    // Some decoders hand back an offset and a size that do not fit the buffer;
                    // clamping here turns a would-be IndexOutOfBounds into a shorter read.
                    val available = if (outputBuffer == null) 0 else outputBuffer.capacity() - bufferInfo.offset
                    val safeSize = if (available > 0) minOf(bufferInfo.size, available) else 0
                    if (outputBuffer != null && safeSize > 0) {
                        outputBuffer.position(bufferInfo.offset)
                        outputBuffer.limit(bufferInfo.offset + safeSize)
                        if (pcmFloat) {
                            val floats = FloatArray(safeSize / 4)
                            outputBuffer.asFloatBuffer().get(floats)
                            for (index in floats.indices step channels) {
                                var sum = 0f
                                for (channel in 0 until channels) {
                                    if (index + channel < floats.size) sum += floats[index + channel]
                                }
                                val mono = sum / channels
                                accumulator += (mono * mono).toDouble()
                                spectral.push(mono)
                                accumulated++
                                if (accumulated == hopSamples) {
                                    energies += (accumulator / hopSamples).toFloat()
                                    accumulator = 0.0
                                    accumulated = 0
                                }
                            }
                        } else {
                            val shorts = ShortArray(safeSize / 2)
                            outputBuffer.asShortBuffer().get(shorts)
                            for (index in shorts.indices step channels) {
                                var sum = 0f
                                for (channel in 0 until channels) {
                                    if (index + channel < shorts.size) sum += shorts[index + channel] / 32768f
                                }
                                val mono = sum / channels
                                accumulator += (mono * mono).toDouble()
                                spectral.push(mono)
                                accumulated++
                                if (accumulated == hopSamples) {
                                    energies += (accumulator / hopSamples).toFloat()
                                    accumulator = 0.0
                                    accumulated = 0
                                }
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outputIndex, false)
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                } else if (outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    if (inputDone && bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                }
            }
        } finally {
            try {
                codec.stop()
            } catch (_: Exception) {
            }
            codec.release()
            extractor.release()
        }
        if (accumulated > hopSamples / 2) {
            energies += (accumulator / accumulated).toFloat()
        }
        return Envelope(
            energies = energies.toFloatArray(),
            flux = spectral.values(),
            hopMs = HOP_SECONDS * 1000f,
            fluxOffsetMs = windowSamples * 1000f / sampleRate
        )
    }

    /**
     * Turns the decoded mono stream into a spectral-flux curve, one value per hop, without
     * keeping the song in memory: a ring buffer of one window is all it holds.
     */
    private class SpectralFluxTracker(
        private val windowSize: Int,
        private val hopSamples: Int
    ) {
        private val ring = FloatArray(windowSize)
        private val linear = FloatArray(windowSize)
        private val flux = ArrayList<Float>(512)
        private var writeIndex = 0
        private var seen = 0L
        private var sinceHop = 0
        private var previous: FloatArray? = null

        fun push(sample: Float) {
            ring[writeIndex] = sample
            writeIndex = (writeIndex + 1) % windowSize
            seen += 1
            sinceHop += 1
            if (seen >= windowSize && sinceHop >= hopSamples) {
                sinceHop = 0
                frame()
            }
        }

        fun values(): FloatArray = flux.toFloatArray()

        private fun frame() {
            for (offset in 0 until windowSize) {
                linear[offset] = ring[(writeIndex + offset) % windowSize]
            }
            val spectrum = OnsetDsp.windowedMagnitudes(linear)
            val prior = previous
            var sum = 0f
            if (prior != null) {
                for (bin in spectrum.indices) {
                    val difference = ln(1f + spectrum[bin]) - ln(1f + prior[bin])
                    if (difference > 0f) sum += difference
                }
            }
            flux += sum
            previous = spectrum
        }
    }

    private fun nextPowerOfTwo(value: Int): Int {
        var size = 2
        while (size < value) size = size shl 1
        return size
    }

    private fun detectOnsets(energies: FloatArray): IntArray {
        if (energies.size < 4) return IntArray(0)
        val logEnergy = FloatArray(energies.size) { ln(1.0 + energies[it].toDouble()).toFloat() }
        val flux = FloatArray(energies.size)
        for (index in 1 until logEnergy.size) {
            flux[index] = max(0f, logEnergy[index] - logEnergy[index - 1])
        }
        var global = 0f
        for (value in flux) global += value
        global /= flux.size.coerceAtLeast(1)
        val peaks = ArrayList<Int>()
        var lastPeak = -Int.MAX_VALUE
        for (index in 1 until flux.size - 1) {
            val from = (index - THRESHOLD_WINDOW).coerceAtLeast(0)
            val to = (index + THRESHOLD_WINDOW).coerceAtMost(flux.size - 1)
            var local = 0f
            for (i in from..to) local += flux[i]
            local /= (to - from + 1)
            val threshold = local * 1.4f + global * 0.25f
            val isPeak = flux[index] > threshold && flux[index] >= flux[index - 1] && flux[index] >= flux[index + 1]
            if (isPeak) {
                val minGap = (MIN_GAP_MS / (HOP_SECONDS * 1000f)).toInt().coerceAtLeast(1)
                if (index - lastPeak >= minGap) {
                    peaks += index
                    lastPeak = index
                }
            }
        }
        return peaks.toIntArray()
    }

    private fun estimateBpm(energies: FloatArray, hopMs: Float): Int {
        if (energies.size < 64) return 0
        val flux = FloatArray(energies.size)
        for (index in 1 until energies.size) {
            flux[index] = max(0f, sqrt(energies[index]) - sqrt(energies[index - 1]))
        }
        val hopSeconds = hopMs / 1000f
        val minLag = (60f / 200f / hopSeconds).toInt().coerceAtLeast(1)
        val maxLag = (60f / 60f / hopSeconds).toInt().coerceAtMost(flux.size / 2)
        if (maxLag <= minLag) return 0
        var bestLag = 0
        var bestScore = -1f
        for (lag in minLag..maxLag) {
            var score = 0f
            var index = 0
            while (index + lag < flux.size) {
                score += flux[index] * flux[index + lag]
                index++
            }
            score /= (flux.size - lag).coerceAtLeast(1)
            if (score > bestScore) {
                bestScore = score
                bestLag = lag
            }
        }
        if (bestLag == 0 || bestScore <= 0f) return 0
        val bpm = (60f / (bestLag * hopSeconds)).toInt()
        return bpm.coerceIn(0, 240)
    }

    /**
     * How much the detected beats can be trusted: a steady beat spacing over a good number
     * of beats is confident; a scattering of noise peaks is not, and the caller then falls
     * back to even timing instead of guessing.
     */
    private fun confidenceOf(beats: List<Long>): Float {
        if (beats.size < 8) return 0f
        val intervals = beats.zipWithNext { first, second -> second - first }.filter { it > 0 }
        if (intervals.isEmpty()) return 0f
        val median = intervals.sorted()[intervals.size / 2]
        if (median <= 0) return 0f
        val consistent = intervals.count { abs(it - median) <= median / 4 }
        val regularity = consistent.toFloat() / intervals.size
        val density = (beats.size / 40f).coerceAtMost(1f)
        return (regularity * 0.8f + density * 0.2f).coerceIn(0f, 1f)
    }

    private companion object {
        const val HOP_SECONDS = 0.0232f
        const val MIN_GAP_MS = 150f
        const val THRESHOLD_WINDOW = 8
        const val MAX_DECODE_MS = 120_000L
    }
}
