package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem as ComposeDropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.SubmenuPositionProvider
import com.komoui.utils.animatedBackground
import com.komoui.utils.collectIsFocusVisible

// --- 3. Dropdown Menu Components ---

/**
 * A Jetpack Compose Dropdown Menu component for KomoUI.
 * Displays a popover menu when triggered.
 *
 * @param expanded Boolean state controlling the visibility of the dropdown menu.
 * @param onDismissRequest Callback invoked when the user tries to dismiss the menu.
 * @param trigger The composable content that will act as the trigger for the dropdown menu.
 * @param modifier The modifier to be applied to the dropdown menu's container.
 * @param offset The offset of the dropdown menu from its anchor.
 * @param content The composable content for the dropdown menu items.
 */
@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    trigger: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    Column {
        // The trigger composable (e.g., a button)
        trigger()

        // The DropdownMenu itself
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier
                .background(styles.popover, RoundedCornerShape(radius.md))
                .border(1.dp, styles.border, RoundedCornerShape(radius.md))
                .padding(4.dp),
            offset = offset,
            // Material's own surface would otherwise show around the background and border above.
            shape = RoundedCornerShape(radius.md),
            containerColor = styles.popover
        ) {
            // Content is provided by the caller, allowing for custom menu items
            CompositionLocalProvider(LocalFieldState provides null) {
                content()
            }
        }
    }
}

/**
 * A styled menu item for DropdownMenu.
 *
 * @param onClick Callback invoked when the item is clicked.
 * @param modifier The modifier to be applied to the menu item.
 * @param enabled Whether the item is enabled for interaction.
 * @param content The composable content for the menu item.
 */
@Composable
fun DropdownMenuItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused = interactionSource.collectIsFocusVisible()

    val containerColor = animateColorAsState(
        // Clear (not styles.background) so items match the popover container on themes where
        // popover != background. Accent at alpha 0, because Color.Transparent flashes dark mid-way.
        targetValue = if (isPressed || isHovered || isFocused) styles.accent else styles.accent.copy(alpha = 0f),
        animationSpec = tween(durationMillis = 100), label = "menuItemContainerColor"
    )

    val contentColor = if (enabled) styles.foreground else styles.mutedForeground

    ComposeDropdownMenuItem(
        text = {
            ProvideTextStyle(
                value = MaterialTheme.komoTypography.body.copy(color = contentColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(), // lets DropdownMenuShortcut reach the end edge
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        },
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .animatedBackground(RoundedCornerShape(radius.sm)) { containerColor.value }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = contentColor,
            leadingIconColor = contentColor,
            disabledTextColor = styles.mutedForeground,
            trailingIconColor = contentColor,
            disabledLeadingIconColor = styles.mutedForeground,
            disabledTrailingIconColor = styles.mutedForeground,
        ),
        contentPadding = PaddingValues(0.dp), // Remove default padding as we handle it with modifier.padding
        interactionSource = interactionSource
    )
}

/**
 * A styled separator for DropdownMenu.
 *
 * @param modifier The modifier to be applied to the separator.
 */
@Composable
fun DropdownMenuSeparator(modifier: Modifier = Modifier) {
    val styles = MaterialTheme.styles
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(1.dp)
            .background(styles.muted)
    )
}

/**
 * A heading above a group of items in a [DropdownMenu].
 *
 * @param text The heading text.
 * @param modifier The modifier to be applied to the label.
 */
@Composable
fun DropdownMenuLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = MaterialTheme.styles.foreground,
        style = MaterialTheme.komoTypography.body.copy(fontWeight = FontWeight.SemiBold),
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .semantics { heading() }
    )
}

/**
 * A [DropdownMenuItem] that toggles a setting, with a check mark when on. The menu stays open
 * unless [onCheckedChange] closes it.
 *
 * @param checked Whether the item is on.
 * @param onCheckedChange Called with the new value when the item is clicked.
 * @param modifier The modifier to be applied to the menu item.
 * @param enabled Whether the item is enabled for interaction.
 * @param content The composable content for the menu item.
 */
