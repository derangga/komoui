package com.komoui.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class DataTableTest {

    @Test
    fun pageCountIsAtLeastOneForEmptyList() {
        assertEquals(1, dataTablePageCount(0, 10))
    }

    @Test
    fun pageCountRoundsUp() {
        assertEquals(1, dataTablePageCount(10, 10))
        assertEquals(2, dataTablePageCount(11, 10))
        assertEquals(3, dataTablePageCount(15, 5))
        assertEquals(1, dataTablePageCount(3, Int.MAX_VALUE))
    }

    @Test
    fun pageCountTreatsNonPositiveSizeAsOne() {
        assertEquals(4, dataTablePageCount(4, 0))
    }

    @Test
    fun clampKeepsIndexInRange() {
        assertEquals(0, clampPageIndex(-3, 5))
        assertEquals(2, clampPageIndex(2, 5))
        assertEquals(4, clampPageIndex(9, 5))
        assertEquals(0, clampPageIndex(9, 1))
    }

    @Test
    fun pageItemsSlicesRows() {
        val rows = (1..7).toList()
        assertEquals(listOf(1, 2, 3), dataTablePageItems(rows, 0, 3))
        assertEquals(listOf(4, 5, 6), dataTablePageItems(rows, 1, 3))
        assertEquals(listOf(7), dataTablePageItems(rows, 2, 3))
        assertEquals(emptyList(), dataTablePageItems(emptyList<Int>(), 0, 3))
    }

    @Test
    fun pageSizeChangeKeepsFirstRowVisible() {
        // Page 2 of size 10 starts at row 20; with size 5 that row is on page 4.
        assertEquals(4, pageIndexAfterPageSizeChange(2, 10, 5, 100))
        // Row 20 with size 20 is on page 1.
        assertEquals(1, pageIndexAfterPageSizeChange(2, 10, 20, 100))
        // Row 15 with size 10 is on page 1 (rounds down).
        assertEquals(1, pageIndexAfterPageSizeChange(3, 5, 10, 100))
    }

    @Test
    fun pageSizeChangeClampsToNewPageCount() {
        assertEquals(1, pageIndexAfterPageSizeChange(9, 1, 5, 7))
        assertEquals(0, pageIndexAfterPageSizeChange(0, 10, 5, 0))
    }

    @Test
    fun ignoredPageSizeChangeKeepsThePage() {
        // The user picked 20 on page 4, but the controlled size is still 10.
        assertEquals(4, pageIndexAtPageSize(4, 10, 10, 100))
    }

    @Test
    fun appliedPageSizeChangeKeepsFirstRowVisible() {
        // Row 40, first on page 4 of size 10, is on page 2 of size 20.
        assertEquals(2, pageIndexAtPageSize(4, 10, 20, 100))
        // Applied later, after moving on to row 60: page 3 of size 20.
        assertEquals(3, pageIndexAtPageSize(6, 10, 20, 100))
        // Applied together with a shrink to 25 rows: page 9 clamps to row 20, on page 5 of size 4.
        assertEquals(5, pageIndexAtPageSize(9, 10, 4, 25))
    }

    @Test
    fun sortCyclesNoneAscDescNone() {
        val none = SortState()
        val asc = nextSort(none, "a")
        assertEquals(SortState("a", SortDirection.ASC), asc)
        val desc = nextSort(asc, "a")
        assertEquals(SortState("a", SortDirection.DESC), desc)
        assertEquals(SortState(null, SortDirection.NONE), nextSort(desc, "a"))
    }

    @Test
    fun sortSwitchingColumnStartsAscending() {
        assertEquals(
            SortState("b", SortDirection.ASC),
            nextSort(SortState("a", SortDirection.DESC), "b")
        )
    }

    @Test
    fun sortedItemsFollowsDirection() {
        val columns = listOf(
            DataTableColumn<Int>("n", "N", 10.dp, sortable = true, comparator = naturalOrder(), cell = {})
        )
        val rows = listOf(3, 1, 2)
        assertEquals(listOf(1, 2, 3), sortedItems(rows, columns, SortState("n", SortDirection.ASC)))
        assertEquals(listOf(3, 2, 1), sortedItems(rows, columns, SortState("n", SortDirection.DESC)))
        assertEquals(rows, sortedItems(rows, columns, SortState("n", SortDirection.NONE)))
        assertEquals(rows, sortedItems(rows, columns, SortState("missing", SortDirection.ASC)))
    }
}
