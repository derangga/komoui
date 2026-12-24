package com.komoui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
class DataTableUiTest {

    @get:Rule
    val rule = createComposeRule()

    // No comparator: in server mode the header must sort without one.
    private val columns = listOf(
        DataTableColumn<String>("name", "Name", 160.dp, sortable = true, cell = { Text(it) })
    )

    private var items by mutableStateOf(listOf("Cherry", "Apple"))
    private var loading by mutableStateOf(false)
    private var total by mutableStateOf<Int?>(30)
    private var index by mutableStateOf<Int?>(null) // controlled when not null; the test applies it
    private val pages = mutableListOf<Int>()
    private val sizes = mutableListOf<Int>()
    private val sorts = mutableListOf<SortState>()
    private val clicked = mutableListOf<String>()

    private fun setTable(initialPageIndex: Int = 0) {
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                DataTable(
                    items = items,
                    columns = columns,
                    rowKey = { it },
                    enableSelection = true,
                    pageIndex = index,
                    initialPageIndex = initialPageIndex,
                    onPageIndexChange = { pages += it },
                    onPageSizeChange = { sizes += it },
                    onSortChange = { sorts += it },
                    onRowClick = { clicked += it },
                    totalItems = total,
                    loading = loading,
                ) {
                    Text("Page ${page + 1} of $pageCount")
                    Button(onClick = { next() }) { Text("Forward") }
                    Button(onClick = { setPageSize(5) }) { Text("Five") }
                }
            }
        }
    }

    private fun top(text: String) = rule.onNodeWithText(text).fetchSemanticsNode().positionInRoot.y

    @Test
    fun laterPageShowsItemsAsGivenAndCountsTotalItems() {
        setTable(initialPageIndex = 2)

        rule.onNodeWithText("Page 3 of 3").assertIsDisplayed()
        rule.onNodeWithText("Cherry").assertIsDisplayed()
        rule.onNodeWithText("Apple").assertIsDisplayed()
        rule.onNodeWithText("0 of 30 row(s) selected.").assertIsDisplayed()
    }

    @Test
    fun sortIsReportedAndRowsKeepTheirOrder() {
        setTable()

        rule.onNodeWithText("Name").performClick()

        assertEquals(listOf(SortState("name", SortDirection.ASC)), sorts)
        assertTrue(top("Cherry") < top("Apple"))
    }

    @Test
    fun pageIsKeptAndReportedWhileItemsAreEmpty() {
        setTable()

        rule.onNodeWithText("Forward").performClick()
        loading = true
        items = emptyList()
        rule.onNodeWithText("Page 2 of 3").assertIsDisplayed()
        rule.onNodeWithText("Forward").performClick()
        rule.onNodeWithText("Page 3 of 3").assertIsDisplayed()

        assertEquals(listOf(1, 2), pages)
    }

    @Test
    fun pageSizeChangeIsReported() {
        setTable(initialPageIndex = 1)

        rule.onNodeWithText("Five").performClick()

        assertEquals(listOf(5), sizes)
        // Row 10, first of page 2 at size 10, is on page 3 at size 5.
        assertEquals(listOf(2), pages)
        rule.onNodeWithText("Page 3 of 6").assertIsDisplayed()
    }

    @Test
    fun shrunkTotalReportsTheNewPageOnce() {
        total = 50
        setTable(initialPageIndex = 4)

        total = 12
        rule.onNodeWithText("Page 2 of 2").assertIsDisplayed()
        total = 11
        rule.onNodeWithText("Page 2 of 2").assertIsDisplayed()

        assertEquals(listOf(1), pages)
    }

    @Test
    fun shrunkTotalReportsAControlledIndexOnceEvenIfIgnored() {
        total = 50
        index = 4
        setTable()

        total = 8
        rule.onNodeWithText("Page 1 of 1").assertIsDisplayed()
        loading = true
        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()

        assertEquals(listOf(0), pages)
    }

    @Test
    fun unknownTotalReportsNothingWhenThePageExists() {
        total = 0
        index = 2
        setTable()

        total = 30
        rule.onNodeWithText("Page 3 of 3").assertIsDisplayed()

        assertEquals(emptyList(), pages)
    }

    @Test
    fun heldInitialPageIsKeptUntilTheTotalIsKnown() {
        total = 0
        setTable(initialPageIndex = 4)
        rule.onNodeWithText("Page 1 of 1").assertIsDisplayed()
        assertEquals(emptyList(), pages)

        total = 30
        rule.onNodeWithText("Page 3 of 3").assertIsDisplayed()

        assertEquals(listOf(2), pages)
    }

    @Test
    fun controlledIndexReportsPageAndPageSizeChanges() {
        index = 1
        setTable()

        rule.onNodeWithText("Forward").performClick()
        rule.onNodeWithText("Five").performClick()

        assertEquals(listOf(5), sizes)
        assertEquals(listOf(2, 2), pages)
    }

    @Test
    fun clampingStaysSilentWithoutTotalItems() {
        total = null
        items = List(30) { "Row $it" }
        setTable(initialPageIndex = 2)

        items = items.take(5)
        rule.onNodeWithText("Page 1 of 1").assertIsDisplayed()

        assertEquals(emptyList(), pages)
    }

    @Test
    fun loadingWithoutRowsReplacesNoResults() {
        items = emptyList()
        loading = true
        total = 0
        setTable()

        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()
        rule.onNodeWithText("No results.").assertDoesNotExist()

        loading = false
        rule.onNodeWithText("No results.").assertIsDisplayed()
        rule.onNodeWithContentDescription("Loading").assertDoesNotExist()
    }

    @Test
    fun loadingWithRowsKeepsThemButIgnoresThem() {
        loading = true
        setTable()

        rule.onNodeWithContentDescription("Loading").assertIsDisplayed()
        rule.onNodeWithText("Apple").assertIsDisplayed().performClick()
        val boxes = rule.onAllNodes(isToggleable())
        repeat(3) { boxes[it].assertIsNotEnabled() }

        assertEquals(emptyList(), clicked)
        rule.onNodeWithText("Forward").performClick()
        assertEquals(listOf(1), pages)
    }

    private var hidden by mutableStateOf(emptySet<String>())

    private fun setWeightedTable(modifier: Modifier) {
        val weightedColumns = listOf(
            DataTableColumn<String>(
                "name", "Name", 100.dp, sortable = true, comparator = naturalOrder(), cell = { Text(it) }
            ),
            DataTableColumn<String>(
                "id", "Id", 100.dp, weight = 1f,
                headerContent = { Box(Modifier.fillMaxWidth().height(8.dp).testTag("head")) },
                cell = { Box(Modifier.fillMaxWidth().testTag("cell $it")) { Text("id $it") } }
            )
        )
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Box(if (modifier == Modifier) Modifier.horizontalScroll(rememberScrollState()) else Modifier) {
                    DataTable(
                        items = items,
                        columns = weightedColumns,
                        rowKey = { it },
                        modifier = modifier,
                        enableSelection = true,
                        hiddenColumnIds = hidden,
                    )
                }
            }
        }
    }

    @Test
    fun weightedColumnFillsTheWidthInHeaderAndBody() {
        setWeightedTable(Modifier.width(300.dp))

        // 300 - 48 selection - 100 name = 152, less 8 + 8 cell padding and 24 at the end.
        val head = rule.onNodeWithTag("head", useUnmergedTree = true)
        val cell = rule.onNodeWithTag("cell Apple", useUnmergedTree = true)
        head.assertWidthIsEqualTo(112.dp).assertLeftPositionInRootIsEqualTo(156.dp)
        cell.assertWidthIsEqualTo(112.dp).assertLeftPositionInRootIsEqualTo(156.dp)
    }

    @Test
    fun unboundedWidthKeepsTheFixedWidths() {
        setWeightedTable(Modifier)

        rule.onNodeWithTag("cell Apple", useUnmergedTree = true).assertWidthIsEqualTo(60.dp)
    }

    @Test
    fun sortSurvivesHidingItsColumn() {
        setWeightedTable(Modifier.width(300.dp))
        rule.onNodeWithText("Name").performClick()

        hidden = setOf("name", "unknown")

        rule.onNodeWithText("Name").assertDoesNotExist()
        assertTrue(top("id Apple") < top("id Cherry"))
        hidden = setOf("name", "id")
        rule.onNodeWithText("0 of 2 row(s) selected.").assertIsDisplayed()
    }
}
