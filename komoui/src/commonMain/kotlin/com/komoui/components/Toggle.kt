package com.komoui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.animatedBackground
import com.komoui.utils.komoToggleable

/** Visual style of a [Toggle]. */
enum class ToggleVariant {
    /** Transparent background. */
    Default,

    /** Transparent background with a 1.dp [com.komoui.themes.KomoStyles.input] border. */
    Outline
}

/** Size of a [Toggle]. The height is fixed; the width is at least the height. */
enum class ToggleSize(internal val height: Dp) {
    /** 36.dp tall. */
    Default(36.dp),

    /** 32.dp tall. */
    Sm(32.dp),

    /** 40.dp tall. */
    Lg(40.dp)
}

/**
 * A two-state button that is either pressed (on) or not, like shadcn/ui's Toggle.
 *
 * State is controlled when [pressed] is non-null (only [pressed] drives it; update it from
 * [onPressedChange]), otherwise uncontrolled and seeded by [initialPressed].
 *
 * @param pressed Controlled pressed state. Leave `null` for uncontrolled mode.
 * @param initialPressed Starting state in uncontrolled mode.
 * @param onPressedChange Called with the requested new state when the user taps the toggle.
 * @param modifier The modifier to be applied to the toggle.
 * @param variant The [ToggleVariant] of the toggle.
 * @param size The [ToggleSize] of the toggle.
 * @param shape The shape the toggle is clipped to.
 * @param enabled When `false` the toggle is dimmed to 50% alpha and not interactive.
 * @param content The label or icon, tinted with the toggle's content color.
 */
@Composable
fun Toggle(
    pressed: Boolean? = null,
    initialPressed: Boolean = false,
    onPressedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    variant: ToggleVariant = ToggleVariant.Default,
    size: ToggleSize = ToggleSize.Default,
    shape: Shape = RoundedCornerShape(MaterialTheme.radius.md),
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    var internalPressed by remember(initialPressed) { mutableStateOf(initialPressed) }
    ToggleButton(
        pressed = pressed ?: internalPressed,
        onPressedChange = { next ->
            if (pressed == null) internalPressed = next
            onPressedChange?.invoke(next)
        },
        modifier = modifier,
        variant = variant,
        size = size,
        shape = shape,
        enabled = enabled,
        role = Role.Button,
        reserveTouchTarget = true,
        content = content
    )
}

/**
 * Stateless toggle used by [Toggle] and by [ToggleGroupItem]. [role] sets the accessibility role;
 * [reserveTouchTarget] is turned off inside a group so joined items keep their exact height.
 */
@Composable
internal fun ToggleButton(
    pressed: Boolean,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier,
    variant: ToggleVariant,
    size: ToggleSize,
    shape: Shape,
    enabled: Boolean,
    role: Role,
    reserveTouchTarget: Boolean,
    content: @Composable RowScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    // Idle is the hover color at alpha 0, not Color.Transparent: animateColorAsState interpolates
    // in Oklab without premultiplying, so fading to/from transparent black flashes dark mid-way.
    // Touch press feedback comes from the ripple; tinting it too added a muted step before accent.
    val background = animateColorAsState(
        targetValue = when {
            pressed -> styles.accent
            hovered -> styles.muted
            else -> styles.muted.copy(alpha = 0f)
        },
        animationSpec = tween(durationMillis = 100), label = "toggleBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (pressed) styles.accentForeground else styles.foreground,
        animationSpec = tween(durationMillis = 100), label = "toggleContentColor"
    )

    Row(
        modifier = modifier
            // Expands the touch target to 48.dp; must precede the size modifiers.
            .then(if (reserveTouchTarget) Modifier.minimumInteractiveComponentSize() else Modifier)
            .alpha(if (enabled) 1f else 0.5f)
            .height(size.height)
            .widthIn(min = size.height)
            .clip(shape)
            .animatedBackground(RectangleShape) { background.value }
            .then(
                if (variant == ToggleVariant.Outline) Modifier.border(1.dp, styles.input, shape)
                else Modifier
            )
            .komoToggleable(
                value = pressed,
                onValueChange = onPressedChange,
                enabled = enabled,
                role = role,
                shape = shape,
                interactionSource = interactionSource,
            )
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(MaterialTheme.komoTypography.bodyMedium) {
                content()
            }
        }
    }
}
