package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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

/**
 * A rich popover that previews content for its trigger, shown on pointer hover and on long-press.
 *
 * The card opens after [openDelayMillis] of hover and closes [closeDelayMillis] after the pointer
 * has left both the trigger and the card, so the pointer can travel from the trigger onto the card.
 * On touch a long-press opens it immediately and a tap outside closes it. The card is anchored to
 * [content] and flips above it when there is no room below. Pointer events on the trigger are only
 * observed, never consumed, so clickable [content] keeps working.
 *
 * @param card The card body, laid out in a 256dp wide column styled like a [Popover].
 * @param modifier Modifier applied to the trigger wrapper.
 * @param enabled When false the card never shows and no gesture handling is added.
 * @param openDelayMillis Hover time before the card opens.
 * @param closeDelayMillis Time the pointer may be away from the trigger and card before it closes.
 * @param alignment Horizontal alignment of the card relative to the trigger.
 * @param content The trigger the card is anchored to.
 */
@Composable
fun HoverCard(
    card: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    openDelayMillis: Long = 700,
    closeDelayMillis: Long = 300,
    alignment: PopupAlignment = PopupAlignment.Center,
    content: @Composable () -> Unit
) {
    val styles = MaterialTheme.styles
    val shape = RoundedCornerShape(MaterialTheme.radius.md)
    val positionProvider = rememberAnchoredPopupPositionProvider(gap = 4.dp, alignment = alignment)

    val triggerSource = remember { MutableInteractionSource() }
    val cardSource = remember { MutableInteractionSource() }
    val triggerHovered by triggerSource.collectIsHoveredAsState()
    val cardHovered by cardSource.collectIsHoveredAsState()
    var longPressed by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    // Composed only when there is work. `visible` keeps it alive through the close delay.
    if (triggerHovered || cardHovered || longPressed || visible) {
        LaunchedEffect(triggerHovered, cardHovered, longPressed, openDelayMillis, closeDelayMillis) {
            if (triggerHovered || cardHovered || longPressed) {
                if (!visible && !longPressed) delay(openDelayMillis)
                visible = true
            } else if (visible) {
                delay(closeDelayMillis)
                visible = false
            }
        }
    }

    val gestureModifier = if (enabled) {
        Modifier
            .hoverable(triggerSource)
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Initial pass and no consumption: the trigger's own click handling is unaffected.
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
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

        if (enabled && visible) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = {
                    longPressed = false
                    visible = false
                }
            ) {
                CompositionLocalProvider(LocalFieldState provides null) {
                    Box(modifier = Modifier.shadow(4.dp, shape)) {
                        Column(
                            modifier = Modifier
                                .width(256.dp)
                                .hoverable(cardSource)
                                .background(styles.popover, shape)
                                .border(1.dp, styles.border, shape)
                                .padding(16.dp)
                        ) {
                            ProvideTextStyle(
                                value = MaterialTheme.komoTypography.body.copy(color = styles.popoverForeground)
                            ) {
                                card()
                            }
                        }
                    }
                }
            }
        }
    }
}
