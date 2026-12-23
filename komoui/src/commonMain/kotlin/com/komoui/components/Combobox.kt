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
                .then(
                    if (enabled) {
                        Modifier.openOnArrowKeys(true) { expanded = true }.komoClickable(
                            onClick = { expanded = !expanded },
                            role = Role.DropdownList,
                            shape = RoundedCornerShape(radius.md),
                            stateDescription = if (expanded) MaterialTheme.komoStrings.expanded else MaterialTheme.komoStrings.collapsed,
                            interactionSource = interactionSource,
                        )
                    } else {
                        Modifier
                    }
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
                    text = selectedOption ?: placeholder,
                    color = if (selectedOption != null) textColor else colors.placeholder,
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
                label = { it },
                isSelected = { it == selectedOption },
                onPick = {
                    onOptionSelected(it)
                    expanded = false
                },
                onDismiss = { expanded = false },
                width = with(LocalDensity.current) { inputWidthPx.toDp() },
                optionEnabled = optionEnabled,
                optionGroup = optionGroup,
                filter = ::filterComboboxOptions,
                maxHeight = dropdownMaxHeight,
            )
        }
    }
}

/** Options containing [query] (case-insensitive); a blank query keeps every option. */
internal fun filterComboboxOptions(options: List<String>, query: String): List<String> =
    filterOptions(options, query) { it }
