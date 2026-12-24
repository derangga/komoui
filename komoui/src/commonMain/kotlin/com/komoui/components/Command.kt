package com.komoui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoStrings

/**
 * One action of a [Command] list or a [CommandDialog].
 *
 * @param label The text of the row, which the search matches.
 * @param onSelect Callback invoked when the action is picked.
 * @param icon A decorative icon at the start of the row.
 * @param shortcut Text shown at the end of the row, such as "⌘S". It does not register a key binding.
 * @param group The heading the action is listed under, or null for none. Actions without a group come first.
 * @param keywords Extra words the search matches, which are not shown.
 * @param enabled Whether the action can be picked. Disabled actions are dimmed and skipped by the arrow keys.
 */
data class CommandItem(
    val label: String,
    val onSelect: () -> Unit,
    val icon: ImageVector? = null,
    val shortcut: String? = null,
    val group: String? = null,
    val keywords: List<String> = emptyList(),
    val enabled: Boolean = true,
)

/**
 * A searchable list of actions, after shadcn/ui's Command.
 *
 * The search matches labels and keywords. While the search field has focus, the up and down arrows
 * move the highlight and Enter runs the highlighted action. It does not take focus by itself.
 * Use [CommandDialog] to show it over the page.
 *
 * @param items The actions to list.
 * @param modifier The modifier to be applied to the panel.
 * @param placeholder The placeholder of the search field.
 * @param maxHeight The maximum height of the list, below the search field.
 */
@Composable
fun Command(
    items: List<CommandItem>,
    modifier: Modifier = Modifier,
    placeholder: String = MaterialTheme.komoStrings.commandPlaceholder,
    maxHeight: Dp = 300.dp,
) {
    CommandList(items, modifier, placeholder, maxHeight, autoFocus = false, onPick = { it.onSelect() })
}

@Composable
internal fun CommandList(
    items: List<CommandItem>,
    modifier: Modifier,
    placeholder: String,
    maxHeight: Dp,
    autoFocus: Boolean,
    onPick: (CommandItem) -> Unit,
) {
    CompositionLocalProvider(LocalFieldState provides null) {
        OptionList(
            options = items,
            label = { it.label },
            isSelected = { false },
            onPick = onPick,
            optionEnabled = { it.enabled },
            optionGroup = { it.group },
            modifier = modifier.fillMaxWidth().optionPanel(),
            filter = ::filterCommandItems,
            maxHeight = maxHeight,
            autoFocus = autoFocus,
            searchPlaceholder = placeholder,
            optionIcon = { it.icon },
            optionShortcut = { it.shortcut },
        )
    }
}

/** Items whose label or any keyword contains [query] (case-insensitive); a blank query keeps every item. */
internal fun filterCommandItems(items: List<CommandItem>, query: String): List<CommandItem> =
    if (query.isBlank()) {
        items
    } else {
        items.filter { item ->
            item.label.contains(query, ignoreCase = true) ||
                item.keywords.any { it.contains(query, ignoreCase = true) }
        }
    }
