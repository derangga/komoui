package com.komoui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles

/** The direction a [ScrollArea] scrolls in. */
enum class ScrollAreaOrientation { Vertical, Horizontal }

/**
 * A scrollable container with a thin, rounded scrollbar thumb in the theme's border color.
 *
 * The thumb is drawn over the content and only appears when the content overflows. It is
 * purely visual: it cannot be dragged. Give the area a bounded size along the scroll axis
 * (e.g. `Modifier.height(200.dp)` for [ScrollAreaOrientation.Vertical]), otherwise nothing
 * overflows and nothing scrolls.
 *
 * @param modifier The modifier to be applied to the scroll area.
 * @param orientation Whether the content scrolls [ScrollAreaOrientation.Vertical]ly or [ScrollAreaOrientation.Horizontal]ly.
 * @param state The scroll state, to observe or control the scroll position.
 * @param content The scrollable content. Laid out in a Column (vertical) or Row (horizontal).
 */
@Composable
fun ScrollArea(
    modifier: Modifier = Modifier,
    orientation: ScrollAreaOrientation = ScrollAreaOrientation.Vertical,
    state: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit
) {
    val thumbColor = MaterialTheme.styles.border
    val vertical = orientation == ScrollAreaOrientation.Vertical

    Box(
        modifier = modifier.drawWithContent {
            drawContent()
            // shortcut: no fade in/out while scrolling, upgrade if an always-visible thumb feels noisy.
            val viewport = if (vertical) size.height else size.width
            val thumb = scrollbarThumb(viewport, state.maxValue.toFloat(), state.value.toFloat(), MinThumbLength.toPx())
                ?: return@drawWithContent
            val thickness = ThumbThickness.toPx()
            val inset = ThumbInset.toPx()
            // In RTL, content starts at the right edge and the vertical bar sits on the start side.
            val rtl = layoutDirection == LayoutDirection.Rtl
            drawRoundRect(
                color = thumbColor,
                topLeft = when {
                    vertical -> Offset(if (rtl) inset else size.width - thickness - inset, thumb.offset)
                    else -> Offset(if (rtl) size.width - thumb.offset - thumb.length else thumb.offset, size.height - thickness - inset)
                },
                size = if (vertical) Size(thickness, thumb.length) else Size(thumb.length, thickness),
                cornerRadius = CornerRadius(thickness / 2)
            )
        }
    ) {
        if (vertical) {
            Column(Modifier.fillMaxWidth().verticalScroll(state)) { content() }
        } else {
            Row(Modifier.horizontalScroll(state)) { content() }
        }
    }
}

private val ThumbThickness = 6.dp
private val ThumbInset = 2.dp
private val MinThumbLength = 24.dp

/** Length and start offset of a scrollbar thumb along its track, in px. */
internal data class ThumbGeometry(val length: Float, val offset: Float)

/**
 * Computes the thumb for a track as long as the viewport. Content size is `viewport + maxScroll`,
 * so the thumb length is `viewport / content` of the track (at least [minThumb]) and its offset
 * moves linearly, ending flush with the track end at [maxScroll]. Returns null when nothing overflows.
 */
internal fun scrollbarThumb(viewport: Float, maxScroll: Float, scroll: Float, minThumb: Float): ThumbGeometry? {
    if (maxScroll <= 0f || viewport <= 0f) return null
    val length = (viewport * viewport / (viewport + maxScroll)).coerceIn(minThumb.coerceAtMost(viewport), viewport)
    val offset = (viewport - length) * (scroll / maxScroll).coerceIn(0f, 1f)
    return ThumbGeometry(length, offset)
}
