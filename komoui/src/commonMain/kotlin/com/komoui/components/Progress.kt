package com.komoui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.styles
import kotlin.math.roundToInt

/**
 * A determinate linear progress bar.
 *
 * @param progress Completion fraction in 0..1 (values outside are coerced). Changes animate.
 * @param modifier The modifier to be applied to the progress bar container.
 * @param height The thickness of the bar.
 * @param trackColor The color of the unfilled track.
 * @param indicatorColor The color of the filled portion.
 */
@Composable
fun Progress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    trackColor: Color = MaterialTheme.styles.muted,
    indicatorColor: Color = MaterialTheme.styles.primary
) {
    val radius = MaterialTheme.radius
    // NaN (e.g. 0 of 0 bytes) passes coerceIn and would make roundToInt throw.
    val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val animatedProgress = animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 500), label = "progressAnimation"
    )

    Box(
        modifier = modifier
            .progressSemantics(clampedProgress)
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(radius.full))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                // fillMaxWidth(fraction), but reading the fraction only while measuring.
                .layout { measurable, constraints ->
                    val childConstraints = if (constraints.hasBoundedWidth) {
                        val width = (constraints.maxWidth * animatedProgress.value).roundToInt()
                            .coerceIn(constraints.minWidth, constraints.maxWidth)
                        constraints.copy(minWidth = width, maxWidth = width)
                    } else {
                        constraints
                    }
                    val placeable = measurable.measure(childConstraints)
                    layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
                }
                .height(height)
                .clip(RoundedCornerShape(radius.full))
                .background(indicatorColor)
        )
    }
}
