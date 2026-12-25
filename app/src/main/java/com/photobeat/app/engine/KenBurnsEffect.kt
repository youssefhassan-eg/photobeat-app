package com.photobeat.app.engine

import android.graphics.Matrix
import android.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.MatrixTransformation

/**
 * Slow zoom over the life of one still image, alternating direction per photo.
 *
 * Media3 timestamps inside a sequence are not documented as restarting per item, and the two
 * possible timelines need different maths: with a per-item timeline the timestamp already
 * starts at zero, with a sequence timeline it carries the offset of everything before it.
 * The first frame of each item tells which one is in use, so the zoom is correct either way.
 * Every frame is logged so a device run can prove the real numbers.
 */
@UnstableApi
class KenBurnsEffect(
    private val startUs: Long,
    private val durationUs: Long,
    private val zoomIn: Boolean,
    private val scaleDelta: Float = 0.12f
) : MatrixTransformation {

    private var perItemTimeline: Boolean? = null
    private var framesSeen = 0

    override fun getGlMatrixArray(presentationTimeUs: Long): FloatArray {
        val scale = scaleAt(presentationTimeUs)
        return floatArrayOf(
            scale, 0f, 0f, 0f,
            0f, scale, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )
    }

    override fun getMatrix(presentationTimeUs: Long): Matrix {
        val scale = scaleAt(presentationTimeUs)
        return Matrix().apply { setScale(scale, scale) }
    }

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean = false

    private fun scaleAt(presentationTimeUs: Long): Float {
        val localUs = localTimeUs(presentationTimeUs)
        val progress = if (durationUs <= 0L) {
            0f
        } else {
            (localUs.toFloat() / durationUs.toFloat()).coerceIn(0f, 1f)
        }
        val start = 1f
        val end = 1f + scaleDelta
        val scale = if (zoomIn) start + (end - start) * progress else end - (end - start) * progress
        framesSeen++
        if (framesSeen % LOG_EVERY == 1) {
            Log.d(
                TAG,
                "t=$presentationTimeUs startUs=$startUs durationUs=$durationUs localUs=$localUs " +
                    "progress=$progress scale=$scale timeline=${timelineName()}"
            )
        }
        return scale
    }

    private fun localTimeUs(presentationTimeUs: Long): Long {
        val perItem = perItemTimeline ?: detectTimeline(presentationTimeUs)
        return if (perItem) {
            presentationTimeUs.coerceAtLeast(0L)
        } else {
            (presentationTimeUs - startUs).coerceAtLeast(0L)
        }
    }

    private fun detectTimeline(firstFrameUs: Long): Boolean {
        // A later item that starts at zero can only be on a per-item timeline.
        val perItem = startUs > 0L && firstFrameUs < startUs
        perItemTimeline = perItem
        Log.d(
            TAG,
            "detect startUs=$startUs durationUs=$durationUs firstFrameUs=$firstFrameUs " +
                "timeline=${if (perItem) "per-item" else "sequence"}"
        )
        return perItem
    }

    private fun timelineName(): String = when (perItemTimeline) {
        true -> "per-item"
        false -> "sequence"
        null -> "unknown"
    }

    companion object {
        const val TAG = "PhotoBeatKenBurns"
        private const val LOG_EVERY = 15
    }
}