@Composable
fun DropdownMenuCheckboxItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    DropdownMenuItem(
        onClick = { onCheckedChange(!checked) },
        modifier = modifier.semantics {
            role = Role.Checkbox
            toggleableState = ToggleableState(checked)
        },
        enabled = enabled
    ) {
        MenuItemIndicator {
            if (checked) {
                Icon(KomoIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
        content()
    }
}

/**
 * A [DropdownMenuItem] for one choice out of several, with a dot when selected. The menu stays open
 * unless [onClick] closes it.
 *
 * @param selected Whether this item is the current choice.
 * @param onClick Callback invoked when the item is clicked.
 * @param modifier The modifier to be applied to the menu item.
 * @param enabled Whether the item is enabled for interaction.
 * @param content The composable content for the menu item.
 */
@Composable
fun DropdownMenuRadioItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    DropdownMenuItem(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.RadioButton
            this.selected = selected
        },
        enabled = enabled
    ) {
        MenuItemIndicator {
            if (selected) {
                Box(Modifier.size(8.dp).background(MaterialTheme.styles.foreground, CircleShape))
            }
        }
        content()
    }
}

/** Fixed-width slot for a check mark or dot, so items line up whether or not it is shown. */
@Composable
private fun MenuItemIndicator(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.padding(end = 8.dp).size(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Shortcut text such as "⌘K" at the end of a menu item. It only shows the text: handle the key
 * press yourself.
 *
 * @param text The shortcut to show.
 * @param modifier The modifier to be applied to the text.
 */
@Composable
fun RowScope.DropdownMenuShortcut(text: String, modifier: Modifier = Modifier) {
    Spacer(Modifier.weight(1f))
    Text(
        text = text,
        color = MaterialTheme.styles.mutedForeground,
        style = MaterialTheme.komoTypography.label,
        modifier = modifier.padding(start = 16.dp)
    )
}

/**
 * A menu item that opens a nested menu beside it, on click or with the forward arrow key. The back
 * arrow key closes it. Clicking a nested item should close the whole menu, as for any other item.
 *
 * @param label The text of the item.
 * @param modifier The modifier to be applied to the item.
 * @param enabled Whether the nested menu can be opened.
 * @param content The items of the nested menu.
 */
@Composable
fun DropdownMenuSub(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val strings = MaterialTheme.komoStrings
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val forwardKey = if (isRtl) Key.DirectionLeft else Key.DirectionRight
    val backKey = if (isRtl) Key.DirectionRight else Key.DirectionLeft
    var expanded by remember { mutableStateOf(false) }

    Box {
        DropdownMenuItem(
            onClick = { expanded = true },
            modifier = modifier
                .onPreviewKeyEvent { event ->
                    val opens = enabled && event.type == KeyEventType.KeyDown && event.key == forwardKey
                    if (opens) expanded = true
                    opens
                }
                .semantics { stateDescription = if (expanded) strings.expanded else strings.collapsed },
            enabled = enabled
        ) {
            Text(label)
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = KomoIcons.KeyboardArrowRight, // mirrors itself in right-to-left
                contentDescription = null,
                modifier = Modifier.padding(start = 16.dp).size(16.dp)
            )
        }
        if (expanded) {
            Popup(
                popupPositionProvider = SubmenuPositionProvider,
                properties = PopupProperties(focusable = true),
                onDismissRequest = { expanded = false }
            ) {
                CompositionLocalProvider(LocalFieldState provides null) {
                    SubmenuContent(backKey = backKey, onClose = { expanded = false }, content = content)
                }
            }
        }
    }
}

@Composable
private fun SubmenuContent(
    backKey: Key,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val shape = RoundedCornerShape(MaterialTheme.radius.md)
    val focusManager = LocalFocusManager.current
    val inputModeManager = LocalInputModeManager.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // The menu itself takes focus so it receives keys, then the first item when opened by keyboard.
        focusRequester.requestFocus()
        if (inputModeManager.inputMode == InputMode.Keyboard) focusManager.moveFocus(FocusDirection.Down)
    }

    Column(
        modifier = Modifier
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    backKey -> onClose()
                    Key.DirectionDown -> focusManager.moveFocus(FocusDirection.Down)
                    Key.DirectionUp -> focusManager.moveFocus(FocusDirection.Up)
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .focusRequester(focusRequester)
            .focusTarget()
            .shadow(2.dp, shape)
            .background(styles.popover, shape)
            .border(1.dp, styles.border, shape)
            .padding(4.dp)
            .width(IntrinsicSize.Max)
            .verticalScroll(rememberScrollState()),
        content = content
    )
}
