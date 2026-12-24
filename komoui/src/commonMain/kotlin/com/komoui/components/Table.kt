package com.komoui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import com.komoui.themes.radius
import com.komoui.themes.komoStrings
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.komoClickable
import kotlin.math.roundToInt

/**
 * Root Table primitive. Wraps content in a horizontally scrollable container with a rounded
 * border. Children are typically [TableHeader], [TableBody],
 * [TableFooter], and an optional [TableCaption] outside the scroll container.
 *
 * On mobile, the table is intentionally not shrunk to viewport — set explicit widths on cells
 * (typically via per-column [Dp] widths) and let users scroll horizontally.
 *
 * @param modifier The modifier to be applied to the outer container.
 * @param scrollState Horizontal scroll state shared by header and body.
 * @param content Table sections. Provide [TableHeader], [TableBody], and optionally [TableFooter].
 */
@Composable
fun Table(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(radius.md))
            .border(1.dp, styles.border, RoundedCornerShape(radius.md))
            .horizontalScroll(scrollState),
        content = content
    )
}

/**
 * Header section of a [Table]. Stack [TableRow]s vertically. Each header row renders a bottom
 * border to separate it from the body.
 */
@Composable
fun TableHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, content = content)
}

/**
 * Body section of a [Table]. Stack [TableRow]s vertically. The last row should pass
 * `showBottomBorder = false`.
 *
 * All rows are composed at once, not lazily, so page large data.
 */
@Composable
fun TableBody(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, content = content)
}

/**
 * Footer section of a [Table]. Renders a muted background and a top border, matching
 * `<TableFooter>`.
 */
@Composable
fun TableFooter(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    Column(
        modifier = modifier
            .background(styles.muted)
            .border(1.dp, styles.border, RoundedCornerShape(0.dp)),
        content = content
    )
}

/**
 * A single row in a [Table]. Children are laid out horizontally inside a [RowScope]. The row
 * draws a bottom border (toggleable via [showBottomBorder]) and a selected/hover background.
 *
 * @param modifier The modifier to be applied to the row. Pass [Modifier.width] to make a row
 *      span the same total width as its siblings under [Table]'s horizontal scroll.
 * @param onClick Optional click handler. When non-null, the row is clickable.
 * @param selected When true, the row paints a muted background to indicate selection.
 * @param showBottomBorder When false, the row omits its bottom border — pass false for the
 *      final body row.
 * @param content Cells of the row — typically [TableHead] or [TableCell].
 */
