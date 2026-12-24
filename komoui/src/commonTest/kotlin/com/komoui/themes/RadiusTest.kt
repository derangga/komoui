package com.komoui.themes

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RadiusTest {

    private fun KomoRadius.sizes(): List<Dp> = listOf(radius, sm, md, lg, xl, xxl, xl3, full)

    @Test
    fun defaultRadiusKeepsItsValues() {
        assertEquals(listOf(8.dp, 4.dp, 6.dp, 8.dp, 12.dp, 16.dp, 20.dp, 999.dp), Radius.sizes())
    }

    @Test
    fun sameBaseIsEqual() {
        assertEquals(komoRadius(12.dp), komoRadius(12.dp))
        assertEquals(komoRadius(12.dp).hashCode(), komoRadius(12.dp).hashCode())
    }

    @Test
    fun smallBaseHasNoNegativeSize() {
        listOf(0.dp, 2.dp).forEach { base ->
            assertTrue(komoRadius(base).sizes().all { it >= 0.dp }, "base $base")
        }
    }
}
