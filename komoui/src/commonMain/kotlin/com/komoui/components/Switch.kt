package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoStyles
import com.komoui.themes.styles
import com.komoui.utils.animatedBorder
import com.komoui.utils.komoToggleable

/**
 * A Jetpack Compose Switch component for KomoUI.
 * Provides a toggle switch for boolean states.
 *
 * @param checked Whether this switch is checked.
 * @param onCheckedChange Callback invoked when the switch's checked state changes.
 * @param modifier The modifier to be applied to the switch.
 * @param enabled Controls the enabled state of the switch.
 * @param colors [SwitchStyle] that will be used to resolve the colors used for this switch in
 */
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchStyle = SwitchDefaults.colors()
) {
    val enabled = fieldEnabled(enabled)
    val density = LocalDensity.current

    val switchWidth = 40.dp
    val switchHeight = 18.dp
    val thumbSize = 16.dp
    val borderWidth = 1.dp

    val thumbOffset = animateFloatAsState(
        targetValue = with(density) {
            if (checked) (switchWidth - thumbSize - borderWidth * 2).toPx() else borderWidth.toPx()
        },
        animationSpec = tween(durationMillis = 150), label = "thumbOffset"
    )

    val trackColor = animateColorAsState(
        targetValue = if (checked) colors.checkedTrack else colors.uncheckedTrack,
        animationSpec = tween(durationMillis = 150), label = "trackColor"
    )

    val borderColor = animateColorAsState(
        targetValue = if (checked) colors.checkedBorder else colors.uncheckedBorder,
        animationSpec = tween(durationMillis = 150), label = "borderColor"
    )

    val thumbColor = animateColorAsState(
        targetValue = if (checked) colors.checkedThumb else colors.uncheckedThumb,
        animationSpec = tween(durationMillis = 150), label = "thumbColor"
    )

    val disabledAlpha = 0.5f // Alpha for disabled state
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            // A null callback means the parent owns interaction (e.g. a clickable labeled row):
            // drop our own click handling and toggleable semantics entirely. When interactive,
            // reserve a 48.dp touch target (visual stays 40x18, drawn below by size + drawBehind).
            .then(
                if (onCheckedChange != null) {
                    Modifier
                        .komoToggleable(
                            value = checked,
                            onValueChange = onCheckedChange,
                            enabled = enabled,
                            role = Role.Switch,
                            shape = CircleShape,
                            interactionSource = interactionSource,
                        )
                        .minimumInteractiveComponentSize()
                } else {
                    Modifier
                }
            )
            .size(width = switchWidth, height = switchHeight)
            .animatedBorder(borderWidth, CircleShape) {
                borderColor.value.copy(alpha = if (enabled) 1f else disabledAlpha)
            }
            .drawBehind {
                val trackCornerRadius = CornerRadius(switchHeight.toPx() / 2f)
                val thumbRadius = thumbSize.toPx() / 2f

                // Draw track
                drawRoundRect(
                    color = trackColor.value.copy(alpha = if (enabled) 1f else disabledAlpha),
                    size = Size(size.width, size.height),
                    cornerRadius = trackCornerRadius
                )

                // Draw thumb
                val thumbX = thumbOffset.value + thumbRadius
                drawCircle(
                    color = thumbColor.value.copy(alpha = if (enabled) 1f else disabledAlpha),
                    radius = thumbRadius,
                    center = Offset(
                        x = if (layoutDirection == LayoutDirection.Rtl) size.width - thumbX else thumbX,
                        y = size.height / 2f
                    )
                )
            }
    )
}

data class SwitchStyle(
    val checkedBorder: Color,
    val checkedTrack: Color,
    val checkedThumb: Color,
    val uncheckedBorder: Color,
    val uncheckedTrack: Color,
    val uncheckedThumb: Color,
)

object SwitchDefaults {
    private fun colorsFrom(styles: KomoStyles): SwitchStyle {
        return SwitchStyle(
            checkedBorder = styles.primary,
            checkedTrack = styles.primary,
            checkedThumb = styles.primaryForeground,
            uncheckedBorder = styles.input,
            uncheckedTrack = styles.input,
            uncheckedThumb = styles.primary
        )
    }

    @Composable
    fun colors(): SwitchStyle = colorsFrom(MaterialTheme.styles)

    @Composable
    fun colors(overrides: SwitchStyle.() -> SwitchStyle): SwitchStyle =
        colorsFrom(MaterialTheme.styles).overrides()
}
