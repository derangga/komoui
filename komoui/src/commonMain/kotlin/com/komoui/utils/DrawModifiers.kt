package com.komoui.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Like `Modifier.background`, but [color] is read only while drawing, so animating it does not recompose. */
internal fun Modifier.animatedBackground(shape: Shape, color: () -> Color): Modifier =
    drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        onDrawBehind {
            val current = color()
            if (current.isSpecified) drawOutline(outline, current)
        }
    }

/** Like `Modifier.border`, but [color] is read only while drawing, so animating it does not recompose. */
internal fun Modifier.animatedBorder(width: Dp, shape: Shape, color: () -> Color): Modifier =
    drawWithCache {
        // Whole pixels and capped at half the node, as Modifier.border does.
        val strokePx = min(
            if (width == Dp.Hairline) 1f else ceil(width.toPx()),
            ceil(size.minDimension / 2)
        )
        if (strokePx <= 0f || size.minDimension <= 0f) {
            return@drawWithCache onDrawWithContent { drawContent() }
        }
        val outline = shape.createOutline(size, layoutDirection, this)
        // A stroke wider than the node has no hole left, so fill the shape.
        if (strokePx * 2 > size.minDimension) {
            return@drawWithCache onDrawWithContent {
                drawContent()
                drawOutline(outline, color())
            }
        }
        val half = strokePx / 2
        val stroke = Stroke(strokePx)
        when (outline) {
            is Outline.Rectangle -> {
                val topLeft = Offset(half, half)
                val inner = Size(size.width - strokePx, size.height - strokePx)
                onDrawWithContent {
                    drawContent()
                    drawRect(color(), topLeft, inner, style = stroke)
                }
            }
            is Outline.Rounded -> {
                val path = Path().apply { addRoundRect(outline.roundRect.insetBy(half)) }
                onDrawWithContent {
                    drawContent()
                    drawPath(path, color(), style = stroke)
                }
            }
            is Outline.Generic -> {
                // A path cannot be inset, so stroke twice as wide and clip away the outer half.
                val doubleStroke = Stroke(strokePx * 2)
                onDrawWithContent {
                    drawContent()
                    clipPath(outline.path) {
                        drawPath(outline.path, color(), style = doubleStroke)
                    }
                }
            }
        }
    }

/** Moves every edge in by [delta] and shrinks the corner radii to match, never below zero. */
internal fun RoundRect.insetBy(delta: Float): RoundRect {
    fun CornerRadius.shrink() = CornerRadius(max(0f, x - delta), max(0f, y - delta))
    return RoundRect(
        left = left + delta,
        top = top + delta,
        right = right - delta,
        bottom = bottom - delta,
        topLeftCornerRadius = topLeftCornerRadius.shrink(),
        topRightCornerRadius = topRightCornerRadius.shrink(),
        bottomRightCornerRadius = bottomRightCornerRadius.shrink(),
        bottomLeftCornerRadius = bottomLeftCornerRadius.shrink()
    )
}
