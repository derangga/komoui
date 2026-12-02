package com.komoui.components.charts

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PolarChartCommonTest {

    private val center = Offset(100f, 100f)

    @Test
    fun normalizeDegreesWrapsIntoCircle() {
        assertEquals(0f, normalizeDegrees(360f), 1e-4f)
        assertEquals(350f, normalizeDegrees(-10f), 1e-4f)
        assertEquals(10f, normalizeDegrees(730f), 1e-4f)
    }

    @Test
    fun angleIsZeroAtTwelveAndClockwise() {
        assertEquals(0f, polarAngleOf(Offset(100f, 0f), center), 1e-3f)
        assertEquals(90f, polarAngleOf(Offset(200f, 100f), center), 1e-3f)
        assertEquals(180f, polarAngleOf(Offset(100f, 200f), center), 1e-3f)
        assertEquals(270f, polarAngleOf(Offset(0f, 100f), center), 1e-3f)
    }

    @Test
    fun polarPointInvertsAngle() {
        val p = polarPoint(center, 50f, 90f)
        assertEquals(150f, p.x, 1e-3f)
        assertEquals(100f, p.y, 1e-3f)
        val top = polarPoint(center, 50f, 0f)
        assertEquals(100f, top.x, 1e-3f)
        assertEquals(50f, top.y, 1e-3f)
    }

    @Test
    fun angleInArcWrapsPastTwelve() {
        assertTrue(angleInArc(10f, 350f, 30f))
        assertTrue(angleInArc(355f, 350f, 30f))
        assertFalse(angleInArc(40f, 350f, 30f))
        assertTrue(angleInArc(123f, 0f, 360f))
    }

    @Test
    fun frameIsLargestCircleMinusInset() {
        val f = polarFrame(300f, 200f, 6f)
        assertEquals(Offset(150f, 100f), f.center)
        assertEquals(94f, f.outerRadius, 1e-4f)
        assertTrue(polarFrame(0f, 0f, 6f).isEmpty)
        assertTrue(polarFrame(8f, 8f, 6f).isEmpty)
    }

    @Test
    fun percentUsesOneDecimalOnlyWhenNeeded() {
        assertEquals("0%", formatPercent(0f))
        assertEquals("45%", formatPercent(0.45f))
        assertEquals("100%", formatPercent(1f))
        assertEquals("33.3%", formatPercent(0.333f))
        assertEquals("0.5%", formatPercent(0.005f))
        assertEquals("100%", formatPercent(2f))
    }

    @Test
    fun tooltipSitsAboveAnchorCentered() {
        assertEquals(Offset(80f, 72f), polarTooltipOrigin(Offset(100f, 100f), 40f, 20f, 200f, 200f, 8f))
    }

    @Test
    fun tooltipFlipsBelowWhenNoRoomAbove() {
        assertEquals(Offset(80f, 18f), polarTooltipOrigin(Offset(100f, 10f), 40f, 20f, 200f, 200f, 8f))
    }

    @Test
    fun tooltipIsClampedIntoBounds() {
        assertEquals(0f, polarTooltipOrigin(Offset(5f, 100f), 40f, 20f, 200f, 200f, 8f).x)
        assertEquals(160f, polarTooltipOrigin(Offset(199f, 100f), 40f, 20f, 200f, 200f, 8f).x)
        assertEquals(10f, polarTooltipOrigin(Offset(100f, 190f), 40f, 50f, 200f, 60f, 8f).y)
        // Wider than the bounds pins to the left edge.
        assertEquals(0f, polarTooltipOrigin(Offset(100f, 100f), 300f, 20f, 200f, 200f, 8f).x)
    }

    @Test
    fun toggledAddsAndRemoves() {
        assertEquals(setOf("a"), emptySet<String>().toggled("a"))
        assertEquals(emptySet(), setOf("a").toggled("a"))
    }

    @Test
    fun drawableValuesArePositiveAndFinite() {
        assertTrue(isDrawableValue(0.1f))
        assertFalse(isDrawableValue(0f))
        assertFalse(isDrawableValue(-1f))
        assertFalse(isDrawableValue(Float.NaN))
        assertFalse(isDrawableValue(Float.POSITIVE_INFINITY))
    }
}
