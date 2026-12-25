package com.photobeat.app.domain.export

import com.photobeat.app.domain.model.SlotTiming
import com.photobeat.app.domain.model.Transition

/**
 * Turns the distribution timings into the exact sequence the encoder will consume.
 *
 * A fade is a dissolve between the two photos that meet, not a dip to black: the end of a
 * photo and the start of the next are mixed in three steps. Every photo slot keeps its
 * length, so the fade eats into the end of its own photo instead of stretching the video.
 *
 * Pure Kotlin, unit tested on the JVM.
 */
object ExportPlanBuilder {

    const val FADE_MS = 240L
    const val FADE_STEPS = 3
    private const val MIN_PHOTO_WITH_FADE_MS = 700L

    data class ExportItem(
        val photoIndex: Int,
        val durationMs: Long,
        val zoomIn: Boolean,
        val isFadeFrame: Boolean,
        /** The photo the fade dissolves into, or -1 for a plain photo frame. */
        val nextPhotoIndex: Int = -1,
        /** How far the fade has moved towards [nextPhotoIndex], 0..1. */
        val blend: Float = 0f
    )

    fun build(timings: List<SlotTiming>, transition: Transition): List<ExportItem> {
        val items = ArrayList<ExportItem>(timings.size * 4)
        timings.forEachIndexed { index, timing ->
            // Never fade after the last photo: the video must end on the last image.
            val isLast = index == timings.lastIndex
            val fade = !isLast &&
                transition == Transition.FADE &&
                timing.durationMs > MIN_PHOTO_WITH_FADE_MS
            val photoMs = if (fade) timing.durationMs - FADE_MS else timing.durationMs
            items += ExportItem(index, photoMs, timing.zoomIn, isFadeFrame = false)
            if (fade) {
                val step = FADE_MS / FADE_STEPS
                repeat(FADE_STEPS) { stepIndex ->
                    val last = stepIndex == FADE_STEPS - 1
                    items += ExportItem(
                        photoIndex = index,
                        // The last step lands exactly on the next photo's own frame.
                        durationMs = if (last) FADE_MS - step * (FADE_STEPS - 1) else step,
                        zoomIn = false,
                        isFadeFrame = true,
                        nextPhotoIndex = index + 1,
                        blend = (stepIndex + 1).toFloat() / (FADE_STEPS + 1)
                    )
                }
            }
        }
        return items
    }

    fun totalMs(items: List<ExportItem>): Long = items.sumOf { it.durationMs }
}
