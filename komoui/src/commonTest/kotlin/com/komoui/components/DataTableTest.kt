package com.komoui.components

import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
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
    fun pageItemsPastTheEndAreEmpty() {
        val rows = (1..7).toList()
        assertEquals(emptyList(), dataTablePageItems(rows, 3, 3))
        // pageIndex * pageSize and offset + pageSize are past Int.MAX_VALUE.
        assertEquals(emptyList(), dataTablePageItems(rows, Int.MAX_VALUE, Int.MAX_VALUE))
        assertEquals(rows, dataTablePageItems(rows, 0, Int.MAX_VALUE))
    }

    @Test
    fun rowsOnScreenAreSlicedOnlyWithoutTotalItems() {
        val rows = listOf(1, 2, 3, 4)
        assertEquals(listOf(4), dataTableRowsOnScreen(rows, null, 1, 3))
        // Server mode: the rows are the current page, cut to the page size.
        assertEquals(listOf(1, 2, 3), dataTableRowsOnScreen(rows, 100, 2, 3))
        assertEquals(emptyList(), dataTableRowsOnScreen(emptyList<Int>(), 100, 2, 3))
    }

    @Test
    fun pageItemsIgnoreLaterChanges() {
        val rows = mutableListOf(1, 2, 3, 4)
        val page = dataTablePageItems(rows, 0, 3)
        rows.clear()
        assertEquals(listOf(1, 2, 3), page)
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

    /** The pages shown as the row count goes through [itemCounts] at 10 rows per page. */
    private fun shownPages(initialPageIndex: Int, vararg itemCounts: Int): List<Int> {
        var kept = initialPageIndex
        var reached = false
        return itemCounts.map { count ->
            kept = pageIndexAfterRowsChange(kept, reached, count, 10)
            reached = reached || pageReachable(kept, count, 10)
            dataTableShownPage(kept, count, 10)
        }
    }

    @Test
    fun unreachedPageShowsOnceItemsArrive() {
        assertEquals(listOf(0, 4), shownPages(4, 0, 100))
        assertEquals(listOf(0, 1, 4), shownPages(4, 0, 20, 100))
    }

    @Test
    fun shrinkPastAReachedPageStaysClamped() {
        assertEquals(listOf(4, 1, 1), shownPages(4, 100, 15, 100))
        assertEquals(listOf(0, 1, 4, 1, 1), shownPages(4, 0, 20, 100, 15, 100))
    }

    @Test
    fun emptyListKeepsTheReachedPage() {
        assertEquals(listOf(4, 0, 4), shownPages(4, 100, 0, 100))
        // Refilled with fewer rows, it is an ordinary shrink.
        assertEquals(listOf(4, 0, 1, 1), shownPages(4, 100, 0, 20, 100))
    }

    @Test
    fun pageSizeChangeWhileEmptyKeepsFirstRow() {
        // Row 40 is on page 8 of size 5; row 50 is on page 2 of size 20.
        assertEquals(8, pageIndexAtPageSize(4, 10, 5, 0))
        assertEquals(2, pageIndexAtPageSize(5, 10, 20, 0))
        assertEquals(Int.MAX_VALUE, pageIndexAtPageSize(Int.MAX_VALUE, 10, 5, 0))
        // The converted page is held while the list stays empty, even once reached.
        assertEquals(8, pageIndexAfterRowsChange(8, true, 0, 5))
    }

    @Test
    fun pageSizeChangeOnAShortListKeepsTheShownRow() {
        // Page 4 was requested but 20 rows show page 1, whose first row (10) is on page 0 of size 20.
        assertEquals(0, pageIndexAtPageSize(4, 10, 20, 20))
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

    @Test
    fun headerCheckboxReflectsThePageSelection() {
        val page = setOf<Any>(1, 2)

        assertEquals(ToggleableState.Off, pageSelectionState(page, setOf(3)))
        assertEquals(ToggleableState.Indeterminate, pageSelectionState(page, setOf(2, 3)))
        assertEquals(ToggleableState.On, pageSelectionState(page, setOf(1, 2, 3)))
        assertEquals(ToggleableState.Off, pageSelectionState(emptySet(), setOf(1)))
    }

    private fun weighted(vararg columns: Pair<Int, Float>) = columns.mapIndexed { index, (width, weight) ->
        DataTableColumn<Int>("c$index", "C", width.dp, weight = weight, cell = {})
    }

    private fun widths(columns: List<DataTableColumn<Int>>, available: Dp, selection: Dp = 0.dp) =
        dataTableColumnWidths(columns, selection, available)

    @Test
    fun spareSpaceIsSharedByWeight() {
        assertEquals(listOf(150.dp, 250.dp), widths(weighted(100 to 1f, 100 to 3f), 400.dp))
    }

    @Test
    fun tooLittleSpaceKeepsTheWidths() {
        val columns = weighted(100 to 1f, 100 to 0f)
        assertEquals(listOf(100.dp, 100.dp), widths(columns, 150.dp))
        assertEquals(listOf(100.dp, 100.dp), widths(columns, 200.dp))
    }

    @Test
    fun onlyWeightedColumnsGrow() {
        assertEquals(listOf(100.dp, 300.dp, 50.dp), widths(weighted(100 to 0f, 100 to 1f, 50 to -2f), 450.dp))
    }

    @Test
    fun zeroWeightsKeepTheWidths() {
        assertEquals(listOf(100.dp, 80.dp), widths(weighted(100 to 0f, 80 to 0f), 500.dp))
        assertEquals(emptyList(), widths(weighted(), 500.dp))
    }

    @Test
    fun selectionColumnTakesItsWidthFirst() {
        assertEquals(listOf(252.dp), widths(weighted(100 to 1f), 300.dp, selection = 48.dp))
    }

    @Test
    fun unboundedWidthKeepsTheWidths() {
        assertEquals(listOf(100.dp), widths(weighted(100 to 1f), Dp.Infinity))
    }

    @Test
    fun widthsFillEveryPixel() {
        val density = 2.625f
        val columns = weighted(101 to 1f, 103 to 1f, 107 to 1f)
        val widths = dataTableColumnWidths(columns, 0.dp, (1000 / density).dp, density)
        assertEquals(1000, widths.sumOf { (it.value * density).roundToInt() })
    }
}
