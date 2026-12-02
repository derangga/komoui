package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaginationItemsTest {

    private val gap = PaginationItem.Ellipsis

    // Pages as Int, ellipsis as null, for compact expectations.
    private fun items(page: Int, count: Int, sibling: Int = 1, boundary: Int = 1): List<Int?> =
        paginationItems(page, count, sibling, boundary).map { (it as? PaginationItem.Page)?.number }

    @Test
    fun smallPageCountShowsAllPagesWithoutEllipsis() {
        assertEquals(listOf(1, 2, 3, 4, 5), items(3, 5))
        assertEquals((1..7).toList(), items(1, 7))
        assertEquals((1..7).toList(), items(4, 7))
    }

    @Test
    fun firstPageShowsLeadingRunThenEllipsis() {
        assertEquals(listOf(1, 2, 3, 4, 5, null, 20), items(1, 20))
    }

    @Test
    fun middlePageShowsTwoEllipses() {
        assertEquals(listOf(1, null, 9, 10, 11, null, 20), items(10, 20))
    }

    @Test
    fun lastPageShowsEllipsisThenTrailingRun() {
        assertEquals(listOf(1, null, 16, 17, 18, 19, 20), items(20, 20))
    }

    @Test
    fun singlePageGapShowsThePageInsteadOfEllipsis() {
        // Page 2 is the only hidden page on the left, so it is shown.
        assertEquals(listOf(1, 2, 3, 4, 5, null, 20), items(4, 20))
        // Page 19 is the only hidden page on the right.
        assertEquals(listOf(1, null, 16, 17, 18, 19, 20), items(17, 20))
    }

    @Test
    fun itemCountStaysConstantWhilePaging() {
        for (page in 1..20) assertEquals(7, items(page, 20).size, "page $page")
        for (page in 1..20) assertEquals(9, items(page, 20, sibling = 2).size, "page $page, siblings 2")
    }

    @Test
    fun singlePageCountShowsOnlyPageOne() {
        assertEquals(listOf(1), items(1, 1))
    }

    @Test
    fun nonPositivePageCountIsEmpty() {
        assertTrue(paginationItems(1, 0, 1, 1).isEmpty())
        assertTrue(paginationItems(1, -3, 1, 1).isEmpty())
    }

    @Test
    fun outOfRangePageIsCoerced() {
        assertEquals(items(1, 20), items(0, 20))
        assertEquals(items(1, 20), items(-5, 20))
        assertEquals(items(20, 20), items(99, 20))
    }

    @Test
    fun siblingCountZero() {
        assertEquals(listOf(1, null, 10, null, 20), items(10, 20, sibling = 0))
        assertEquals(listOf(1, 2, 3, null, 20), items(1, 20, sibling = 0))
    }

    @Test
    fun siblingCountTwo() {
        assertEquals(listOf(1, null, 8, 9, 10, 11, 12, null, 20), items(10, 20, sibling = 2))
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, null, 20), items(1, 20, sibling = 2))
    }

    @Test
    fun ellipsisIsTheEllipsisObject() {
        assertEquals(gap, paginationItems(1, 20, 1, 1)[5])
    }
}
