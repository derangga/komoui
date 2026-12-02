package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles

/** The direction a [Separator] runs in. */
enum class SeparatorOrientation { Horizontal, Vertical }

/**
 * A Jetpack Compose Separator component for KomoUI.
 * Visually divides content with a thin line. It is purely decorative and exposes no semantics.
 *
 * A [SeparatorOrientation.Vertical] separator fills the maximum height of its parent, so the
 * parent must give it a bounded height (e.g. `Row(Modifier.height(24.dp))` or
 * `Row(Modifier.height(IntrinsicSize.Min))`).
 *
 * @param modifier The modifier to be applied to the separator.
 * @param orientation Whether the separator is [SeparatorOrientation.Horizontal] or [SeparatorOrientation.Vertical].
 * @param color The line color. Defaults to `MaterialTheme.styles.border`.
 * @param thickness The line thickness. Defaults to 1.dp.
 */
@Composable
fun Separator(
    modifier: Modifier = Modifier,
    orientation: SeparatorOrientation = SeparatorOrientation.Horizontal,
    color: Color = MaterialTheme.styles.border,
    thickness: Dp = 1.dp
) {
    val size = when (orientation) {
        SeparatorOrientation.Horizontal -> Modifier.fillMaxWidth().height(thickness)
        SeparatorOrientation.Vertical -> Modifier.fillMaxHeight().width(thickness)
    }
    Box(modifier = modifier.then(size).background(color))
}
