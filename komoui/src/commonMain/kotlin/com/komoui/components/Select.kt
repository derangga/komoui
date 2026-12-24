package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.FieldColors
import com.komoui.themes.KomoFieldDefaults
import com.komoui.themes.komoStrings
import com.komoui.themes.styles
import com.komoui.themes.komoTypography
import com.komoui.utils.KomoIcons
import com.komoui.utils.animatedBorder
import com.komoui.utils.collectIsFocusVisible
import com.komoui.utils.komoClickable

/**
 * A Jetpack Compose Select component for KomoUI.
 * Provides a dropdown list for selecting an option, appearing as a popover.
 *
 * This generic overload allows selecting from a list of any type [T].
 *
 * @param T The type of items in the options list.
 * @param options The list of options to display in the select dropdown.
 * @param selectedOption The currently selected option. Null if no option is selected.
 * @param onOptionSelected Callback invoked when an option is selected. Provides the selected item.
 * @param label A function that converts an option of type [T] to a display string.
 * @param modifier The modifier to be applied to the select container.
 * @param enabled Whether the select is interactive. When false, the component is visually dimmed and cannot be clicked.
 * @param placeholder The placeholder text to display when no option is selected.
 * @param optionEnabled Whether an option can be picked. Disabled options are dimmed and skipped by the arrow keys.
 * @param optionGroup The heading an option is listed under, or null for none. Options without a group come first.
 */
@Composable
fun <T> Select(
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
    optionEnabled: (T) -> Boolean = { true },
    optionGroup: (T) -> String? = { null }
) {
    SelectField(
        options = options,
        displayText = selectedOption?.let { label(it) },
        isSelected = { it == selectedOption },
        onPick = onOptionSelected,
        label = label,
        modifier = modifier,
        enabled = enabled,
        placeholder = placeholder,
        isError = isError,
        supportingText = supportingText,
        colors = colors,
        optionEnabled = optionEnabled,
        optionGroup = optionGroup,
    )
}

/**
 * A Jetpack Compose Select component for KomoUI.
 * Provides a dropdown list for selecting a string option, appearing as a popover.
 *
 * This is a convenience overload for [List] of [String] options.
 *
 * @param options The list of string options to display in the select dropdown.
 * @param selectedOption The currently selected option. Null if no option is selected.
 * @param onOptionSelected Callback invoked when an option is selected. Provides the selected string.
 * @param modifier The modifier to be applied to the select container.
 * @param enabled Whether the select is interactive. When false, the component is visually dimmed and cannot be clicked.
 * @param placeholder The placeholder text to display when no option is selected.
 * @param optionEnabled Whether an option can be picked. Disabled options are dimmed and skipped by the arrow keys.
 * @param optionGroup The heading an option is listed under, or null for none. Options without a group come first.
 */
@Composable
fun Select(
    options: List<String>,
    selectedOption: String?,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = MaterialTheme.komoStrings.selectPlaceholder,
    isError: Boolean = false,
    supportingText: String? = null,
    colors: FieldColors = KomoFieldDefaults.colors(),
    optionEnabled: (String) -> Boolean = { true },
    optionGroup: (String) -> String? = { null }
) {
    Select(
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
        optionEnabled = optionEnabled,
        optionGroup = optionGroup
    )
}

/** Trigger and popup behind [Select] and [MultiSelect]. With [multiple] the popup stays open after a pick. */
@Composable
internal fun <T> SelectField(
    options: List<T>,
    displayText: String?,
    isSelected: (T) -> Boolean,
    onPick: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier,
    enabled: Boolean,
    placeholder: String,
    isError: Boolean,
    supportingText: String?,
    colors: FieldColors,
    optionEnabled: (T) -> Boolean,
    optionGroup: (T) -> String?,
    filter: ((List<T>, String) -> List<T>)? = null,
    multiple: Boolean = false,
) {
    val enabled = fieldEnabled(enabled)
    val isError = isError || LocalFieldState.current?.error != null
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
            enabled && (isFocused || isPressed || expanded) -> colors.focusedBorder
            else -> colors.border
        },
        animationSpec = tween(150), label = "selectBorderColor"
    )

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200), label = "selectArrowRotation"
    )

    Column(modifier = modifier.alpha(if (enabled) 1f else 0.5f)) {
        // Input field that triggers the dropdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KomoFieldDefaults.Height)
                .onSizeChanged { inputWidthPx = it.width }
                .animatedBorder(1.dp, RoundedCornerShape(radius.md)) { currentBorderColor.value }
                .clip(RoundedCornerShape(radius.md))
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
                // Display selected option or placeholder
                Text(
                    text = displayText ?: placeholder,
                    color = if (displayText != null) colors.text else colors.placeholder,
                    style = MaterialTheme.komoTypography.body,
                    maxLines = if (multiple) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = KomoIcons.KeyboardArrowDown,
                    contentDescription = null,
                    tint = styles.mutedForeground,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = arrowRotation }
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
                isSelected = isSelected,
                onPick = {
                    onPick(it)
                    if (!multiple) expanded = false
                },
                onDismiss = { expanded = false },
                width = with(LocalDensity.current) { inputWidthPx.toDp() }, // Match width of the input field
                optionEnabled = optionEnabled,
                optionGroup = optionGroup,
                filter = filter,
                multiple = multiple,
            )
        }
    }
}