@Composable
fun TableRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    showBottomBorder: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val background = if (selected) styles.muted else styles.card
    val clickModifier = if (onClick != null) {
        Modifier.komoClickable(
            onClick = onClick,
            role = Role.Button,
            stateDescription = if (selected) MaterialTheme.komoStrings.selected else null,
        )
    } else Modifier
    Row(
        modifier = modifier
            .background(background)
            .then(clickModifier)
            .then(
                if (showBottomBorder) {
                    Modifier.bottomBorder(styles.border)
                } else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Header cell. 40.dp minimum height, 8.dp horizontal padding, medium-weight text in
 * [com.komoui.themes.KomoStyles.mutedForeground]. Wrap text in [Text] for the typical case.
 *
 * @param modifier The modifier to be applied to the cell. Pass [Modifier.width] to set the
 *      column's width — header and body cells should share the same width.
 * @param content Cell content, usually a [Text].
 */
@Composable
fun TableHead(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Body cell. 8.dp padding, [com.komoui.themes.KomoStyles.foreground] text color.
 *
 * @param modifier The modifier to be applied to the cell. Pass [Modifier.width] to set the
 *      column's width — header and body cells should share the same width.
 * @param content Cell content.
 */
@Composable
fun TableCell(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Caption rendered below a [Table] in muted small text. Place outside the [Table] container.
 *
 * @param text The caption text.
 * @param modifier The modifier to be applied to the caption.
 */
@Composable
fun TableCaption(text: String, modifier: Modifier = Modifier) {
    val styles = MaterialTheme.styles
    Text(
        text = text,
        color = styles.mutedForeground,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier.padding(top = 8.dp)
    )
}

/** Sort direction for a [DataTable] column. [NONE] means the column is unsorted. */
enum class SortDirection { NONE, ASC, DESC }

/**
 * Current sort state of a [DataTable].
 *
 * @param columnId The id of the column being sorted, or null when no column is sorted.
 * @param direction The active sort direction.
 */
data class SortState(
    val columnId: String? = null,
    val direction: SortDirection = SortDirection.NONE
)

/**
 * Column definition for [DataTable].
 *
 * @param id Stable identifier used as the sort key and visibility key.
 * @param header Header label text. Use [headerContent] for fully custom headers (the [header]
 *      string is still used as the accessible label and falls back to text when no custom
 *      content is provided).
 * @param width Width of the header and body cells in this column; the minimum width when [weight]
 *      is above 0.
 * @param sortable When true, clicking the header cycles NONE -> ASC -> DESC -> NONE. Requires
 *      [comparator], except
 *      when [DataTable] has a `totalItems`: the server sorts then.
 * @param comparator Comparator used when [sortable] is true. Not used with a `totalItems`.
 * @param headerContent Optional custom header cell content. When null the [header] string is
 *      rendered as a medium-weight muted label.
 * @param weight Share of the space left over when the columns are narrower than the table, relative
 *      to the other visible weighted columns. 0 (the default, also used for a negative value) keeps
 *      [width]. A table with a visible weighted column measures itself, so it cannot sit in a parent
 *      that uses `IntrinsicSize`.
 * @param cell Renders one cell for the given row item.
 */
data class DataTableColumn<T>(
    val id: String,
    val header: String,
    val width: Dp,
    val sortable: Boolean = false,
    val comparator: Comparator<T>? = null,
    val headerContent: (@Composable RowScope.() -> Unit)? = null,
    val weight: Float = 0f,
    val cell: @Composable RowScope.(T) -> Unit
)

/**
 * Scope receiver for the [DataTable] `pagination` slot. Exposes the current pagination
 * state and navigation actions so callers can render a custom pagination UI. Values always
 * reflect the latest [DataTable] parameters, including controlled ones.
 */
interface PaginationScope {
    /** Current page index (0-based). Always within `0 until pageCount`. */
    val page: Int

    /** Total number of pages. Always at least 1. */
    val pageCount: Int

    /** Rows per page currently in effect (at least 1). */
    val pageSize: Int

    /** Page sizes offered to the user. Empty when the caller did not supply any. */
    val pageSizeOptions: List<Int>

    /** True when [prev] will advance the page backward. */
    val canPrev: Boolean

    /** True when [next] will advance the page forward. */
    val canNext: Boolean

    /** Go to the previous page if [canPrev]. */
    fun prev()

    /** Go to the next page if [canNext]. */
    fun next()

    /** Jump to an absolute 0-based page index (coerced into range). */
    fun goTo(page: Int)

    /**
     * Change the rows per page (coerced to at least 1). The page index moves so the first row of
     * the current page stays visible. With a controlled page size and an uncontrolled page index,
     * it moves only once the caller applies the new size.
     */
    fun setPageSize(size: Int)
}

/**
 * Default pagination control rendered when no `pagination` slot is supplied: the numbered
 * [Pagination] on its own full-width row. The rows-per-page selector is rendered by [DataTable]
 * in the summary row above, so it stays available with a custom slot too.
 *
 * @param alignment Horizontal position of the pager. Centered by default; pass e.g.
 *      `pagination = { DefaultPagination(Alignment.End) }` to move it.
 */
@Composable
fun PaginationScope.DefaultPagination(alignment: Alignment.Horizontal = Alignment.CenterHorizontally) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Pagination(
            pageCount = pageCount,
            page = page + 1,
            onPageChange = { goTo(it - 1) }
        )
    }
}

/** "Rows per page" label plus a compact outline button that opens the size options. */
@Composable
private fun RowsPerPagePicker(pageSize: Int, options: List<Int>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = MaterialTheme.komoStrings.rowsPerPage,
            color = MaterialTheme.styles.mutedForeground,
            style = MaterialTheme.typography.bodySmall
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            trigger = {
                Button(
                    onClick = { expanded = true },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Sm
                ) {
                    Text(pageSize.toString())
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = KomoIcons.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        ) {
            options.forEach { size ->
                DropdownMenuItem(onClick = {
                    expanded = false
                    onSelect(size)
                }) {
                    Text(size.toString())
                }
            }
        }
    }
}

/** Number of pages for [itemCount] rows at [pageSize] rows per page. Always at least 1. */
internal fun dataTablePageCount(itemCount: Int, pageSize: Int): Int =
    if (itemCount <= 0) 1 else (itemCount - 1) / pageSize.coerceAtLeast(1) + 1

/** Coerces [pageIndex] into `0 until pageCount` (pageCount of 0 or less is treated as 1). */
internal fun clampPageIndex(pageIndex: Int, pageCount: Int): Int =
    pageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))

/** The page on screen for [pageIndex]: itself, or the nearest page that [itemCount] rows have. */
internal fun dataTableShownPage(pageIndex: Int, itemCount: Int, pageSize: Int): Int =
    clampPageIndex(pageIndex, dataTablePageCount(itemCount, pageSize))

/** True when there are rows enough for the page [pageIndex] to exist. */
internal fun pageReachable(pageIndex: Int, itemCount: Int, pageSize: Int): Boolean =
    itemCount > 0 && pageIndex < dataTablePageCount(itemCount, pageSize)

