package com.komoui.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.komoui.themes.LocalKomoStyles
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.min

// Shared clickable helpers for KomoUI's hand-rolled interactive components.
// Every one provides three things the raw foundation modifiers left out across the library:
//   1. ripple press/hover indication (was `indication = null` everywhere),
//   2. a visible keyboard-focus ring (styles.ring), which nothing had, and
//   3. a role + optional stateDescription so screen readers announce the control.
// See feedback.md §2.1 / issue shadcn-ui-kmp-mjl.1.

/**
 * Draws a 2.dp `styles.ring` focus ring following [shape] while the element is focused through the
 * keyboard. Inset stroke, so it never changes layout size. Apply right before the clickable so it
 * paints over the content and indication.
 *
 * With a caller's [interactionSource] the ring follows the focus emitted there, which may come from
 * another element. Without one, the clickable creates its source lazily and out of reach, so the
 * ring watches this element's focus target instead.
 */
private fun Modifier.komoFocusRing(
    interactionSource: InteractionSource?,
    enabled: Boolean,
    shape: Shape,
): Modifier = this then FocusRingElement(interactionSource, enabled, shape)

private data class FocusRingElement(
    val interactionSource: InteractionSource?,
    val enabled: Boolean,
    val shape: Shape,
) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(interactionSource, enabled, shape)

    override fun update(node: FocusRingNode) {
        node.enabled = enabled
        node.shape = shape
        node.updateSource(interactionSource)
    }
}

private class FocusRingNode(
    private var interactionSource: InteractionSource?,
    var enabled: Boolean,
    var shape: Shape,
) : Modifier.Node(), DrawModifierNode, FocusEventModifierNode, CompositionLocalConsumerModifierNode {
    private var focused = false
    private var collectJob: Job? = null

    override fun onAttach() = collectFocus()

    override fun onDetach() {
        focused = false
    }

    fun updateSource(source: InteractionSource?) {
        if (interactionSource == source) return
        interactionSource = source
        collectJob?.cancel()
        focused = false
        collectFocus()
    }

    private fun collectFocus() {
        val source = interactionSource ?: return
        collectJob = coroutineScope.launch {
            val focuses = mutableListOf<FocusInteraction.Focus>()
            source.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focuses.add(interaction)
                    is FocusInteraction.Unfocus -> focuses.remove(interaction.focus)
                }
                setFocused(focuses.isNotEmpty())
            }
        }
    }

    override fun onFocusEvent(focusState: FocusState) {
        if (interactionSource == null) setFocused(focusState.isFocused)
    }

    private fun setFocused(value: Boolean) {
        if (focused == value) return
        focused = value
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        // A disabled clickable has no focus target, so the focus event would be a child's.
        if (!focused || (interactionSource == null && !enabled)) return
        if (currentValueOf(LocalInputModeManager).inputMode != InputMode.Keyboard) return

        // Whole pixels and capped at half the node, as Modifier.border does.
        val strokePx = min(ceil(2.dp.toPx()), ceil(size.minDimension / 2))
        if (strokePx <= 0f) return
        val color = currentValueOf(LocalKomoStyles).ring
        val outline = shape.createOutline(size, layoutDirection, this)
        val half = strokePx / 2
        when {
            // A stroke wider than the node has no hole left, so fill the shape.
            strokePx * 2 > size.minDimension -> drawOutline(outline, color)
            outline is Outline.Rectangle -> drawRect(
                color = color,
                topLeft = outline.rect.topLeft + Offset(half, half),
                size = Size(outline.rect.width - strokePx, outline.rect.height - strokePx),
                style = Stroke(strokePx),
            )
            outline is Outline.Rounded -> drawPath(
                path = Path().apply { addRoundRect(outline.roundRect.insetBy(half)) },
                color = color,
                style = Stroke(strokePx),
            )
            // A path cannot be inset, so stroke twice as wide and clip away the outer half.
            outline is Outline.Generic -> clipPath(outline.path) {
                drawPath(outline.path, color, style = Stroke(strokePx * 2))
            }
        }
    }
}

/**
 * Focused through the keyboard, like CSS `:focus-visible`. Desktop and web focus a clickable on
 * mouse press too, but switch to [InputMode.Touch] first.
 */
@Composable
internal fun InteractionSource.collectIsFocusVisible(): Boolean {
    val focused by collectIsFocusedAsState()
    return focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
}

private fun Modifier.komoStateDescription(desc: String?): Modifier =
    if (desc != null) this.semantics { stateDescription = desc } else this

/**
 * Clickable with ripple, keyboard-focus ring, and a semantics [role]/[stateDescription].
 *
 * @param shape Shape the focus ring follows — pass the same shape the element is clipped to.
 */
fun Modifier.komoClickable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    shape: Shape = RectangleShape,
    stateDescription: String? = null,
    onClickLabel: String? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier =
    komoFocusRing(interactionSource, enabled, shape)
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = role,
            onClickLabel = onClickLabel,
            onClick = onClick,
        )
        .komoStateDescription(stateDescription)

/**
 * Toggleable (checkbox/switch) with ripple, keyboard-focus ring, and role/state semantics.
 */
fun Modifier.komoToggleable(
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    role: Role = Role.Checkbox,
    shape: Shape = RectangleShape,
    stateDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier =
    komoFocusRing(interactionSource, enabled, shape)
        .toggleable(
            value = value,
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = role,
            onValueChange = onValueChange,
        )
        .komoStateDescription(stateDescription)

/** [komoToggleable] for a checkbox that can also be indeterminate. */
internal fun Modifier.komoTriStateToggleable(
    state: ToggleableState,
    onClick: () -> Unit,
    enabled: Boolean,
    shape: Shape,
    interactionSource: MutableInteractionSource,
): Modifier =
    komoFocusRing(interactionSource, enabled, shape)
        .triStateToggleable(
            state = state,
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = Role.Checkbox,
            onClick = onClick,
        )

/**
 * Selectable (tab/day/radio) with ripple, keyboard-focus ring, and role/state semantics.
 */
fun Modifier.komoSelectable(
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role = Role.Tab,
    shape: Shape = RectangleShape,
    stateDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier =
    komoFocusRing(interactionSource, enabled, shape)
        .selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
        .komoStateDescription(stateDescription)
