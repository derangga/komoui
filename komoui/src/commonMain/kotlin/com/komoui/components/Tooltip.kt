package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.PopupAlignment
import com.komoui.utils.rememberAnchoredPopupPositionProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/** How long a tooltip opened by a long-press stays visible before hiding itself. */
private const val LONG_PRESS_TOOLTIP_VISIBLE_MILLIS = 2000L

/**
 * A small popup that describes its trigger, shown on pointer hover and on long-press.
 *
 * The tooltip is anchored to [content] and flips above it when there is no room below. It hides when
 * the pointer leaves, when the trigger is pressed, or about two seconds after a long-press. Pointer
 * events are only observed, never consumed, so clickable [content] keeps working.
 *
 * @param tooltip The tooltip body. Rendered with the label text style in the primary foreground color.
 * @param modifier Modifier applied to the trigger wrapper.
 * @param enabled When false the tooltip never shows and no gesture handling is added.
 * @param content The trigger the tooltip is anchored to.
 */
@Composable
fun Tooltip(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val styles = MaterialTheme.styles
    val shape = RoundedCornerShape(MaterialTheme.radius.md)
    val positionProvider = rememberAnchoredPopupPositionProvider(gap = 4.dp, alignment = PopupAlignment.Center)

    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var longPressed by remember { mutableStateOf(false) }
    // Set by a press so a click hides the hover tooltip until the pointer leaves and re-enters.
    var hoverDismissed by remember { mutableStateOf(false) }

    // Composed only when there is work, so an idle tooltip starts no coroutine.
    if (hoverDismissed && !hovered) {
        LaunchedEffect(Unit) { hoverDismissed = false }
    }
    if (longPressed) {
        LaunchedEffect(Unit) {
            delay(LONG_PRESS_TOOLTIP_VISIBLE_MILLIS)
            longPressed = false
        }
    }

    val gestureModifier = if (enabled) {
        Modifier
            .hoverable(interactionSource)
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Initial pass and no consumption: the trigger's own click handling is unaffected.
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    hoverDismissed = true
                    longPressed = false
                    // shortcut: a drag past touch slop does not cancel, so a slow scroll can still open it.
                    val releasedEarly = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        true
                    }
                    if (releasedEarly == null) longPressed = true
                }
            }
    } else {
        Modifier
    }

    Box(modifier = modifier.then(gestureModifier)) {
        content()

        if (enabled && ((hovered && !hoverDismissed) || longPressed)) {
            Popup(popupPositionProvider = positionProvider) {
                CompositionLocalProvider(LocalFieldState provides null) {
                    Box(
                        modifier = Modifier
                            .background(styles.primary, shape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.komoTypography.label.copy(color = styles.primaryForeground)
                        ) {
                            tooltip()
                        }
                    }
                }
            }
        }
    }
}

/**
 * A text-only [Tooltip]. See the slot overload for behavior.
 *
 * @param text The tooltip text.
 * @param modifier Modifier applied to the trigger wrapper.
 * @param enabled When false the tooltip never shows and no gesture handling is added.
 * @param content The trigger the tooltip is anchored to.
 */
@Composable
fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Tooltip(tooltip = { Text(text) }, modifier = modifier, enabled = enabled, content = content)
}
