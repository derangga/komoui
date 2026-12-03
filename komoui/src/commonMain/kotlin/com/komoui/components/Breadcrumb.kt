package com.komoui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.komoClickable

/**
 * One entry of a [Breadcrumb] trail.
 *
 * @param label Text shown for the entry.
 * @param onClick Called when the entry is tapped. When null the entry is plain text, not a link.
 * Ignored for the last entry, which is always the current page.
 */
data class BreadcrumbItem(val label: String, val onClick: (() -> Unit)? = null)

/** One slot of a collapsed breadcrumb: an item of the list, or an ellipsis standing in for hidden items. */
internal sealed interface BreadcrumbSlot {
    /** The item at [index] of the list. */
    data class Item(val index: Int) : BreadcrumbSlot

    /** An ellipsis replacing the items at the [hidden] indices. */
    data class Ellipsis(val hidden: IntRange) : BreadcrumbSlot
}

/**
 * Computes the slots of a breadcrumb of [count] items shown in at most [maxVisible] slots
 * (the ellipsis counts as one slot).
 *
 * Keeps the first item and the last `maxVisible - 2` items and replaces the middle with one
 * ellipsis. A [maxVisible] below 3 is treated as 3, so the first and last items are always shown.
 * Nothing is collapsed when [count] fits.
 */
internal fun breadcrumbSlots(count: Int, maxVisible: Int): List<BreadcrumbSlot> {
    val max = maxVisible.coerceAtLeast(3)
    if (count <= max) return List(count.coerceAtLeast(0)) { BreadcrumbSlot.Item(it) }
    val tail = max - 2
    val hidden = 1 until (count - tail)
    return buildList {
        add(BreadcrumbSlot.Item(0))
        add(BreadcrumbSlot.Ellipsis(hidden))
        for (i in (count - tail) until count) add(BreadcrumbSlot.Item(i))
    }
}

/**
 * A navigation trail showing where the user is in a hierarchy.
 *
 * Links are muted and turn to the foreground color on press or hover. The last item is the
 * current page: foreground color, not clickable, and announced to screen readers through
 * `stateDescription = "Current page"` (Compose has no `aria-current`). Long trails wrap onto
 * further lines.
 *
 * When [items] has more than [maxVisibleItems] entries, the first item and the trailing items
 * stay visible and an ellipsis replaces the middle. Tapping the ellipsis opens a menu of the
 * hidden items.
 *
 * @param items The trail, root first. The last item is the current page.
 * @param modifier Modifier applied to the trail.
 * @param maxVisibleItems Most slots to show before collapsing, counting the ellipsis as one.
 * Values below 3 behave as 3. Defaults to [Int.MAX_VALUE], which never collapses.
 * @param separator Content drawn between items, muted by default. Defaults to a chevron.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Breadcrumb(
    items: List<BreadcrumbItem>,
    modifier: Modifier = Modifier,
    maxVisibleItems: Int = Int.MAX_VALUE,
    separator: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
) {
    val styles = MaterialTheme.styles
    val slots = remember(items.size, maxVisibleItems) { breadcrumbSlots(items.size, maxVisibleItems) }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        // The ellipsis slot is 48dp tall for touch; center the text slots against it.
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        slots.forEachIndexed { slotIndex, slot ->
            // The separator trails its slot so a wrapped line never starts with one.
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (slot) {
                    is BreadcrumbSlot.Item ->
                        if (slot.index == items.lastIndex) BreadcrumbPageItem(items[slot.index])
                        else BreadcrumbLink(items[slot.index])
                    is BreadcrumbSlot.Ellipsis ->
                        BreadcrumbEllipsis(slot.hidden.map { items[it] })
                }
                if (slotIndex != slots.lastIndex) {
                    CompositionLocalProvider(LocalContentColor provides styles.mutedForeground) {
                        Box(Modifier.clearAndSetSemantics { }) { separator() }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreadcrumbLink(item: BreadcrumbItem) {
    val styles = MaterialTheme.styles
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val active = pressed || hovered
    Text(
        text = item.label,
        color = if (active) styles.foreground else styles.mutedForeground,
        style = MaterialTheme.komoTypography.body,
        modifier = if (item.onClick != null) {
            Modifier.komoClickable(
                onClick = item.onClick,
                role = Role.Button,
                interactionSource = interactionSource
            )
        } else Modifier
    )
}

@Composable
private fun BreadcrumbPageItem(item: BreadcrumbItem) {
    val currentPage = MaterialTheme.komoStrings.currentPage
    Text(
        text = item.label,
        color = MaterialTheme.styles.foreground,
        style = MaterialTheme.komoTypography.body,
        modifier = Modifier.semantics { stateDescription = currentPage }
    )
}

@Composable
private fun BreadcrumbEllipsis(hidden: List<BreadcrumbItem>) {
    var expanded by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        trigger = {
            Icon(
                imageVector = Icons.Default.MoreHoriz,
                contentDescription = MaterialTheme.komoStrings.more,
                tint = MaterialTheme.styles.mutedForeground,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .komoClickable(onClick = { expanded = true }, role = Role.Button)
                    .padding(horizontal = 2.dp)
                    .size(20.dp)
            )
        }
    ) {
        hidden.forEach { item ->
            DropdownMenuItem(
                onClick = {
                    expanded = false
                    item.onClick?.invoke()
                },
                enabled = item.onClick != null
            ) { Text(item.label) }
        }
    }
}
