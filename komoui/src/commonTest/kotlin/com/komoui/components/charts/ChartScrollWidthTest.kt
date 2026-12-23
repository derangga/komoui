package com.komoui.components.charts

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartScrollWidthTest {

    @Test
    fun givesEveryColumnItsMinimumWidth() {
        assertEquals(560.dp, scrollContentWidth(10, 56.dp, viewport = 300.dp, max = 1000.dp))
    }

    @Test
    fun neverNarrowerThanTheViewport() {
        assertEquals(300.dp, scrollContentWidth(2, 56.dp, viewport = 300.dp, max = 1000.dp))
        assertEquals(300.dp, scrollContentWidth(0, 56.dp, viewport = 300.dp, max = 1000.dp))
    }

    @Test
    fun cappedAtTheMaximum() {
        assertEquals(1000.dp, scrollContentWidth(5000, 56.dp, viewport = 300.dp, max = 1000.dp))
    }
}