/**
 * The uncontrolled page index to keep now that there are [itemCount] rows. A page that was [reached]
 * and no longer exists becomes the last page, for good. One not reached yet, such as an initial page
 * while rows are loading, is held, and so is any page while there are no rows.
 */
internal fun pageIndexAfterRowsChange(pageIndex: Int, reached: Boolean, itemCount: Int, pageSize: Int): Int =
    if (reached && itemCount > 0) dataTableShownPage(pageIndex, itemCount, pageSize) else pageIndex

/** The rows shown on the 0-based [pageIndex]. [pageIndex] is expected to be already clamped. */
internal fun <T> dataTablePageItems(items: List<T>, pageIndex: Int, pageSize: Int): List<T> {
    // Long math: the offsets can pass Int.MAX_VALUE.
    val from = (pageIndex.toLong() * pageSize).coerceIn(0L, items.size.toLong())
    val to = (from + pageSize).coerceIn(from, items.size.toLong())
    // Copied, so a later change to [items] cannot break the view.
    return items.subList(from.toInt(), to.toInt()).toList()
}

/**
 * The rows to put on screen: the [pageIndex] slice of [rows]. With a [totalItems], [rows] already
 * are the current page, so only rows past [pageSize] are cut.
 */
internal fun <T> dataTableRowsOnScreen(rows: List<T>, totalItems: Int?, pageIndex: Int, pageSize: Int): List<T> =
    dataTablePageItems(rows, if (totalItems == null) pageIndex else 0, pageSize)

/**
 * The page index to show after the page size changes from [oldSize] to [newSize], so the first row
 * of the current page stays visible, clamped to the new page count for [itemCount] rows. With no rows
 * there is nothing to clamp to, so the position is kept for when they arrive.
 */
internal fun pageIndexAfterPageSizeChange(
    pageIndex: Int,
    oldSize: Int,
    newSize: Int,
    itemCount: Int
): Int {
    val size = newSize.coerceAtLeast(1)
    val moved = (pageIndex.toLong() * oldSize / size).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    return if (itemCount <= 0) moved else dataTableShownPage(moved, itemCount, size)
}

/**
 * [pageIndex], counted in pages of [indexSize] rows, as an index into pages of [pageSize] rows. An
 * unchanged size leaves it alone, so a requested size the caller does not apply never moves the page.
 * On a change, an index out of range for [itemCount] rows is converted from the page on screen; with
 * no rows on screen it is converted as it is.
 */
internal fun pageIndexAtPageSize(pageIndex: Int, indexSize: Int, pageSize: Int, itemCount: Int): Int =
    if (pageSize == indexSize) {
        pageIndex
    } else {
        val anchor = if (itemCount <= 0) pageIndex else dataTableShownPage(pageIndex, itemCount, indexSize)
        pageIndexAfterPageSizeChange(anchor, indexSize, pageSize, itemCount)
    }

/** [items] ordered by the [sort] column's comparator; unchanged when there is none or NONE. */
internal fun <T> sortedItems(
    items: List<T>,
    columns: List<DataTableColumn<T>>,
    sort: SortState
): List<T> {
    val cmp = columns.firstOrNull { it.id == sort.columnId }?.comparator
    return when {
        cmp == null || sort.direction == SortDirection.NONE -> items
        sort.direction == SortDirection.ASC -> items.sortedWith(cmp)
        else -> items.sortedWith(cmp.reversed())
    }
}

/**
 * The width of each of [columns] in a table [availableWidth] wide: its [DataTableColumn.width], plus a
 * share by [DataTableColumn.weight] of the space left after [selectionWidth] and all the widths. Space
 * is shared in whole pixels of [density], so the widths add up to the available width exactly.
 */
internal fun <T> dataTableColumnWidths(
    columns: List<DataTableColumn<T>>,
    selectionWidth: Dp,
    availableWidth: Dp,
    density: Float = 1f
): List<Dp> {
    fun px(width: Dp) = (width.value * density).roundToInt()
    val weights = columns.map { if (it.weight > 0f) it.weight else 0f }
    val totalWeight = weights.sum()
    val spare = if (totalWeight > 0f && availableWidth.value.isFinite()) {
        px(availableWidth) - px(selectionWidth) - columns.sumOf { px(it.width) }
    } else {
        0
    }
    if (spare <= 0) return columns.map { it.width }
    var weightSoFar = 0f
    var given = 0
    return columns.mapIndexed { index, col ->
        weightSoFar += weights[index]
        val upTo = (spare * (weightSoFar / totalWeight)).roundToInt()
        val share = upTo - given
        given = upTo
        if (share == 0) col.width else ((px(col.width) + share) / density).dp
    }
}

