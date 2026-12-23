package com.komoui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import com.komoui.themes.radius
import com.komoui.themes.styles

/**
 * A Jetpack Compose Skeleton component for KomoUI.
 * Displays a placeholder loading state with a shimmer effect.
 *
 * @param modifier The modifier to be applied to the skeleton container.
 * @param shape The [Shape] of the skeleton (e.g. `CircleShape` for avatars). Defaults to `RoundedCornerShape(radius.md)`.
 * @param baseColor The base background color of the skeleton. Defaults to `MaterialTheme.styles.muted`.
 * @param shimmerColor The color of the shimmering highlight. Defaults to `MaterialTheme.styles.muted.copy(alpha = 0.5f)`.
 * @param animationDurationMillis The duration of one shimmer cycle in milliseconds.
 * @param gradientWidthRatio The ratio of the shimmer gradient's width to the skeleton's width.
 */
@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(MaterialTheme.radius.md),
    baseColor: Color = MaterialTheme.styles.muted,
    shimmerColor: Color = MaterialTheme.styles.muted.copy(alpha = 0.5f),
    animationDurationMillis: Int = 1500,
    gradientWidthRatio: Float = 0.5f
) {
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val fraction = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = animationDurationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "xShimmerTranslate"
    )

    Box(
        modifier = modifier.drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val travel = size.width * (1f + gradientWidthRatio)
            val gradientColors = listOf(baseColor, shimmerColor, baseColor)
            onDrawBehind {
                val x = fraction.value * travel
                drawOutline(
                    outline,
                    Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(x, 0f),
                        end = Offset(x + size.width * gradientWidthRatio, size.height)
                    )
                )
            }
        }
    )
}
