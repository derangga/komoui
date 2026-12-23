package com.komoui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoStrings

/**
 * A [Select] that picks any number of options. The list stays open after each pick, and the field
 * shows the selected labels on one line, in the order of [options].
 *
 * Set [searchable] for the multiple-choice version of [ComboBox].
 *
 * @param T The type of items in the options list.
 * @param options The list of options to display.
 * @param selectedOptions The selected options.
 * @param onSelectionChange Called with the new selection when an option is picked or cleared.
 * @param label A function that converts an option of type [T] to a display string.
 * @param modifier The modifier to be applied to the select container.
 * @param enabled Whether the select is interactive.
 * @param searchable Shows a search field above the options.
 * @param placeholder The text to display when nothing is selected.
 * @param optionEnabled Whether an option can be picked. Disabled options are dimmed and skipped by the arrow keys.
 * @param optionGroup The heading an option is listed under, or null for none. Options without a group come first.
 */
@Composable
fun <T> MultiSelect(
    options: List<T>,
    selectedOptions: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    searchable: Boolean = false,
    placeholder: String = MaterialTheme.komoStrings.selectPlaceholder,
    isError: Boolean = false,
    supportingText: String? = null,
    colors: FieldColors = KomoFieldDefaults.colors(),
    optionEnabled: (T) -> Boolean = { true },
    optionGroup: (T) -> String? = { null }
) {
    val selectedLabels = options.filter { it in selectedOptions }.map(label)
    val search: (List<T>, String) -> List<T> = { all, query -> filterOptions(all, query, label) }

    SelectField(
        options = options,
        displayText = if (selectedLabels.isEmpty()) null else selectedLabels.joinToString(),
        isSelected = { it in selectedOptions },
        onPick = { onSelectionChange(if (it in selectedOptions) selectedOptions - it else selectedOptions + it) },
        label = label,
        modifier = modifier,
        enabled = enabled,
        placeholder = placeholder,
        isError = isError,
        supportingText = supportingText,
        colors = colors,
        optionEnabled = optionEnabled,
        optionGroup = optionGroup,
        filter = if (searchable) search else null,
        multiple = true,
    )
}