/**
 * A typed Data Table. Provides sorting, optional row
 * selection, and numbered pagination with an optional rows-per-page selector. State is owned by
 * the component unless a controlled value is passed; pass [onSortChange], [onSelectionChange],
 * [onPageIndexChange] and [onPageSizeChange] to observe.
 *
 * Declare per-column [DataTableColumn.width] in [Dp]; the row width is the sum of those plus the
 * optional selection column, and the table scrolls horizontally when that does not fit. Columns with a
 * [DataTableColumn.weight] also share any space left over.
 *
 * All rows of the current page are composed at once, not lazily, so page large data.
 *
 * Server mode: pass [totalItems] when a server sorts and pages. [items] is then the current page,
 * shown in the order given, and you load it again when the page, page size or sort changes:
 *
 * ```
 * data class UserPage(val users: List<User>, val total: Int)
 *
 * var page by remember { mutableStateOf(0) }
 * var sort by remember { mutableStateOf(SortState()) }
 * var result by remember { mutableStateOf(UserPage(emptyList(), total = 0)) }
 * var loading by remember { mutableStateOf(true) }
 * LaunchedEffect(page, sort) {
 *     loading = true
 *     result = api.users(page, size = 10, sort)
 *     loading = false
 * }
 * DataTable(
 *     items = result.users,
 *     columns = columns,
 *     rowKey = { it.id },
 *     pageIndex = page,
 *     onPageIndexChange = { page = it },
 *     sort = sort,
 *     onSortChange = { sort = it; page = 0 },
 *     totalItems = result.total,
 *     loading = loading,
 * )
 * ```
 *
 * When a [totalItems] above 0 does not reach the current page, for example after rows are deleted,
 * the last page is shown and reported once through [onPageIndexChange], so you can load it. Nothing
 * is reported while [totalItems] is 0.
 *
 * The header checkbox covers the current page: checked when all its rows are selected, a dash when
 * only some are. Clicking it selects the whole page, or clears it when all rows are selected.
 *
 * @param items Full unsorted, unpaginated data set. A new list instance is sorted again, so
 *      remember a list you derive, for example by filtering. With [totalItems], the rows of the
 *      current page only; rows past the page size are not shown.
 * @param columns Column definitions. Remember this list: a comparator built inline is a new one on
 *      each recomposition, so the rows are sorted again.
 * @param rowKey Stable key for an item. Used for selection identity.
 * @param modifier Modifier applied to the outer container.
 * @param enableSelection When true a leading checkbox column is auto-prepended.
 * @param selectionColumnWidth Width of the auto-injected selection column.
 * @param pageSize Controlled rows per page (coerced to at least 1). Pass non-null (with
 *      [onPageSizeChange]) to drive it externally, e.g. `pageSize = 5` for a fixed size.
 * @param initialPageSize Rows per page in uncontrolled mode.
 * @param onPageSizeChange Observer callback fired when the user picks a new page size. The page
 *      index is adjusted so the first row of the current page stays visible
 *      (`pageIndex * oldSize / newSize`), and [onPageIndexChange] fires if it changed. With a
 *      controlled [pageSize] and an uncontrolled [pageIndex], that adjustment waits until
 *      [pageSize] actually changes, with or without a pick, so an ignored request moves nothing.
 * @param pageSizeOptions Page sizes offered by the "Rows per page" selector in the summary row.
 *      Empty (the default) hides the selector.
 * @param pageIndex Controlled current page (0-based). Pass non-null (with [onPageIndexChange]) to
 *      drive it externally. Out-of-range values are displayed coerced into `0 until pageCount`;
 *      the coerced value is reported through [onPageIndexChange] only with [totalItems] (see server mode).
 * @param initialPageIndex Page shown initially in uncontrolled mode (0-based). While [items] has too
 *      few rows for it, the last available page is shown, and this one is held until enough rows
 *      arrive, unless the user navigates or the page size changes while rows are shown. Once a page
 *      has existed, shrinking [items] until it no longer does moves the table to the last page, where
 *      it stays when they grow again. An empty list moves nothing. With [totalItems], any total above
 *      0 that does not reach the page moves the table, whether or not the page has existed.
 * @param onPageIndexChange Observer callback fired when the user changes page, when a page size
 *      change moves it, or when [totalItems] no longer reaches it.
 * @param initialSort Initial sort state in uncontrolled mode.
 * @param sort Controlled sort state. Pass non-null (with [onSortChange]) to drive sorting externally.
 * @param selectedKeys Controlled selection as a set of [rowKey] values. Pass non-null (with
 *      [onSelectionChange]) to drive selection externally, e.g. to clear it programmatically.
 * @param onSortChange Observer callback fired when sort changes.
 * @param onSelectionChange Observer callback fired when selection changes. Emits the set of
 *      selected [rowKey] values, so selection survives item-instance refreshes and never
 *      contains duplicates for the same row.
 * @param onRowClick Optional row click handler.
 * @param caption Optional caption text rendered below the table.
 * The footer below the table is laid out as two rows: a summary row showing "N of M
 * row(s) selected." on the left (with [enableSelection]) and the rows-per-page selector on the
 * right (with [pageSizeOptions]), followed by the [pagination] slot. The summary row is omitted
 * when it would be empty.
 *
 * @param hiddenColumnIds Ids of the [columns] to leave out. Sorting, selection and paging are not
 *      affected, so a sort on a hidden column stays active. Unknown ids are ignored.
 * @param totalItems Row count across all pages, for server mode. Null (the default) means [items]
 *      is the full data set.
 * @param loading Shows that rows are being loaded: a spinner while there are none, else the rows
 *      stay, dimmed, with row clicks and checkboxes off. Sorting and pagination stay usable.
 * @param pagination Slot rendered as a full-width row below the summary line. Defaults to
 *      [DefaultPagination] (numbered pages, centered; see its `alignment`). The slot receives a
 *      [PaginationScope] exposing page state and navigation actions, so callers can fully
 *      replace the pagination UI (e.g. numbered pages, jump-to controls).
 */
