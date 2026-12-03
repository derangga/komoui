package com.komoui.components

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
}
