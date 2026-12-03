package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles

/**
 * A small keyboard-key chip for shortcut hints, such as `⌘` or `Ctrl`.
 *
 * The chip is at least 20sp square (20dp at the default font scale, growing with it), so
 * single-character keys look square and longer labels grow horizontally. The text is
 * label-sized and never wraps.
 *
 * @param text The key label.
 * @param modifier Optional [Modifier] for this Kbd.
 */
@Composable
fun Kbd(
    text: String,
    modifier: Modifier = Modifier
) {
    val styles = MaterialTheme.styles
    // sp, not dp, so the chip stays square-or-wider when the text grows with font scale
    val minSize = with(LocalDensity.current) { 20.sp.toDp() }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = minSize, minHeight = minSize)
            .background(styles.muted, RoundedCornerShape(MaterialTheme.radius.sm))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = styles.mutedForeground,
            style = MaterialTheme.komoTypography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

/**
 * Lays several [Kbd] chips out in a row with a small gap, e.g. `⌘` + `K`.
 *
 * @param modifier Optional [Modifier] for this group.
 * @param content The [Kbd] chips (or separators such as a `+` [Text]) to place in the row.
 */
@Composable
fun KbdGroup(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
