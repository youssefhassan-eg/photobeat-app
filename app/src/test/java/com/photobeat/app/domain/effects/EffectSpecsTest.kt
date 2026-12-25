package com.photobeat.app.domain.effects

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.ColorFilter
import com.photobeat.app.domain.model.FrameShape
import com.photobeat.app.domain.model.ZoomSpeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EffectSpecsTest {

    @Test
    fun theDefaultsChangeNothing() {
        val spec = EffectSpecs.forSettings(AppSettings())
        assertTrue(spec.isNeutral)
        assertEquals(1f, spec.saturation, 0.0001f)
        assertEquals(1f, spec.contrast, 0.0001f)
        assertEquals(0f, spec.warmth, 0.0001f)
        assertFalse(spec.circular)
        assertFalse(spec.border)
        assertFalse(spec.vignette)
    }

    @Test
    fun blackAndWhiteRemovesColour() {
        val spec = EffectSpecs.forSettings(AppSettings(colorFilter = ColorFilter.BLACK_AND_WHITE))
        assertEquals(0f, spec.saturation, 0.0001f)
        assertFalse(spec.isNeutral)
    }

    @Test
    fun highContrastRaisesContrastWithoutChangingColour() {
        val spec = EffectSpecs.forSettings(AppSettings(colorFilter = ColorFilter.HIGH_CONTRAST))
        assertTrue(spec.contrast > 1.2f)
        assertEquals(1f, spec.saturation, 0.01f)
    }

    @Test
    fun warmAndCoolPushOppositeWays() {
        val warm = EffectSpecs.forSettings(AppSettings(colorFilter = ColorFilter.WARM))
        val cool = EffectSpecs.forSettings(AppSettings(colorFilter = ColorFilter.COOL))
        assertTrue(warm.warmth > 0f)
        assertTrue(cool.warmth < 0f)
    }

    @Test
    fun shapesAreExclusiveAndBordersOnlyWhereAsked() {
        val circle = EffectSpecs.forSettings(AppSettings(frameShape = FrameShape.CIRCLE))
        assertTrue(circle.circular)
        assertFalse(circle.border)

        val border = EffectSpecs.forSettings(AppSettings(frameShape = FrameShape.THIN_BORDER))
        assertTrue(border.border)
        assertFalse(border.circular)
        assertTrue(border.cornerFraction > 0f)
    }

    @Test
    fun aStillPhotoAsksForNoZoom() {
        assertEquals(0f, ZoomSpeed.NONE.delta, 0.0001f)
        assertTrue(ZoomSpeed.SLOW.delta < ZoomSpeed.NORMAL.delta)
        assertTrue(ZoomSpeed.NORMAL.delta < ZoomSpeed.FAST.delta)
    }
}
