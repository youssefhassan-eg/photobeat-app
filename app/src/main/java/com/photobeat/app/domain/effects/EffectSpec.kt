package com.photobeat.app.domain.effects

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.ColorFilter
import com.photobeat.app.domain.model.FrameShape

/**
 * The numbers behind the look of a photo, kept as plain data so they can be tested without a
 * device or a bitmap. "Original" is always neutral: nothing here reduces the clarity of a
 * photo unless the user asked for it.
 */
data class EffectSpec(
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    val warmth: Float = 0f,
    val circular: Boolean = false,
    val cornerFraction: Float = 0f,
    val border: Boolean = false,
    val vignette: Boolean = false,
    val gradient: Boolean = false
) {
    /** True when the photo would come out exactly as it was taken. */
    val isNeutral: Boolean
        get() = saturation == 1f && contrast == 1f && warmth == 0f &&
            !circular && cornerFraction == 0f && !border && !vignette && !gradient
}

object EffectSpecs {

    fun forSettings(settings: AppSettings): EffectSpec = EffectSpec(
        saturation = saturationOf(settings.colorFilter),
        contrast = contrastOf(settings.colorFilter),
        warmth = warmthOf(settings.colorFilter),
        circular = settings.frameShape == FrameShape.CIRCLE,
        cornerFraction = when (settings.frameShape) {
            FrameShape.CIRCLE -> 0f
            FrameShape.ROUNDED -> 0.06f
            FrameShape.THIN_BORDER -> 0.04f
            FrameShape.FULL -> 0f
        },
        border = settings.frameShape == FrameShape.THIN_BORDER,
        vignette = settings.vignette,
        gradient = settings.gradient
    )

    fun saturationOf(filter: ColorFilter): Float = when (filter) {
        ColorFilter.ORIGINAL -> 1f
        ColorFilter.BLACK_AND_WHITE -> 0f
        ColorFilter.WARM -> 1.05f
        ColorFilter.COOL -> 1f
        ColorFilter.VINTAGE -> 0.75f
        ColorFilter.HIGH_CONTRAST -> 1f
    }

    fun contrastOf(filter: ColorFilter): Float = when (filter) {
        ColorFilter.ORIGINAL -> 1f
        ColorFilter.BLACK_AND_WHITE -> 1.05f
        ColorFilter.WARM -> 1.02f
        ColorFilter.COOL -> 1.02f
        ColorFilter.VINTAGE -> 0.95f
        ColorFilter.HIGH_CONTRAST -> 1.25f
    }

    /** Positive pushes red and pulls blue, negative the other way. */
    fun warmthOf(filter: ColorFilter): Float = when (filter) {
        ColorFilter.WARM -> 0.06f
        ColorFilter.COOL -> -0.06f
        ColorFilter.VINTAGE -> 0.03f
        else -> 0f
    }
}
