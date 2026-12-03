package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.komoClickable

/**
 * An entry in a [Command] list.
 *
 * @param label The text shown for the item, and matched against the search query.
 * @param onSelect Invoked when the item is tapped. Not invoked when [enabled] is `false`.
 * @param icon Optional leading icon.
 * @param shortcut Optional trailing text, such as a key combination.
 * @param keywords Extra terms the search query can match besides [label].
 * @param enabled When `false` the item is muted and does not respond to taps.
 */
data class CommandItem(
    val label: String,
    val onSelect: () -> Unit,
    val icon: ImageVector? = null,
    val shortcut: String? = null,
    val keywords: List<String> = emptyList(),
    val enabled: Boolean = true,
)

/**
 * A titled group of [CommandItem]s.
 *
 * @param heading Muted heading shown above the items. No heading row is shown when `null`.
 * @param items The items in the group.
 */
data class CommandGroup(
    val heading: String?,
    val items: List<CommandItem>,
)

/**
 * A searchable command palette for KomoUI: a search field on top, then grouped items.
 * Typing filters items case-insensitively by label and keywords, groups with no match are hidden
 * and [emptyText] is shown when nothing matches. Place it in a [Dialog] (see [CommandDialog])
 * for the usual palette look.
 *
 * @param groups The groups to display.
 * @param modifier The modifier to be applied to the command container.
 * @param placeholder Placeholder of the search field.
 * @param emptyText Text shown when no item matches the query.
 * @param maxHeight The maximum height of the list. Defaults to 300.dp.
 * @param autoFocus Focus the search field (opening the keyboard) when first shown.
 */
@Composable
fun Command(
    groups: List<CommandGroup>,
    modifier: Modifier = Modifier,
    placeholder: String = MaterialTheme.komoStrings.searchPlaceholder,
    emptyText: String = MaterialTheme.komoStrings.noResultsFound,
    maxHeight: Dp = 300.dp,
    autoFocus: Boolean = false,
) = CommandContent(groups, modifier, placeholder, emptyText, maxHeight, autoFocus, framed = true)

/** Shared body of [Command]; [framed] adds the popover background, border and padding. */
@Composable
private fun CommandContent(
    groups: List<CommandGroup>,
    modifier: Modifier,
    placeholder: String,
    emptyText: String,
    maxHeight: Dp,
    autoFocus: Boolean,
    framed: Boolean,
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    var query by remember { mutableStateOf("") }
    val visibleGroups = remember(groups, query) { filterCommandGroups(groups, query) }
    val focusRequester = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (framed) {
                    Modifier
                        .clip(RoundedCornerShape(radius.lg))
                        .background(styles.popover)
                        .border(1.dp, styles.border, RoundedCornerShape(radius.lg))
                        .padding(8.dp)
                } else Modifier
            )
    ) {
        Input(
            value = query,
            onValueChange = { query = it },
            variant = InputVariant.Underlined,
            placeholder = placeholder,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "search") },
            singleLine = true,
            focusRequester = focusRequester,
        )

        if (visibleGroups.isEmpty()) {
            Text(
                text = emptyText,
                color = styles.mutedForeground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = maxHeight)) {
                visibleGroups.forEachIndexed { index, group ->
                    if (index > 0) {
                        item { Separator(modifier = Modifier.padding(vertical = 4.dp)) }
                    }
                    group.heading?.let { heading ->
                        item {
                            Text(
                                text = heading,
                                color = styles.mutedForeground,
                                style = MaterialTheme.komoTypography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                    items(group.items) { CommandItemRow(it) }
                }
            }
        }
    }
}

/**
 * A [Command] shown inside a modal [Dialog], with the search field focused on open.
 *
 * @param open Whether the dialog is visible.
 * @param onDismissRequest Invoked when the dialog should close.
 * @param groups The groups to display.
 * @param modifier The modifier to be applied to the dialog's content area.
 * @param placeholder Placeholder of the search field.
 * @param emptyText Text shown when no item matches the query.
 * @param maxHeight The maximum height of the list. Defaults to 300.dp.
 * @param dismissOnSelect When `true`, selecting an item calls its `onSelect` then [onDismissRequest].
 */
@Composable
fun CommandDialog(
    open: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<CommandGroup>,
    modifier: Modifier = Modifier,
    placeholder: String = MaterialTheme.komoStrings.searchPlaceholder,
    emptyText: String = MaterialTheme.komoStrings.noResultsFound,
    maxHeight: Dp = 300.dp,
    dismissOnSelect: Boolean = true,
) {
    val shown = if (dismissOnSelect) {
        remember(groups, onDismissRequest) {
            groups.map { group ->
                group.copy(items = group.items.map { item ->
                    item.copy(onSelect = { item.onSelect(); onDismissRequest() })
                })
            }
        }
    } else groups
    Dialog(open = open, onDismissRequest = onDismissRequest, modifier = modifier, body = {
        CommandContent(shown, Modifier, placeholder, emptyText, maxHeight, autoFocus = true, framed = false)
    })
}

@Composable
private fun CommandItemRow(item: CommandItem) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (isPressed && item.enabled) styles.accent else Color.Transparent,
        animationSpec = tween(100), label = "commandItemBackground"
    )
    val contentColor = if (item.enabled) styles.popoverForeground else styles.mutedForeground

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius.sm))
            .background(background)
            .komoClickable(
                onClick = item.onSelect,
                enabled = item.enabled,
                role = Role.Button,
                shape = RoundedCornerShape(radius.sm),
                interactionSource = interactionSource,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item.icon?.let {
            Icon(it, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
        }
        Text(
            text = item.label,
            color = contentColor,
            style = MaterialTheme.komoTypography.body,
            modifier = Modifier.weight(1f)
        )
        item.shortcut?.let {
            Text(text = it, color = styles.mutedForeground, style = MaterialTheme.komoTypography.label)
        }
    }
}

/**
 * Items of [groups] whose label or keywords match [query] (case-insensitive, all when blank).
 * Groups left without items are dropped.
 */
internal fun filterCommandGroups(groups: List<CommandGroup>, query: String): List<CommandGroup> =
    groups.mapNotNull { group ->
        val items = group.items.filter { item ->
            matchesQuery(item.label, query) || item.keywords.any { matchesQuery(it, query) }
        }
        if (items.isEmpty()) null else group.copy(items = items)
    }
