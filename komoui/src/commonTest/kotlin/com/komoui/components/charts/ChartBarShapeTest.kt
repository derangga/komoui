package com.komoui.components.charts

import kotlin.test.Test
import kotlin.test.assertEquals

class ChartBarShapeTest {

    @Test
    fun positiveBarRoundsOnlyTheTop() {
        assertEquals(BarCornerRadii(top = 4f, bottom = 0f), barCornerRadii(towardTop = true, radiusPx = 4f, barWidth = 40f, barHeight = 100f))
    }

    @Test
    fun negativeBarRoundsOnlyTheBottom() {
        assertEquals(BarCornerRadii(top = 0f, bottom = 4f), barCornerRadii(towardTop = false, radiusPx = 4f, barWidth = 40f, barHeight = 100f))
    }

    @Test
    fun radiusIsClampedToHalfTheWidth() {
        assertEquals(5f, barCornerRadii(true, radiusPx = 20f, barWidth = 10f, barHeight = 100f).top)
    }

    @Test
    fun radiusIsClampedToTheHeightOfAShortBar() {
        assertEquals(2f, barCornerRadii(true, radiusPx = 8f, barWidth = 40f, barHeight = 2f).top)
        assertEquals(2f, barCornerRadii(false, radiusPx = 8f, barWidth = 40f, barHeight = 2f).bottom)
    }

    @Test
    fun degenerateInputsGiveNoRadius() {
        assertEquals(BarCornerRadii(0f, 0f), barCornerRadii(true, radiusPx = 4f, barWidth = 40f, barHeight = 0f))
        assertEquals(BarCornerRadii(0f, 0f), barCornerRadii(false, radiusPx = -3f, barWidth = 40f, barHeight = 10f))
        assertEquals(BarCornerRadii(0f, 0f), barCornerRadii(true, radiusPx = 4f, barWidth = 0f, barHeight = 10f))
    }

    @Test
    fun pointMarkersSkippedWhenOffOrDense() {
        val raw = listOf(androidx.compose.ui.geometry.Offset(1f, 2f))
        assertEquals(raw, pointMarkerPositions(raw, show = true, slotWidth = 40f, dotPx = 3f))
        assertEquals(emptyList(), pointMarkerPositions(raw, show = false, slotWidth = 40f, dotPx = 3f))
        assertEquals(emptyList(), pointMarkerPositions(raw, show = true, slotWidth = 8f, dotPx = 3f))
    }
}
