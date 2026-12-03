package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BreadcrumbItemsTest {

    // Items as their index, an ellipsis as the hidden range, for compact expectations.
    private fun slots(count: Int, max: Int): List<Any> =
        breadcrumbSlots(count, max).map {
            when (it) {
                is BreadcrumbSlot.Item -> it.index
                is BreadcrumbSlot.Ellipsis -> it.hidden
            }
        }

    @Test
    fun noCollapseByDefault() {
        assertEquals(listOf(0, 1, 2, 3, 4), slots(5, Int.MAX_VALUE))
    }

    @Test
    fun exactFitIsNotCollapsed() {
        assertEquals(listOf(0, 1, 2, 3, 4), slots(5, 5))
        assertEquals(listOf(0, 1, 2), slots(3, 3))
    }

    @Test
    fun collapsesTheMiddleOnceOverTheLimit() {
        // The ellipsis counts as a slot: first + ellipsis + last 3 = 5.
        assertEquals(listOf<Any>(0, 1..2, 3, 4, 5), slots(6, 5))
        assertEquals(listOf<Any>(0, 1..7, 8, 9), slots(10, 4))
    }

    @Test
    fun maxVisibleThreeKeepsFirstAndLast() {
        assertEquals(listOf<Any>(0, 1..8, 9), slots(10, 3))
        assertEquals(listOf<Any>(0, 1..2, 3), slots(4, 3))
    }

    @Test
    fun tinyMaxVisibleIsClampedSoFirstAndLastStayShown() {
        for (max in listOf(2, 1, 0, -5)) assertEquals(slots(10, 3), slots(10, max), "max $max")
        // A trail that fits in 3 slots never collapses, however small the limit.
        assertEquals(listOf(0, 1, 2), slots(3, 1))
        assertEquals(listOf(0, 1), slots(2, 0))
    }

    @Test
    fun everySlotCountIsAtMostMaxVisible() {
        for (count in 0..12) for (max in 3..12) {
            assertTrue(breadcrumbSlots(count, max).size <= max, "count $count, max $max")
        }
    }

    @Test
    fun hiddenRangeAndShownItemsCoverEveryIndexOnce() {
        val covered = breadcrumbSlots(9, 4).flatMap {
            when (it) {
                is BreadcrumbSlot.Item -> listOf(it.index)
                is BreadcrumbSlot.Ellipsis -> it.hidden.toList()
            }
        }
        assertEquals((0 until 9).toList(), covered)
    }

    @Test
    fun emptyAndSingleItem() {
        assertTrue(breadcrumbSlots(0, 3).isEmpty())
        assertTrue(breadcrumbSlots(-1, 3).isEmpty())
        assertEquals(listOf(0), slots(1, 3))
    }
}
