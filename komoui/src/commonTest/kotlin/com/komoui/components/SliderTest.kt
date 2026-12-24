package com.komoui.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals

class SliderTest {

    @Test
    fun fractionIsPositionWithinRange() {
        assertEquals(0f, sliderActiveFraction(0f, 0f..1f))
        assertEquals(0.5f, sliderActiveFraction(0.5f, 0f..1f))
        assertEquals(1f, sliderActiveFraction(1f, 0f..1f))
        assertEquals(0.25f, sliderActiveFraction(25f, 0f..100f))
    }

    @Test
    fun nonZeroRangeStartIsOffset() {
        assertEquals(0f, sliderActiveFraction(10f, 10f..20f))
        assertEquals(0.5f, sliderActiveFraction(15f, 10f..20f))
        assertEquals(0.5f, sliderActiveFraction(0f, -10f..10f))
    }

    @Test
    fun outOfRangeValuesAreClamped() {
        assertEquals(0f, sliderActiveFraction(-5f, 0f..10f))
        assertEquals(1f, sliderActiveFraction(50f, 0f..10f))
    }

    @Test
    fun emptyRangeGivesZeroInsteadOfNaN() {
        assertEquals(0f, sliderActiveFraction(5f, 5f..5f))
        assertEquals(0f, sliderActiveFraction(7f, 5f..5f))
    }

    @Test
    fun activeTrackGrowsFromTheStartSide() {
        val track = Size(200f, 8f)
        assertEquals(Rect(0f, 0f, 50f, 8f), sliderActiveRect(track, 0.25f, isRtl = false))
        assertEquals(Rect(150f, 0f, 200f, 8f), sliderActiveRect(track, 0.25f, isRtl = true))
    }

    @Test
    fun activeTrackIsRoundedToWholePixels() {
        assertEquals(Rect(0f, 0f, 3f, 8f), sliderActiveRect(Size(10f, 8f), 0.26f, isRtl = false))
        assertEquals(Rect(7f, 0f, 10f, 8f), sliderActiveRect(Size(10f, 8f), 0.26f, isRtl = true))
    }

    @Test
    fun rangeTrackRunsBetweenTheTwoFractions() {
        val track = Size(200f, 8f)
        assertEquals(Rect(50f, 0f, 150f, 8f), sliderActiveRect(track, 0.75f, isRtl = false, startFraction = 0.25f))
        assertEquals(Rect(20f, 0f, 100f, 8f), sliderActiveRect(track, 0.9f, isRtl = true, startFraction = 0.5f))
    }

    @Test
    fun rangeTrackStaysInsideTheTrack() {
        val track = Size(200f, 8f)
        fun rect(start: Float, end: Float, range: ClosedFloatingPointRange<Float>) = sliderActiveRect(
            track,
            sliderActiveFraction(end, range),
            isRtl = false,
            startFraction = sliderActiveFraction(start, range),
        )
        assertEquals(Rect(0f, 0f, 200f, 8f), rect(-5f, 50f, 0f..10f))
        assertEquals(Rect(0f, 0f, 0f, 8f), rect(3f, 7f, 5f..5f))
        assertEquals(Rect(100f, 0f, 100f, 8f), rect(5f, 5f, 0f..10f))
    }
}
