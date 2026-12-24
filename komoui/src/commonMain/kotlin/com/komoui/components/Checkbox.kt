package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoStyles
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.animatedBackground
import com.komoui.utils.animatedBorder
import com.komoui.utils.komoTriStateToggleable

/**
 * A Jetpack Compose Checkbox component for KomoUI.
 *
 * @param checked Whether this checkbox is checked.
 * @param onCheckedChange Callback to be invoked when the checkbox's checked state changes. When
 *      `null` the checkbox is display only, with no click handling or minimum touch target, so a
 *      clickable parent can own the interaction.
 * @param modifier The modifier to be applied to the checkbox.
 * @param enabled Controls the enabled state of the checkbox. When `false`, this checkbox will not
 *      be interactable.
 * @param colors [CheckboxStyle] that will be used to resolve the colors used for this checkbox in
 *      different states. See [CheckboxDefaults.colors].
 */
@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxStyle = CheckboxDefaults.colors()
) {
    CheckboxImpl(
        state = ToggleableState(checked),
        onClick = onCheckedChange?.let { { it(!checked) } },
        modifier = modifier,
        enabled = enabled,
        colors = colors,
    )
}

/** Draws [Checkbox] and [TriStateCheckbox]. */
@Composable
internal fun CheckboxImpl(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
    colors: CheckboxStyle,
) {
    val enabled = fieldEnabled(enabled)
    val radius = MaterialTheme.radius

    // Resolve all colors in a single block
    val resolved = when {
        !enabled -> ResolvedCheckboxColors(
            background = colors.disabledColor,
            border = colors.disabledColor,
            checkmark = colors.disabledCheckmarkColor
        )
        state != ToggleableState.Off -> ResolvedCheckboxColors(
            background = colors.checkedColor,
            border = colors.checkedBorderColor,
            checkmark = colors.checkedCheckmarkColor
        )
        else -> ResolvedCheckboxColors(
            background = colors.uncheckedColor,
            border = colors.uncheckedBorderColor,
            checkmark = colors.uncheckedCheckmarkColor
        )
    }

    // Color.Transparent is black at alpha 0, so fading to or from it flashes dark mid-way.
    val backgroundColor = animateColorAsState(
        targetValue = resolved.background.orClear(colors.checkedColor),
        animationSpec = tween(durationMillis = 100), label = "checkboxBackgroundColor"
    )
    val borderColor = animateColorAsState(
        targetValue = resolved.border,
        animationSpec = tween(durationMillis = 100), label = "checkboxBorderColor"
    )
    val checkmarkColor by animateColorAsState(
        targetValue = resolved.checkmark.orClear(colors.checkedCheckmarkColor),
        animationSpec = tween(durationMillis = 100), label = "checkboxCheckmarkColor"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()
    val ringColor = MaterialTheme.styles.ring

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .komoTriStateToggleable(
                            state = state,
                            onClick = onClick,
                            enabled = enabled,
                            shape = RoundedCornerShape(radius.sm),
                            interactionSource = interactionSource,
                        )
                        // Expands the touch target to 48.dp; the 24.dp visual stays (must follow min-size).
                        .minimumInteractiveComponentSize()
                } else {
                    // Read-only state, merged into a clickable parent row if there is one.
                    Modifier.semantics {
                        role = Role.Checkbox
                        toggleableState = state
                        if (!enabled) disabled()
                    }
                }
            )
            .size(24.dp)
            .clip(RoundedCornerShape(radius.sm))
            .animatedBackground(RectangleShape) { backgroundColor.value }
            .animatedBorder(1.dp, RoundedCornerShape(radius.sm)) {
                if (isPressed.value && enabled) ringColor else borderColor.value
            },
        contentAlignment = Alignment.Center
    ) {
        if (state != ToggleableState.Off) {
            Icon(
                imageVector = if (state == ToggleableState.On) KomoIcons.Check else KomoIcons.Remove,
                // Null: the box's semantics already announce checked state.
                contentDescription = null,
                tint = checkmarkColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun Color.orClear(other: Color): Color =
    if (this == Color.Transparent) other.copy(alpha = 0f) else this

private data class ResolvedCheckboxColors(
    val background: Color,
    val border: Color,
    val checkmark: Color
)

/**
 * Holds the color values used by a [Checkbox] in different states.
 *
 * @param checkedColor Background color when checked.
 * @param uncheckedColor Background color when unchecked.
 * @param disabledColor Background color when disabled.
 * @param disabledCheckmarkColor Checkmark color when disabled.
 * @param checkedCheckmarkColor Checkmark color when checked.
 * @param uncheckedCheckmarkColor Checkmark color when unchecked.
 * @param checkedBorderColor Border color when checked.
 * @param uncheckedBorderColor Border color when unchecked.
 */
data class CheckboxStyle(
    val checkedColor: Color,
    val uncheckedColor: Color,
    val disabledColor: Color,
    val disabledCheckmarkColor: Color,
    val checkedCheckmarkColor: Color,
    val uncheckedCheckmarkColor: Color,
    val checkedBorderColor: Color,
    val uncheckedBorderColor: Color,
)

/**
 * Contains the default values used by [Checkbox].
 */
object CheckboxDefaults {
    private fun colorsFrom(styles: KomoStyles): CheckboxStyle {
        return CheckboxStyle(
            checkedColor = styles.primary,
            uncheckedColor = Color.Transparent,
            disabledColor = styles.muted,
            disabledCheckmarkColor = styles.foreground,
            checkedCheckmarkColor = styles.primaryForeground,
            uncheckedCheckmarkColor = Color.Transparent,
            checkedBorderColor = styles.primary,
            uncheckedBorderColor = styles.input
        )
    }

    /** [CheckboxStyle] with the default KomoUI color scheme. */
    @Composable
    fun colors(): CheckboxStyle = colorsFrom(MaterialTheme.styles)

    /** [CheckboxStyle] with the default scheme, mutated by [overrides]. */
    @Composable
    fun colors(overrides: CheckboxStyle.() -> CheckboxStyle): CheckboxStyle =
        colorsFrom(MaterialTheme.styles).overrides()
}
