package com.komoui.components.charts

import kotlin.test.Test
import kotlin.test.assertEquals

class ChartTooltipTest {

    @Test
    fun prefersTheRightOfTheLineWithTheGap() {
        // Line at 100, 80 wide tooltip, 8 gap, bounds [0, 400].
        assertEquals(108f, tooltipX(100f, 80f, 8f, 0f, 400f))
    }

    @Test
    fun staysOnTheRightWhenItFitsExactly() {
        // 312 + 8 + 80 = 400: touches the right bound, still fits.
        assertEquals(320f, tooltipX(312f, 80f, 8f, 0f, 400f))
    }

    @Test
    fun flipsLeftWhenTheRightOverflows() {
        // 392 + 8 + 80 > 400, so it sits left of the line: 392 - 8 - 80.
        assertEquals(304f, tooltipX(392f, 80f, 8f, 0f, 400f))
    }

    @Test
    fun flipDependsOnTheMeasuredWidth() {
        // Same line, wider tooltip no longer fits right.
        assertEquals(308f, tooltipX(300f, 80f, 8f, 0f, 400f))
        assertEquals(192f, tooltipX(300f, 100f, 8f, 0f, 400f))
    }

    @Test
    fun clampsWhenNeitherSideFits() {
        // Bounds 100 wide, tooltip 90: right overflows, left (50 - 8 - 90 = -48) underflows -> pins to the left edge.
        assertEquals(0f, tooltipX(50f, 90f, 8f, 0f, 100f))
        // Left side partially outside a scrolled viewport [500, 600] -> pinned to its left edge.
        assertEquals(500f, tooltipX(510f, 90f, 8f, 500f, 600f))
    }

    @Test
    fun usesTheVisibleViewportNotTheContentWidth() {
        // Content is 1000 wide but the viewport is [300, 500]: a line at 480 flips left inside the viewport.
        assertEquals(392f, tooltipX(480f, 80f, 8f, 300f, 500f))
        // A line left of the viewport keeps the tooltip on-screen at the viewport's left edge.
        assertEquals(300f, tooltipX(100f, 80f, 8f, 300f, 500f))
    }

    @Test
    fun tooltipWiderThanTheBoundsPinsToTheLeftEdge() {
        assertEquals(10f, tooltipX(50f, 200f, 8f, 10f, 110f))
    }
}
