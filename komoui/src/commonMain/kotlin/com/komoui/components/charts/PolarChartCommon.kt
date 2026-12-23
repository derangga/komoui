package com.komoui.components.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// Shared helpers of PieChart and RadialChart. Angles are in degrees, 0 = 12 o'clock, clockwise.

/** A drawable angular range: [start] degrees from 12 o'clock, clockwise, spanning [sweep] degrees. */
@Immutable
internal data class PolarArc(val start: Float, val sweep: Float)

/** A positive, finite value: the only kind a pie slice draws. */
internal fun isDrawableValue(v: Float): Boolean = v > 0f && v.isFinite()

/** [d] wrapped into 0 until 360. */
internal fun normalizeDegrees(d: Float): Float {
    val m = d % 360f
    return if (m < 0f) m + 360f else m
}

/** Angle of [offset] around [center] in degrees, 0 = 12 o'clock, clockwise, in 0 until 360. */
internal fun polarAngleOf(offset: Offset, center: Offset): Float =
    normalizeDegrees(atan2(offset.x - center.x, center.y - offset.y) * (180f / PI.toFloat()))

/** The point [radius] from [center] at [degrees] (0 = 12 o'clock, clockwise). */
internal fun polarPoint(center: Offset, radius: Float, degrees: Float): Offset {
    val rad = degrees * (PI.toFloat() / 180f)
    return Offset(center.x + radius * sin(rad), center.y - radius * cos(rad))
}

/** Whether [angle] lies in the range starting at [start] and spanning [sweep] degrees (both ends inclusive). */
internal fun angleInArc(angle: Float, start: Float, sweep: Float): Boolean =
    normalizeDegrees(angle - start) <= sweep

/** Center and outer radius of the largest circle that fits a [width] x [height] box after [inset] on every side. */
@Immutable
internal data class PolarFrame(val center: Offset, val outerRadius: Float) {
    val isEmpty: Boolean get() = outerRadius <= 0f
}

internal fun polarFrame(width: Float, height: Float, inset: Float): PolarFrame =
    PolarFrame(Offset(width / 2f, height / 2f), (min(width, height) / 2f - inset).coerceAtLeast(0f))

/** [fraction] (0..1) as a percentage, one decimal only when needed: 0.45 gives "45%", 0.4567 gives "45.7%". */
internal fun formatPercent(fraction: Float): String {
    val tenths = (fraction.coerceIn(0f, 1f) * 1000f).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}%" else "${tenths / 10}.${tenths % 10}%"
}

/**
 * Top-left of a tooltip of [width] x [height] anchored at [anchor] inside a [boundsWidth] x [boundsHeight]
 * box: centered on the anchor, above it by [gap] (below it when there is no room above), clamped into the
 * bounds (a tooltip bigger than the bounds pins to the top-left).
 */
internal fun polarTooltipOrigin(
    anchor: Offset,
    width: Float,
    height: Float,
    boundsWidth: Float,
    boundsHeight: Float,
    gap: Float,
): Offset {
    val x = (anchor.x - width / 2f).coerceIn(0f, max(0f, boundsWidth - width))
    val above = anchor.y - gap - height
    val y = (if (above >= 0f) above else anchor.y + gap).coerceIn(0f, max(0f, boundsHeight - height))
    return Offset(x, y)
}

/**
 * Places a tooltip next to [anchor] via [polarTooltipOrigin]; fills the parent's bounds. [anchor] gets the
 * chart's size (the incoming max size) at layout time, so the parent must have a fixed one; null hides it.
 */
internal fun Modifier.polarTooltipPlacement(gapPx: Float, anchor: (Size) -> Offset?): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    val bounds = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
    val origin = anchor(bounds)?.let {
        polarTooltipOrigin(it, placeable.width.toFloat(), placeable.height.toFloat(), bounds.width, bounds.height, gapPx)
    }
    layout(constraints.maxWidth, constraints.maxHeight) {
        if (origin != null) placeable.place(origin.x.roundToInt(), origin.y.roundToInt())
    }
}

