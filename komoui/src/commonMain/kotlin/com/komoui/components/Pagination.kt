package com.komoui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoStrings
import com.komoui.themes.styles

/** One slot of the pagination control: a page number or a gap. */
internal sealed interface PaginationItem {
    /** A page button for the 1-based page [number]. */
    data class Page(val number: Int) : PaginationItem

    /** A gap of two or more hidden pages. */
    data object Ellipsis : PaginationItem
}

/**
 * Computes the slots of a pagination control (MUI/shadcn algorithm).
 *
 * Always shows [boundaryCount] pages at each end and [siblingCount] pages on each side of [page].
 * A gap of exactly one page shows that page instead of an ellipsis, so the item count stays
 * constant while paging once [pageCount] is large enough.
 *
 * [page] is coerced into `1..pageCount`; a [pageCount] of 0 or less yields an empty list.
 * shortcut: [boundaryCount] is clamped to at least 1, 0 boundary pages is not supported.
 */
internal fun paginationItems(
    page: Int,
    pageCount: Int,
    siblingCount: Int,
    boundaryCount: Int
): List<PaginationItem> {
    if (pageCount <= 0) return emptyList()
    val current = page.coerceIn(1, pageCount)
    val sibling = siblingCount.coerceAtLeast(0)
    val boundary = boundaryCount.coerceAtLeast(1)

    val startPages = 1..minOf(boundary, pageCount)
    val endPages = maxOf(pageCount - boundary + 1, boundary + 1)..pageCount

    val siblingsStart = maxOf(minOf(current - sibling, pageCount - boundary - sibling * 2 - 1), boundary + 2)
    val siblingsEnd = minOf(
        maxOf(current + sibling, boundary + sibling * 2 + 2),
        if (endPages.isEmpty()) pageCount - 1 else endPages.first - 2
    )

    return buildList {
        startPages.forEach { add(PaginationItem.Page(it)) }
        when {
            siblingsStart > boundary + 2 -> add(PaginationItem.Ellipsis)
            boundary + 1 < pageCount - boundary -> add(PaginationItem.Page(boundary + 1))
        }
        for (n in siblingsStart..siblingsEnd) add(PaginationItem.Page(n))
        when {
            siblingsEnd < pageCount - boundary - 1 -> add(PaginationItem.Ellipsis)
            pageCount - boundary > boundary -> add(PaginationItem.Page(pageCount - boundary))
        }
        endPages.forEach { add(PaginationItem.Page(it)) }
    }
}

/**
 * Page navigation: previous/next buttons, page numbers and ellipsis gaps.
 *
 * Pages are 1-based. Works controlled (pass [page] and update it in [onPageChange]) or
 * uncontrolled (seeded by [initialPage]). Out-of-range values are coerced into `1..pageCount`;
 * a [pageCount] of 0 or less renders nothing.
 *
 * @param pageCount Total number of pages.
 * @param modifier Modifier applied to the row.
 * @param page Controlled current page. Pass non-null (with [onPageChange]) to drive it externally.
 * @param initialPage The page shown initially in uncontrolled mode.
 * @param onPageChange Called with the new page when the user picks one.
 * @param enabled When false, all buttons are disabled.
 * @param siblingCount Pages shown on each side of the current page.
 * @param boundaryCount Pages always shown at the start and end (at least 1).
 */
@Composable
fun Pagination(
    pageCount: Int,
    modifier: Modifier = Modifier,
    page: Int? = null,
    initialPage: Int = 1,
    onPageChange: ((Int) -> Unit)? = null,
    enabled: Boolean = true,
    siblingCount: Int = 1,
    boundaryCount: Int = 1
) {
    if (pageCount <= 0) return
    val styles = MaterialTheme.styles
    val strings = MaterialTheme.komoStrings
    // Controlled ([page] non-null) or uncontrolled (seeded by [initialPage]) current page.
    var internalPage by remember(initialPage) { mutableStateOf(initialPage) }
    val current = (page ?: internalPage).coerceIn(1, pageCount)
    val setPage: (Int) -> Unit = { next ->
        // Tapping the current page is a no-op, so onPageChange never fires with an unchanged page.
        if (next != current) {
            if (page == null) internalPage = next
            onPageChange?.invoke(next)
        }
    }
    val items = remember(current, pageCount, siblingCount, boundaryCount) {
        paginationItems(current, pageCount, siblingCount, boundaryCount)
    }

    // Default 48.dp touch targets would make a 9-slot row wider than a phone; 36.dp matches the visual size.
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 36.dp) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { setPage(current - 1) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
                enabled = enabled && current > 1
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = strings.previous
                )
            }
            items.forEach { item ->
                when (item) {
                    is PaginationItem.Page -> {
                        val isCurrent = item.number == current
                        Button(
                            onClick = { setPage(item.number) },
                            modifier = if (isCurrent) {
                                Modifier.semantics {
                                    selected = true
                                    stateDescription = strings.pageIndicator(item.number, pageCount)
                                }
                            } else Modifier,
                            variant = if (isCurrent) ButtonVariant.Outline else ButtonVariant.Ghost,
                            size = ButtonSize.Icon,
                            enabled = enabled
                        ) {
                            Text(item.number.toString())
                        }
                    }
                    PaginationItem.Ellipsis -> Box(
                        modifier = Modifier.size(36.dp).clearAndSetSemantics { },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("…", color = styles.mutedForeground)
                    }
                }
            }
            Button(
                onClick = { setPage(current + 1) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
                enabled = enabled && current < pageCount
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = strings.next
                )
            }
        }
    }
}
