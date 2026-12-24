package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.komoStrings
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.animatedBorder
import com.komoui.utils.collectIsFocusVisible
import com.komoui.utils.komoClickable

/**
 * A Jetpack Compose Combobox component for KomoUI's Dropdown Menu.
 * Provides a searchable dropdown list for selecting an option, appearing as a popover.
 *
 * This is a convenience overload for [List] of [String] options. To search on a server, use the
 * generic overload with `label = { it }`.
 *
 * @param options The list of string options to display in the combobox.
 * @param selectedOption The currently selected option. Null if no option is selected.
 * @param onOptionSelected Callback invoked when an option is selected. Provides the selected string.
 * @param modifier The modifier to be applied to the combobox container.
 * @param enabled Controls the enabled state of the combobox. When `false`, this combobox will not
 *      be interactable and will appear visually muted.
 * @param placeholder The placeholder text to display when no option is selected.
 * @param dropdownMaxHeight The maximum height of the dropdown list. Defaults to 200.dp.
 * @param optionEnabled Whether an option can be picked. Disabled options are dimmed and skipped by the arrow keys.
 * @param optionGroup The heading an option is listed under, or null for none. Options without a group come first.
 */
@Composable
fun ComboBox(
    options: List<String>,
    selectedOption: String?,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = MaterialTheme.komoStrings.selectPlaceholder,
    isError: Boolean = false,
    supportingText: String? = null,
    colors: FieldColors = KomoFieldDefaults.colors(),
    dropdownMaxHeight: Dp = 200.dp,
    optionEnabled: (String) -> Boolean = { true },
    optionGroup: (String) -> String? = { null }
) {
    ComboBox(
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = onOptionSelected,
        label = { it },
        modifier = modifier,
        enabled = enabled,
        placeholder = placeholder,
        isError = isError,
        supportingText = supportingText,
        colors = colors,
        dropdownMaxHeight = dropdownMaxHeight,
        optionEnabled = optionEnabled,
        optionGroup = optionGroup,
    )
}

/**
 * A Jetpack Compose Combobox component for KomoUI's Dropdown Menu.
 * Provides a searchable dropdown list for selecting an option, appearing as a popover.
 *
 * This generic overload allows selecting from a list of any type [T]. The search filters [options]
 * by [label], unless [onQueryChange] is set and the search happens elsewhere, such as on a server.
 *
 * Debouncing is the caller's job:
 * ```
 * var query by remember { mutableStateOf("") }
 * var users by remember { mutableStateOf(emptyList<User>()) }
 * var loading by remember { mutableStateOf(false) }
 * LaunchedEffect(query) {
 *     loading = true
 *     delay(300) // A newer query cancels this block before the request is sent.
 *     users = searchUsers(query)
 *     loading = false
 * }
 * ComboBox(
 *     options = users,
 *     selectedOption = selected,
 *     onOptionSelected = { selected = it },
 *     label = { it.name },
 *     onQueryChange = { query = it },
 *     loading = loading,
 * )
 * ```
 *
 * @param T The type of items in the options list.
 * @param options The list of options to display in the combobox.
 * @param selectedOption The currently selected option. Null if no option is selected. It does not
 *      have to be in [options].
 * @param onOptionSelected Callback invoked when an option is selected. Provides the selected item.
 * @param label A function that converts an option of type [T] to a display string.
 * @param modifier The modifier to be applied to the combobox container.
 * @param enabled Controls the enabled state of the combobox. When `false`, this combobox will not
 *      be interactable and will appear visually muted.
 * @param placeholder The placeholder text to display when no option is selected.
 * @param dropdownMaxHeight The maximum height of the dropdown list. Defaults to 200.dp.
 * @param optionEnabled Whether an option can be picked. Disabled options are dimmed and skipped by the arrow keys.
 * @param optionGroup The heading an option is listed under, or null for none. Options without a group come first.
 * @param onQueryChange When set, [options] are shown as given, with no local filtering. Receives each
 *      new search text, and "" when the popup closes with a search left in it.
 * @param loading Shows a spinner while [options] is empty, and announces the loading state.
 */
@Composable
fun <T> ComboBox(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = MaterialTheme.komoStrings.selectPlaceholder,
    isError: Boolean = false,
    supportingText: String? = null,
    colors: FieldColors = KomoFieldDefaults.colors(),
    dropdownMaxHeight: Dp = 200.dp,
    optionEnabled: (T) -> Boolean = { true },
    optionGroup: (T) -> String? = { null },
    onQueryChange: ((String) -> Unit)? = null,
    loading: Boolean = false
) {
    val enabled = fieldEnabled(enabled)
    val isError = isError || LocalFieldState.current?.error != null
    val displayText = selectedOption?.let(label)
    val triggerSemantics = fieldTriggerSemantics(modifier, displayText ?: placeholder, isError, supportingText)
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    var expanded by remember { mutableStateOf(false) }

    // Width of the trigger, so the popup can match it. Position/flipping is handled by the provider.
    var inputWidthPx by remember { mutableIntStateOf(0) }

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusVisible()
    val isPressed by interactionSource.collectIsPressedAsState()

    val currentBorderColor = animateColorAsState(
        targetValue = when {
            isError -> colors.errorBorder
            !enabled -> colors.border
            isFocused || isPressed || expanded -> colors.focusedBorder
            else -> colors.border
        },
        animationSpec = tween(150), label = "comboboxBorderColor"
    )

    val textColor = if (enabled) colors.text else colors.placeholder
    val iconTint = styles.mutedForeground
    val containerBackground = if (enabled) Color.Transparent else styles.muted

    Column(modifier = modifier) {
        // Input field that triggers the dropdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KomoFieldDefaults.Height)
                .onSizeChanged { inputWidthPx = it.width }
                .clip(RoundedCornerShape(radius.md))
                .background(containerBackground)
                .animatedBorder(1.dp, RoundedCornerShape(radius.md)) { currentBorderColor.value }
                .openOnArrowKeys(enabled) { expanded = true }
                .then(triggerSemantics)
                .komoClickable(
                    onClick = { expanded = !expanded },
                    enabled = enabled,
                    role = Role.DropdownList,
                    shape = RoundedCornerShape(radius.md),
                    stateDescription = if (expanded) MaterialTheme.komoStrings.expanded else MaterialTheme.komoStrings.collapsed,
                    interactionSource = interactionSource,
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = displayText ?: placeholder,
                    color = if (displayText != null) textColor else colors.placeholder,
                    style = MaterialTheme.komoTypography.body,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = KomoIcons.KeyboardArrowDown,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (supportingText != null) {
            FieldSupportingText(supportingText, isError, colors)
        }

        if (expanded) {
            OptionPopup(
                options = options,
                label = label,
                isSelected = { it == selectedOption },
                onPick = {
                    onOptionSelected(it)
                    expanded = false
                },
                onDismiss = { expanded = false },
                width = with(LocalDensity.current) { inputWidthPx.toDp() },
                optionEnabled = optionEnabled,
                optionGroup = optionGroup,
                filter = { all, query -> if (onQueryChange == null) filterOptions(all, query, label) else all },
                maxHeight = dropdownMaxHeight,
                onQueryChange = onQueryChange,
                loading = loading,
            )
        }
    }
}