/** Filled sector (pie) when [innerRadius] <= 0, else a ring segment (donut), between the two radii. */
internal fun DrawScope.drawPolarArc(
    color: Color,
    startDegrees: Float,
    sweepDegrees: Float,
    center: Offset,
    innerRadius: Float,
    outerRadius: Float,
) {
    if (outerRadius <= innerRadius) return
    if (innerRadius <= 0f) {
        drawArc(
            color = color,
            startAngle = startDegrees - 90f,
            sweepAngle = sweepDegrees,
            useCenter = true,
            topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
            size = Size(outerRadius * 2f, outerRadius * 2f),
        )
    } else {
        drawStrokeArc(color, startDegrees, sweepDegrees, center, (innerRadius + outerRadius) / 2f, outerRadius - innerRadius)
    }
}

/** An arc stroked [width] wide along the circle of [radius] around [center]. */
internal fun DrawScope.drawStrokeArc(
    color: Color,
    startDegrees: Float,
    sweepDegrees: Float,
    center: Offset,
    radius: Float,
    width: Float,
    cap: StrokeCap = StrokeCap.Butt,
) {
    if (radius <= 0f || width <= 0f) return
    drawArc(
        color = color,
        startAngle = startDegrees - 90f,
        sweepAngle = sweepDegrees,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = width, cap = cap),
    )
}

/**
 * Which slice / ring is selected, plus a 0..1 emphasis per key that animates in on selection and out on
 * deselection. Read [emphasis] in a draw lambda so the animation never recomposes.
 */
@Stable
internal class PolarSelectionState {
    var selectedKey by mutableStateOf<String?>(null)
        private set
    private var previousKey by mutableStateOf<String?>(null)
    private val progress = Animatable(1f)

    /** Taps on [key] (null = tapped nothing): selects it, or clears the selection if it already is. */
    suspend fun tap(key: String?, animate: Boolean) {
        val next = if (key == selectedKey) null else key
        if (next == selectedKey) return
        previousKey = selectedKey
        selectedKey = next
        if (animate) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 180))
        } else {
            progress.snapTo(1f)
        }
    }

    fun emphasis(key: String): Float = when (key) {
        selectedKey -> progress.value
        previousKey -> 1f - progress.value
        else -> 0f
    }
}

/** Intro sweep progress 0..1: runs once when the first data arrives, later data changes snap. */
@Composable
internal fun rememberPolarIntro(animate: Boolean, hasData: Boolean): Animatable<Float, AnimationVector1D> {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate, hasData) {
        if (!animate) {
            progress.snapTo(1f)
        } else if (hasData && progress.value < 1f) {
            progress.animateTo(1f, tween(durationMillis = 800))
        }
    }
    return progress
}

/** [this] without [key] when present, else with it. */
internal fun Set<String>.toggled(key: String): Set<String> = if (key in this) this - key else this + key

/**
 * Hosts [content] in a square as wide as the hole, in the middle of the chart; shows nothing without content
 * or a hole. [holeRadius] gets the chart's size (the incoming max size) at layout time, so the content is
 * composed with the chart and not a frame later.
 */
@Composable
internal fun PolarCenterContent(holeRadius: (Size) -> Float, content: (@Composable BoxScope.() -> Unit)?) {
    if (content == null) return
    Box(
        modifier = Modifier.layout { measurable, constraints ->
            val chartSize = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
            val side = (holeRadius(chartSize) * 2f).roundToInt()
            if (side > 0) {
                val placeable = measurable.measure(Constraints.fixed(side, side))
                layout(side, side) { placeable.place(0, 0) }
            } else {
                layout(0, 0) {}
            }
        },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * Root of the polar charts: centers the chart, adds the screen-reader [description] and, when
 * [showLegend], the legend at [legendPosition].
 */
@Composable
internal fun PolarChartLayout(
    description: String,
    showLegend: Boolean,
    legendItems: List<ChartLegendItem>,
    legendPosition: ChartLegendPosition,
    hiddenKeys: Set<String>,
    onToggle: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
    chart: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (showLegend) {
            ChartLegendLayout(
                position = legendPosition,
                legend = {
                    ChartLegend(
                        items = legendItems,
                        position = legendPosition,
                        hiddenKeys = hiddenKeys,
                        onToggle = onToggle,
                    )
                },
                // Fills the space the layout leaves, so the square chart is centered in it.
                content = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { chart() } },
            )
        } else {
            chart()
        }
    }
}

/** Distance in pixels from [offset] to [center]. */
internal fun distanceFrom(offset: Offset, center: Offset): Float = hypot(offset.x - center.x, offset.y - center.y)
