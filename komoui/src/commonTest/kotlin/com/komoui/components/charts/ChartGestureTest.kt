package com.komoui.components.charts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ChartGestureTest {

    @Test
    fun picksTheSlotUnderTheFinger() {
        // 4 columns over [10, 110): slots are 25 wide.
        assertEquals(0, columnAt(10f, 10f, 100f, 4))
        assertEquals(0, columnAt(34f, 10f, 100f, 4))
        assertEquals(1, columnAt(35f, 10f, 100f, 4))
        assertEquals(2, columnAt(60f, 10f, 100f, 4))
        assertEquals(3, columnAt(109f, 10f, 100f, 4))
    }

    @Test
    fun clampsOutsideThePlot() {
        assertEquals(0, columnAt(-50f, 10f, 100f, 4))
        assertEquals(0, columnAt(0f, 10f, 100f, 4))
        assertEquals(3, columnAt(110f, 10f, 100f, 4))
        assertEquals(3, columnAt(5000f, 10f, 100f, 4))
    }

    @Test
    fun scrolledContentCoordinatesPickFarColumns() {
        // 24 columns of 48 px: content is 1152 px wide, x is a content coordinate beyond the viewport.
        assertEquals(20, columnAt(20 * 48f + 1f, 0f, 1152f, 24))
        assertEquals(23, columnAt(1151f, 0f, 1152f, 24))
    }

    @Test
    fun singleColumnAlwaysWins() {
        assertEquals(0, columnAt(-1f, 0f, 100f, 1))
        assertEquals(0, columnAt(99f, 0f, 100f, 1))
        assertEquals(0, columnAt(500f, 0f, 100f, 1))
    }

    @Test
    fun nothingToPick() {
        assertNull(columnAt(10f, 0f, 100f, 0))
        assertNull(columnAt(10f, 0f, 100f, -1))
        assertNull(columnAt(10f, 0f, 0f, 4))
        assertNull(columnAt(10f, 0f, -5f, 4))
    }
}