@Composable
fun <T> DataTable(
    items: List<T>,
    columns: List<DataTableColumn<T>>,
    rowKey: (T) -> Any,
    modifier: Modifier = Modifier,
    enableSelection: Boolean = false,
    selectionColumnWidth: Dp = 48.dp,
    pageSize: Int? = null,
    initialPageSize: Int = 10,
    pageSizeOptions: List<Int> = emptyList(),
    pageIndex: Int? = null,
    initialPageIndex: Int = 0,
    initialSort: SortState = SortState(),
    sort: SortState? = null,
    selectedKeys: Set<Any>? = null,
    onSortChange: ((SortState) -> Unit)? = null,
    onSelectionChange: ((Set<Any>) -> Unit)? = null,
    onPageIndexChange: ((Int) -> Unit)? = null,
    onPageSizeChange: ((Int) -> Unit)? = null,
    onRowClick: ((T) -> Unit)? = null,
    caption: String? = null,
    hiddenColumnIds: Set<String> = emptySet(),
    totalItems: Int? = null,
    loading: Boolean = false,
    pagination: @Composable PaginationScope.() -> Unit = { DefaultPagination() }
) {
    val styles = MaterialTheme.styles

    // Controlled ([sort] non-null) or uncontrolled (seeded by [initialSort]) sort state.
    var internalSort by remember { mutableStateOf(initialSort) }
    val effectiveSort = sort ?: internalSort
    val updateSort: (SortState) -> Unit = { next ->
        if (sort == null) internalSort = next
        onSortChange?.invoke(next)
    }

    // Selection is stored by rowKey, not item instance, so it survives item refreshes and can
    // never hold two entries for the same row. Controlled via [selectedKeys], else internal.
    var internalSelection by remember { mutableStateOf<Set<Any>>(emptySet()) }
    val selectedKeySet = selectedKeys ?: internalSelection
    val updateSelection: (Set<Any>) -> Unit = { next ->
        if (selectedKeys == null) internalSelection = next
        onSelectionChange?.invoke(next)
    }

    // Not keyed on [columns], only on what orders the rows. A new list counts even when equal to the
    // old one; derivedStateOf sees in-place changes.
    val comparator = columns.firstOrNull { it.id == effectiveSort.columnId }?.comparator
    val serverMode = totalItems != null
    val sorted by remember(ByReference(items), comparator, effectiveSort.direction, serverMode) {
        // By reference: a replacement that is equal to the old item must still show.
        derivedStateOf(referentialEqualityPolicy()) {
            if (serverMode) items else sortedItems(items, columns, effectiveSort)
        }
    }
    // Rows across all pages. With [totalItems], an empty [items] during a load keeps the page.
    val rowCount = totalItems ?: sorted.size

    // Page size and index: controlled when non-null, else internal. The displayed index is always
    // coerced into range, so a stale or out-of-range value never shows an invalid page.
    var internalPageSize by remember { mutableStateOf(initialPageSize) }
    val effectivePageSize = (pageSize ?: internalPageSize).coerceAtLeast(1)
    var internalPageIndex by remember { mutableStateOf(initialPageIndex) }
    var pageReached by remember { mutableStateOf(false) } // the rows have been enough for it once
    // A controlled size can change at any time, or never after a pick, so an internal index follows
    // the size itself: derived here so this frame is already right, stored once composition applies.
    val indexFollowsSize = pageSize != null && pageIndex == null
    var indexPageSize by remember { mutableStateOf(effectivePageSize) } // internalPageIndex counts in it
    val resizedPageIndex = if (indexFollowsSize) {
        pageIndexAtPageSize(internalPageIndex, indexPageSize, effectivePageSize, rowCount)
    } else {
        internalPageIndex
    }
    val sizeMovedPage = resizedPageIndex != internalPageIndex
    val keptPageIndex = if (pageIndex == null) {
        // A server's total is final, so it moves even a page not reached yet.
        val reached = pageReached || serverMode
        pageIndexAfterRowsChange(resizedPageIndex, reached, rowCount, effectivePageSize)
    } else {
        resizedPageIndex
    }
    val keptPageReached = pageReached ||
            (pageIndex == null && pageReachable(keptPageIndex, rowCount, effectivePageSize))
    val storePageIndex = keptPageIndex != internalPageIndex
    val totalPages = dataTablePageCount(rowCount, effectivePageSize)
    val requestedPage = pageIndex ?: keptPageIndex
    val currentPage = dataTableShownPage(requestedPage, rowCount, effectivePageSize)
    // A server caller loads the page it asked for, so it must hear that another one is shown.
    val movedFrom = pageIndex ?: resizedPageIndex
    val serverMove = if (serverMode && rowCount > 0 && currentPage != movedFrom) {
        movedFrom to currentPage
    } else {
        null
    }
    var reportedMove by remember { mutableStateOf<Pair<Int, Int>?>(null) } // once, even if ignored
    SideEffect {
        indexPageSize = effectivePageSize
        pageReached = keptPageReached
        if (storePageIndex) internalPageIndex = keptPageIndex
        // A size change is reported; without a server, clamping to fewer rows is silent.
        if (serverMove != null) {
            if (serverMove != reportedMove) onPageIndexChange?.invoke(currentPage)
        } else if (sizeMovedPage) {
            onPageIndexChange?.invoke(resizedPageIndex)
        }
        reportedMove = serverMove
    }
    val updatePageIndex: (Int) -> Unit = { next ->
        val target = clampPageIndex(next, totalPages)
        // Navigating replaces a held out-of-range internal page, even with the page already shown.
        val held = if (pageIndex == null) internalPageIndex else currentPage
        if (target != held) {
            if (pageIndex == null) internalPageIndex = target
            onPageIndexChange?.invoke(target)
        }
    }
    val updatePageSize: (Int) -> Unit = { size ->
        val newSize = size.coerceAtLeast(1)
        if (newSize != effectivePageSize) {
            // From the requested page: the shown one is 0 while there are no rows.
            val newIndex = pageIndexAtPageSize(requestedPage, effectivePageSize, newSize, rowCount)
            if (pageSize == null) internalPageSize = newSize
            onPageSizeChange?.invoke(newSize)
            // When the index follows the size, the page moves only if the caller applies it (above).
            if (!indexFollowsSize) {
                if (pageIndex == null) {
                    internalPageIndex = newIndex
                    // Already counted in newSize, even if the caller takes control of the size now.
                    indexPageSize = newSize
                }
                // A controlled index moves relative to the page on screen, so its coerced value is
                // not reported. With no rows there is none, and the request is what moves.
                val held = if (pageIndex != null && rowCount > 0) currentPage else requestedPage
                if (newIndex != held) onPageIndexChange?.invoke(newIndex)
            }
        }
    }

    val pageItems = dataTableRowsOnScreen(sorted, totalItems, currentPage, effectivePageSize)
    val pageKeys = pageItems.map(rowKey).toSet()
    val pageSelection = pageSelectionState(pageKeys, selectedKeySet)

    // The row callbacks never change, so rows can skip; they read the latest values when called.
    val latestSelection by rememberUpdatedState(selectedKeySet)
    val latestUpdateSelection by rememberUpdatedState(updateSelection)
    val latestRowKey by rememberUpdatedState(rowKey)
    val latestOnRowClick by rememberUpdatedState(onRowClick)
    val selectRow: (T, Boolean) -> Unit = remember {
        { item, checked ->
            val itemKey = latestRowKey(item)
            val next = latestSelection.toMutableSet()
            if (checked) {
                next.add(itemKey)
            } else {
                next.remove(itemKey)
            }
            latestUpdateSelection(next)
        }
    }
    val clickRow: (T) -> Unit = remember { { item -> latestOnRowClick?.invoke(item) } }

    // Rebuilt every composition so it never exposes stale controlled values.
    val sizeOptions = pageSizeOptions // the object's own property would shadow the parameter
    val paginationScope = object : PaginationScope {
        override val page: Int = currentPage
        override val pageCount: Int = totalPages
        override val pageSize: Int = effectivePageSize
        override val pageSizeOptions: List<Int> = sizeOptions
        override val canPrev: Boolean get() = currentPage > 0
        override val canNext: Boolean get() = currentPage < totalPages - 1
        override fun prev() {
            if (canPrev) updatePageIndex(currentPage - 1)
        }
        override fun next() {
            if (canNext) updatePageIndex(currentPage + 1)
        }
        override fun goTo(page: Int) = updatePageIndex(page)
        override fun setPageSize(size: Int) = updatePageSize(size)
    }

    // The same instance until the columns or hidden ids change, so rows can skip.
    val visibleColumns by remember(ByReference(columns), hiddenColumnIds) {
        derivedStateOf(referentialEqualityPolicy()) {
            if (hiddenColumnIds.isEmpty()) columns else columns.filterNot { it.id in hiddenColumnIds }
        }
    }
    val selectionWidth = if (enableSelection) selectionColumnWidth else 0.dp
    val scrollState = rememberScrollState() // kept when the table starts or stops being measured

    // [widths] is null when no column is weighted: each cell takes its column's width.
    val table: @Composable (List<Dp>?, Dp, Modifier) -> Unit = { widths, totalWidth, tableModifier ->
        Table(modifier = tableModifier, scrollState = scrollState) {
            TableHeader {
                TableRow(modifier = Modifier.width(totalWidth)) {
                    if (enableSelection) {
                        TableHead(modifier = Modifier.width(selectionColumnWidth)) {
                            TriStateCheckbox(
                                state = pageSelection,
                                enabled = !loading,
                                onClick = {
                                    val next = selectedKeySet.toMutableSet()
                                    if (pageSelection == ToggleableState.On) {
                                        next.removeAll(pageKeys)
                                    } else {
                                        next.addAll(pageKeys)
                                    }
                                    updateSelection(next)
                                }
                            )
                        }
                    }
                    visibleColumns.forEachIndexed { index, col ->
                        val isLast = index == visibleColumns.lastIndex
                        key(col.id) {
                            TableHead(
                                modifier = Modifier
                                    .width(widths?.getOrNull(index) ?: col.width)
                                    .then(if (isLast) Modifier.padding(end = 24.dp) else Modifier)
                            ) {
                                SortableHeader(
                                    column = col,
                                    sort = effectiveSort,
                                    clickable = col.sortable && (col.comparator != null || serverMode),
                                    onClick = { updateSort(nextSort(effectiveSort, col.id)) }
                                )
                            }
                        }
                    }
                }
            }
            val loadingDescription = MaterialTheme.komoStrings.loading
            TableBody(
                modifier = if (loading) {
                    Modifier.semantics {
                        contentDescription = loadingDescription
                        liveRegion = LiveRegionMode.Polite
                    }
                } else Modifier
            ) {
                if (pageItems.isEmpty()) {
                    TableRow(
                        modifier = Modifier.width(totalWidth),
                        showBottomBorder = false
                    ) {
                        TableCell(modifier = Modifier.width(totalWidth)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (loading) {
                                    Spinner(size = 24.dp)
                                } else {
                                    Text(
                                        text = MaterialTheme.komoStrings.noResults,
                                        color = styles.mutedForeground,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    pageItems.forEachIndexed { index, item ->
                        val itemKey = rowKey(item)
                        key(itemKey) {
                            DataTableRow(
                                row = ByReference(item),
                                columns = visibleColumns,
                                widths = widths,
                                totalWidth = totalWidth,
                                enableSelection = enableSelection,
                                selectionColumnWidth = selectionColumnWidth,
                                selected = itemKey in selectedKeySet,
                                showBottomBorder = index != pageItems.lastIndex,
                                onClick = if (onRowClick != null && !loading) clickRow else null,
                                loading = loading,
                                onSelectedChange = selectRow
                            )
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (visibleColumns.none { it.weight > 0f }) {
            val totalWidth = visibleColumns.fold(0.dp) { acc, c -> acc + c.width } + selectionWidth
            table(null, totalWidth, Modifier)
        } else {
            BoxWithConstraints {
                val density = LocalDensity.current.density
                val availableWidth = maxWidth
                val measured by remember(ByReference(visibleColumns), selectionWidth, availableWidth, density) {
                    derivedStateOf {
                        dataTableColumnWidths(visibleColumns, selectionWidth, availableWidth, density)
                    }
                }
                // Keeps the old list while the widths are equal, so rows skip when only the window resizes.
                val widths = remember(measured) { measured }
                // Added up in pixels, as the cells are laid out.
                val totalPx = widths.sumOf { (it.value * density).roundToInt() } +
                        (selectionWidth.value * density).roundToInt()
                val totalWidth = (totalPx / density).dp
                // Table's own horizontal scroll cannot be measured unbounded, so give it its width then.
                val tableModifier = if (constraints.hasBoundedWidth) Modifier else Modifier.width(totalWidth)
                table(widths, totalWidth, tableModifier)
            }
        }

        if (caption != null) {
            TableCaption(text = caption)
        }

        if (enableSelection || pageSizeOptions.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (enableSelection) {
                    Text(
                        text = MaterialTheme.komoStrings.rowsSelected(selectedKeySet.size, rowCount),
                        color = styles.mutedForeground,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (pageSizeOptions.isNotEmpty()) {
                    RowsPerPagePicker(effectivePageSize, pageSizeOptions, updatePageSize)
                }
            }
        }
        with(paginationScope) { pagination() }
    }
}

/** Compares [value] by reference, so a new instance counts as a change even when it is equal. */
@Immutable
private class ByReference<T>(val value: T) {
    override fun equals(other: Any?): Boolean = other is ByReference<*> && other.value === value
    override fun hashCode(): Int = value.hashCode()
}

/** One body row of [DataTable], a composable of its own so an unchanged row is skipped. */
@Composable
private fun <T> DataTableRow(
    row: ByReference<T>,
    columns: List<DataTableColumn<T>>,
    widths: List<Dp>?,
    totalWidth: Dp,
    enableSelection: Boolean,
    selectionColumnWidth: Dp,
    selected: Boolean,
    showBottomBorder: Boolean,
    onClick: ((T) -> Unit)?,
    loading: Boolean,
    onSelectedChange: (T, Boolean) -> Unit
) {
    TableRow(
        modifier = Modifier.width(totalWidth).alpha(if (loading) 0.5f else 1f),
        onClick = onClick?.let { { it(row.value) } },
        selected = selected,
        showBottomBorder = showBottomBorder
    ) {
        if (enableSelection) {
            TableCell(modifier = Modifier.width(selectionColumnWidth)) {
                Checkbox(
                    checked = selected,
                    enabled = !loading,
                    onCheckedChange = { checked -> onSelectedChange(row.value, checked) }
                )
            }
        }
        columns.forEachIndexed { index, col ->
            val isLast = index == columns.lastIndex
            key(col.id) { // cell state stays with its column when another is hidden
                TableCell(
                    modifier = Modifier
                        .width(widths?.getOrNull(index) ?: col.width)
                        .then(if (isLast) Modifier.padding(end = 24.dp) else Modifier)
                ) {
                    col.cell(this, row.value)
                }
            }
        }
    }
}

@Composable
private fun SortableHeader(
    column: DataTableColumn<*>,
    sort: SortState,
    clickable: Boolean,
    onClick: () -> Unit
) {
    val styles = MaterialTheme.styles
    val strings = MaterialTheme.komoStrings
    val isActive = sort.columnId == column.id && sort.direction != SortDirection.NONE
    val rowModifier = if (clickable) {
        Modifier.komoClickable(
            onClick = onClick,
            role = Role.Button,
            stateDescription = when {
                !isActive -> strings.notSorted
                sort.direction == SortDirection.ASC -> strings.sortedAscending
                sort.direction == SortDirection.DESC -> strings.sortedDescending
                else -> strings.notSorted
            },
        )
    } else Modifier

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val custom = column.headerContent
        if (custom != null) {
            custom()
        } else {
            Text(
                text = column.header,
                color = styles.mutedForeground,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
            )
        }
        if (clickable) {
            val icon = when {
                !isActive -> KomoIcons.UnfoldMore
                sort.direction == SortDirection.ASC -> KomoIcons.ArrowUpward
                else -> KomoIcons.ArrowDownward
            }
            Icon(
                imageVector = icon,
                contentDescription = strings.sortBy(column.header),
                tint = styles.mutedForeground,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/** State of the header checkbox for a page with [pageKeys]. */
internal fun pageSelectionState(pageKeys: Set<Any>, selected: Set<Any>): ToggleableState = when {
    pageKeys.none { it in selected } -> ToggleableState.Off
    selected.containsAll(pageKeys) -> ToggleableState.On
    else -> ToggleableState.Indeterminate
}

internal fun nextSort(current: SortState, columnId: String): SortState {
    return if (current.columnId != columnId) {
        SortState(columnId, SortDirection.ASC)
    } else when (current.direction) {
        SortDirection.NONE -> SortState(columnId, SortDirection.ASC)
        SortDirection.ASC -> SortState(columnId, SortDirection.DESC)
        SortDirection.DESC -> SortState(null, SortDirection.NONE)
    }
}

private fun Modifier.bottomBorder(color: Color): Modifier = this.drawBehind {
    val strokeWidth = 1.dp.toPx()
    val y = size.height - strokeWidth / 2f
    drawLine(
        color = color,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = strokeWidth
    )
}
