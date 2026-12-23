package com.komoui.components.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.themes.radius
import com.komoui.themes.styles
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter

/**
 * A single (x-category, y-value) data point shared by all chart types.
 */
@Immutable
data class ChartPoint(val x: String, val y: Float)

/**
 * A single chart series shared by [BarChart], [LineChart] and [AreaChart].
 *
 * @param key Stable identifier; used for animation keying and tooltip lookup.
 * @param label Human-readable label shown in legend / tooltip.
 * @param color Series color (bar fill / line stroke / area stroke + fill base).
 * @param points Ordered list of (x-category, y-value) points.
 */
@Immutable
data class ChartSeries(
    val key: String,
    val label: String,
    val color: Color,
    val points: List<ChartPoint>,
)

// Chart-type-specific aliases kept for source compatibility; all charts share one model.
typealias BarPoint = ChartPoint
typealias BarSeries = ChartSeries
typealias LinePoint = ChartPoint
typealias LineSeries = ChartSeries
typealias AreaPoint = ChartPoint
typealias AreaSeries = ChartSeries

/**
 * Configuration for chart axes and gridlines.
 *
 * @param showX Show x-axis tick labels.
 * @param showY Show y-axis tick labels.
 * @param showHorizontalGrid Draw dashed gridlines at y-ticks.
 * @param showVerticalGrid Draw dashed gridlines at x-categories.
 * @param yTickCount Target number of y-axis intervals (ticks = intervals + 1). Approximate: the
 *   step is snapped to 1/2/5 x 10^n, so the actual count can differ.
 * @param yDomain Optional override for y-axis range. If null, computed from data. When set, the
 *   domain is used exactly and ticks are nice step multiples inside it.
 * @param xLabelFormatter Transforms raw x labels before rendering.
 * @param yLabelFormatter Formats y values. The default prints compact tick labels (1.2K) and exact
 *   values in the tooltip, bar value labels and screen-reader summary (1234). A custom formatter is
 *   used for all of them.
 * @param includeZero When true (default) the computed y domain always contains 0. When false,
 *   [LineChart] and [AreaChart] fit the data instead (about 5% padding each side, snapped outward to
 *   nice ticks), so values like 980..1020 use the full height. Ignored by [BarChart], whose bars
 *   always start at a zero baseline, and when [yDomain] is set.
 */
@Immutable
data class ChartAxisOptions(
    val showX: Boolean = true,
    val showY: Boolean = true,
    val showHorizontalGrid: Boolean = true,
    val showVerticalGrid: Boolean = false,
    val yTickCount: Int = 4,
    val yDomain: ClosedFloatingPointRange<Float>? = null,
    val xLabelFormatter: (String) -> String = { it },
    val yLabelFormatter: (Float) -> String = DefaultYLabelFormatter,
    val includeZero: Boolean = true,
)

/**
 * The default [ChartAxisOptions.yLabelFormatter]. A named object (not a function reference) so
 * [ChartScaffold] can recognise it by identity and use step-aware tick labels ([formatTick]).
 */
internal object DefaultYLabelFormatter : (Float) -> String {
    override fun invoke(v: Float): String = defaultYFormatter(v)
}

/**
 * Y-axis tick label for [value] on an axis whose ticks are [step] apart. Uses the same K / M units
 * as [defaultYFormatter], but drops to a smaller unit when [step] would need more than one decimal
 * in it, and prints exactly as many decimals as [step] needs, so consecutive ticks never collapse
 * to the same label (980, 990, 1000, 1010 rather than 980, 990, 1K, 1K). Falls back to
 * [defaultYFormatter] for a non-positive / non-finite [step].
 */
internal fun formatTick(value: Float, step: Double): String {
    if (!(step > 0.0) || !step.isFinite()) return defaultYFormatter(value)
    var unit = when {
        abs(value) >= 1_000_000f -> 1_000_000.0
        abs(value) >= 1_000f -> 1_000.0
        else -> 1.0
    }
    while (unit > 1.0 && step / unit < 0.0999) unit /= 1_000.0 // 0.0999: slack for float-diff steps
    val unitStep = step / unit
    // step is 1/2/5 x 10^n, so its decimal count is -floor(log10); the 1e-6 absorbs float noise.
    val decimals = (-floor(log10(unitStep) + 1e-6)).toInt().coerceIn(0, 6)
    val suffix = when (unit) {
        1_000_000.0 -> "M"
        1_000.0 -> "K"
        else -> ""
    }
    return formatFixed(value / unit, decimals) + suffix
}

/**
 * The default for single data values (tooltip, bar value labels, screen-reader summary): the exact
 * value, never K / M compacted, rounded to 2 decimals, or to 2 significant digits below 1 (0.004 stays
 * "0.004"). Axis ticks keep the compact [formatTick] / [defaultYFormatter] labels.
 */
internal fun formatValue(v: Float): String {
    if (!v.isFinite()) return v.toString()
    val a = abs(v.toDouble())
    val decimals = if (a == 0.0 || a >= 1.0) 2 else ((-floor(log10(a))).toInt() + 1).coerceIn(2, 6)
    // shortcut: |v| above ~9e16 overflows Long in formatFixed; upgrade if charts ever plot such values.
    return formatFixed(v.toDouble(), decimals)
}

/** [DefaultValueFormatter] while [ChartAxisOptions.yLabelFormatter] is the default, else the caller's formatter. */
internal val ChartAxisOptions.valueFormatter: (Float) -> String
    get() = if (yLabelFormatter === DefaultYLabelFormatter) DefaultValueFormatter else yLabelFormatter

/** [formatValue] as a stable object, so `remember` keys on it don't change between compositions. */
internal object DefaultValueFormatter : (Float) -> String {
    override fun invoke(v: Float): String = formatValue(v)
}

/** [value] rounded half-up to [decimals] places, trailing zeros trimmed, never "-0" or scientific. */
private fun formatFixed(value: Double, decimals: Int): String {
    var scale = 1L
    repeat(decimals) { scale *= 10 }
    val scaled = floor(value * scale + 0.5).toLong()
    val a = abs(scaled)
    val frac = (a % scale).toString().padStart(decimals, '0').trimEnd('0')
    val body = if (frac.isEmpty()) "${a / scale}" else "${a / scale}.$frac"
    return if (scaled < 0) "-$body" else body
}

internal fun defaultYFormatter(v: Float): String {
    val abs = abs(v)
    return when {
        abs >= 1_000_000f -> formatCompact(v / 1_000_000f) + "M"
        abs >= 1_000f -> formatCompact(v / 1_000f) + "K"
        v == v.toInt().toFloat() -> v.toInt().toString()
        else -> formatCompact(v)
    }
}

/** Rounds half-up to one decimal and prints without trailing ".0" or a "-0" (never scientific). */
private fun formatCompact(v: Float): String = formatFixed(v.toDouble(), 1)

/**
 * Y-axis domain plus the tick values to draw on it.
 *
 * @property domain Y range the plot maps onto the canvas height.
 * @property ticks Ascending tick values, all inside [domain].
 */
@Immutable
internal data class NiceAxis(
    val domain: ClosedFloatingPointRange<Float>,
    val ticks: List<Float>,
)

/** Slack for `value / step` landing a hair off an integer in floating point. */
private const val STEP_EPS = 1e-9

/** Fraction of the data span added on each side when the y domain is fitted to the data. */
private const val FIT_PADDING = 0.05

/**
 * Picks the 1/2/5 x 10^n step closest (in log scale) to [rawStep], so the tick count stays near
 * the target instead of always rounding up. Falls back to 1 for non-positive / non-finite input.
 */
internal fun niceStep(rawStep: Double): Double {
    if (!(rawStep > 0.0) || !rawStep.isFinite()) return 1.0
    val pow10 = 10.0.pow(floor(log10(rawStep)))
    val f = rawStep / pow10
    val nice = when {
        f >= 7.0710678 -> 10.0 // sqrt(50)
        f >= 3.1622777 -> 5.0 // sqrt(10)
        f >= 1.4142136 -> 2.0 // sqrt(2)
        else -> 1.0
    }
    return nice * pow10
}

// Integer index * step: no -0.0, and the same expression gives domain ends and ticks identical floats.
private fun tickAt(index: Long, step: Double): Float = (index * step).toFloat()

/**
 * Computes the y domain and "nice" ticks for data spanning [minValue]..[maxValue].
 *
 * Without [override] the range includes 0 when [includeZero] is true; otherwise it is the data range
 * padded by 5% of the span on each side (a zero span pads by 10% of |value|), never crossing 0 when
 * all data is >= 0 (or all <= 0). A nice step (1/2/5 x 10^n, aiming at [tickCount] intervals) is chosen first, then the domain is
 * widened to the surrounding step multiples: `floor(min / step) * step .. ceil(max / step) * step`.
 * With [override] the domain is exactly the override and the ticks are the step multiples that fall
 * inside it.
 *
 * Degenerate input (empty data, all zeros, NaN / infinite values) yields `0..1` in both modes.
 */
internal fun niceAxis(
    minValue: Float,
    maxValue: Float,
    tickCount: Int,
    override: ClosedFloatingPointRange<Float>? = null,
    includeZero: Boolean = true,
): NiceAxis {
    val intervals = tickCount.coerceIn(1, 50)

    if (override != null) {
        val lo = override.start.toDouble()
        val hi = override.endInclusive.toDouble()
        val span = hi - lo
        if (!(span > 0.0) || !span.isFinite()) return NiceAxis(override, listOf(override.start))
        val step = niceStep(span / intervals)
        val first = ceil(lo / step - STEP_EPS).toLong()
        val last = floor(hi / step + STEP_EPS).toLong()
        val ticks = (first..last).map { tickAt(it, step) }
        return NiceAxis(override, ticks.ifEmpty { listOf(override.start, override.endInclusive) })
    }

    var lo: Double
    var hi: Double
    if (includeZero) {
        lo = min(0f, minValue).toDouble()
        hi = max(0f, maxValue).toDouble()
    } else {
        lo = minValue.toDouble()
        hi = maxValue.toDouble()
    }
    if (!lo.isFinite() || !hi.isFinite()) {
        lo = 0.0
        hi = 0.0
    } else if (!includeZero) {
        val span = hi - lo
        val pad = when {
            span > 0.0 -> span * FIT_PADDING
            lo != 0.0 -> abs(lo) * 0.1
            else -> 1.0
        }
        // Padding must not push all-non-negative (all-non-positive) data across zero.
        if (lo >= 0.0) lo = max(lo - pad, 0.0) else lo -= pad
        if (hi <= 0.0) hi = min(hi + pad, 0.0) else hi += pad
    }
    if (hi <= lo) hi = lo + 1.0 // only when lo == hi == 0: all zeros or non-finite input, either mode

    val step = niceStep((hi - lo) / intervals)
    val first = floor(lo / step + STEP_EPS).toLong()
    val last = ceil(hi / step - STEP_EPS).toLong()
    return NiceAxis(
        domain = tickAt(first, step)..tickAt(last, step),
        ticks = (first..last).map { tickAt(it, step) },
    )
}

/**
 * Holds the inset of the plot area within the canvas — i.e. how much space
 * the axis labels eat at the left and bottom, plus [top] headroom so the max value's stroke, dot,
 * value label and the top y-axis label are not clipped at y = 0.
 */
@Stable
internal data class PlotInsets(val left: Float, val top: Float, val bottom: Float)

internal fun computePlotRect(canvasSize: Size, insets: PlotInsets): Rect =
    Rect(
        left = insets.left,
        top = insets.top,
        right = canvasSize.width,
        bottom = canvasSize.height - insets.bottom,
    )

/**
 * Active scrub state for drag tooltips. `index = null` means not scrubbing.
 */
@Stable
internal class ChartScrubState {
    var index: Int? by mutableStateOf(null)
}

@Composable
internal fun rememberChartScrubState(): ChartScrubState = remember { ChartScrubState() }

/**
 * Column under pixel [x] of a plot starting at [plotLeft] and [plotWidth] wide, split into
 * [columnCount] equal slots. Clamped to the first / last column outside the plot; null when there is
 * nothing to pick (no columns or no width).
 */
internal fun columnAt(x: Float, plotLeft: Float, plotWidth: Float, columnCount: Int): Int? {
    if (columnCount <= 0 || plotWidth <= 0f) return null
    val rel = ((x - plotLeft) / plotWidth).coerceIn(0f, 1f)
    return (rel * columnCount).toInt().coerceIn(0, columnCount - 1)
}

private enum class GestureStart { Tap, Scrub, LongPress, Cancel }

/**
 * Modifier that attaches tap-to-select and scrub gestures, never consuming before it knows which one
 * it is, so a scrolling parent (or this chart's own `horizontalScroll`) is never starved.
 *
 * - **Tap** (up within the long-press timeout and touch slop): selects the column under the finger
 *   and keeps it selected after release; tapping the selected column ([selected]) clears it. The
 *   down event is not consumed.
 * - **Drag** (only when the chart is not actually [scrolls]): a horizontal drag past slop scrubs: the selection follows
 *   the finger and release clears it. A vertical drag is left to the parent.
 * - **Long press then drag** (either mode): scrubs the same way. Everything from the long press until
 *   release is consumed. While [scrolls], a drag before the long press is not claimed, so it scrolls.
 *
 * [scrolls] is whether `horizontalScroll` is really attached (a scrollable chart whose content fits the
 * viewport does not scroll, so a plain drag scrubs there like in a non-scrollable chart).
 *
 * Positions are local to the node this modifier sits on; on the scrolled content box that is content
 * coordinates, so the plot describes the whole (unscrolled) content. The plot spans the node's width from
 * [plotStart] to [plotEndInset] before its end; the size is read per pick, so a resize needs no recomposition.
 *
 * With [vertical] the slots are stacked along y instead (horizontal bar rows): [plotStart] / [plotEndInset]
 * are then the plot's top and bottom insets. Pass `scrolls = true` there, so only a long press scrubs and a
 * plain (vertical) drag is left to a scrolling parent.
 */
internal fun Modifier.chartGestures(
    columnCount: Int,
    scrolls: Boolean,
    vertical: Boolean = false,
    plotStart: Float = 0f,
    plotEndInset: Float = 0f,
    selected: () -> Int?,
    onSelect: (Int?) -> Unit,
): Modifier = this.pointerInput(columnCount, plotStart, plotEndInset, scrolls, vertical) {
    fun pick(p: Offset): Int? {
        val length = (if (vertical) size.height else size.width) - plotStart - plotEndInset
        return columnAt(if (vertical) p.y else p.x, plotStart, length, columnCount)
    }
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val start = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            awaitGestureStart(down, viewConfiguration.touchSlop, scrolls)
        } ?: GestureStart.LongPress
        when (start) {
            GestureStart.Tap -> pick(down.position)
                ?.let { onSelect(if (it == selected()) null else it) }
            GestureStart.Scrub, GestureStart.LongPress -> {
                val id = down.id
                val pos = currentEvent.changes.firstOrNull { it.id == id }?.position ?: down.position
                try {
                    onSelect(pick(pos))
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == id }
                        if (change == null || change.changedToUp()) {
                            change?.consume()
                            break
                        }
                        if (change.positionChanged()) {
                            onSelect(pick(change.position))
                            change.consume()
                        }
                    }
                } finally {
                    onSelect(null) // release, or the gesture was cancelled (e.g. the modifier restarted)
                }
            }
            GestureStart.Cancel -> Unit
        }
    }
}

/**
 * Waits (until the caller's long-press timeout cancels it) for the first decisive event after
 * [down]: an up is a [GestureStart.Tap]; moving past [slop] horizontally is a [GestureStart.Scrub]
 * (consumed) unless [scrolls]; anything else (vertical drag, consumed by another node, pointer
 * lost) is [GestureStart.Cancel] and nothing is consumed.
 */
private suspend fun AwaitPointerEventScope.awaitGestureStart(
    down: PointerInputChange,
    slop: Float,
    scrolls: Boolean,
): GestureStart {
    while (true) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
            ?: return GestureStart.Cancel
        if (change.isConsumed) return GestureStart.Cancel
        if (change.changedToUp()) return GestureStart.Tap
        val delta = change.position - down.position
        if (delta.getDistance() > slop) {
            if (scrolls || abs(delta.y) > abs(delta.x)) return GestureStart.Cancel
            change.consume()
            return GestureStart.Scrub
        }
    }
}

/**
 * Cache phase of the plot's static layer: picks the stride / positions of the [measuredLabels] and
 * precomputes the grid line coordinates, then returns a draw lambda that only issues draw calls.
 * Reads no animation or scrub state, so it is rebuilt only when [ChartScaffold]'s `drawWithCache`
 * block is (size, data, style change).
 *
 * Draws horizontal grid lines, optional vertical grid lines and x-axis labels; y-axis labels live in
 * the pinned canvas ([prepareYAxis]).
 *
 * The caller is responsible for first computing the plot rectangle (i.e. leaving
 * space at the left for y labels and at the bottom for x labels).
 */
internal fun CacheDrawScope.prepareAxesAndGrid(
    plotRect: Rect,
    columnCount: Int,
    measuredLabels: List<TextLayoutResult>,
    yTicks: List<Float>,
    domain: ClosedFloatingPointRange<Float>,
    showHorizontalGrid: Boolean,
    showVerticalGrid: Boolean,
    gridColor: Color,
    labelColor: Color,
): DrawScope.() -> Unit {
    val span = domain.endInclusive - domain.start
    if (span <= 0f) return {}

    val strokePx = 1.dp.toPx()
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))

    val hY = if (showHorizontalGrid) {
        FloatArray(yTicks.size) { plotRect.bottom - ((yTicks[it] - domain.start) / span) * plotRect.height }
    } else FloatArray(0)

    val slot = if (columnCount > 0) plotRect.width / columnCount else 0f
    val vX = if (showVerticalGrid && columnCount > 0) {
        FloatArray(columnCount) { plotRect.left + slot * (it + 0.5f) }
    } else FloatArray(0)

    var layout = emptyList<Pair<Int, Float>>()
    if (measuredLabels.isNotEmpty()) {
        val stride = xLabelStride(
            widestLabelPx = measuredLabels.maxOf { it.size.width }.toFloat(),
            slotWidthPx = slot,
            minGapPx = 8.dp.toPx(),
        )
        layout = xLabelLayout(
            centers = List(measuredLabels.size) { plotRect.left + slot * (it + 0.5f) },
            widths = measuredLabels.map { it.size.width.toFloat() },
            left = plotRect.left,
            right = plotRect.right,
            minGap = 8.dp.toPx(),
            stride = stride,
        )
    }
    val labelY = plotRect.bottom + 6.dp.toPx()

    return {
        for (i in hY.indices) {
            drawLine(
                color = gridColor,
                start = Offset(plotRect.left, hY[i]),
                end = Offset(plotRect.right, hY[i]),
                strokeWidth = strokePx,
                pathEffect = if (yTicks[i] == domain.start) null else dashEffect,
            )
        }
        for (x in vX) {
            drawLine(
                color = gridColor,
                start = Offset(x, plotRect.top),
                end = Offset(x, plotRect.bottom),
                strokeWidth = strokePx,
                pathEffect = dashEffect,
            )
        }
        for ((i, x) in layout) {
            drawText(textLayoutResult = measuredLabels[i], color = labelColor, topLeft = Offset(x, labelY))
        }
    }
}

/**
 * Picks which x labels to draw (every [stride]th index) and their left x. Each label is centred on
 * its slot, clamped into [left]..[right], and skipped if clamping pushed it within [minGap] of the
 * previously drawn label. The last category, when on the stride, wins: it evicts earlier labels
 * it would collide with. Returns index to left-x pairs in ascending index order.
 */
internal fun xLabelLayout(
    centers: List<Float>,
    widths: List<Float>,
    left: Float,
    right: Float,
    minGap: Float,
    stride: Int,
): List<Pair<Int, Float>> {
    val drawn = ArrayList<Pair<Int, Float>>()
    for (i in centers.indices step stride.coerceAtLeast(1)) {
        val x = clampLabelLeft(centers[i], widths[i], left, right)
        fun collides() = drawn.lastOrNull()?.let { (j, px) -> x < px + widths[j] + minGap } == true
        if (i == centers.lastIndex) {
            while (collides()) drawn.removeAt(drawn.lastIndex)
        } else if (collides()) {
            continue
        }
        drawn.add(i to x)
    }
    return drawn
}

/**
 * Smallest N such that drawing every Nth x label leaves at least [minGapPx] between the widest
 * label and its neighbour, given each label owns a [slotWidthPx]-wide slot. Always >= 1.
 */
internal fun xLabelStride(widestLabelPx: Float, slotWidthPx: Float, minGapPx: Float): Int {
    if (!(slotWidthPx > 0f) || !widestLabelPx.isFinite()) return 1
    // The epsilon keeps an exact fit (e.g. 42 + 8 in 10px slots) from rounding up to the next stride.
    return ceil((widestLabelPx + minGapPx) / slotWidthPx - 1e-4f).toInt().coerceAtLeast(1)
}

/**
 * Left x for a label of [labelWidth] centred on [centerX], shifted to stay inside
 * [left]..[right]. A label wider than the plot is pinned to [left].
 */
internal fun clampLabelLeft(centerX: Float, labelWidth: Float, left: Float, right: Float): Float {
    if (labelWidth >= right - left) return left
    return (centerX - labelWidth / 2f).coerceIn(left, right - labelWidth)
}

/**
 * Cache phase of the pinned y-axis canvas: measures every tick label once and returns a draw lambda
 * that only draws them. Used when [ChartScaffold] shows the y-axis separately from the (possibly
 * scrolling) plot.
 *
 * @param yAxisRect The drawable area of the y-axis canvas, excluding the
 *   x-axis label strip at the bottom. Use [computePlotRect] with the y-axis
 *   canvas size and the same bottom inset used by the plot.
 */
internal fun CacheDrawScope.prepareYAxis(
    yAxisRect: Rect,
    yTicks: List<Float>,
    domain: ClosedFloatingPointRange<Float>,
    yLabelFormatter: (Float) -> String,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    labelColor: Color,
): DrawScope.() -> Unit {
    val span = domain.endInclusive - domain.start
    if (span <= 0f) return {}
    val gap = 4.dp.toPx()
    val labels = yTicks.map { tick ->
        val y = yAxisRect.bottom - ((tick - domain.start) / span) * yAxisRect.height
        val measured = textMeasurer.measure(yLabelFormatter(tick), labelStyle)
        measured to Offset(yAxisRect.right - measured.size.width - gap, y - measured.size.height / 2f)
    }
    return {
        for ((measured, topLeft) in labels) {
            drawText(textLayoutResult = measured, color = labelColor, topLeft = topLeft)
        }
    }
}

/**
 * Cache phase of the scrub indicator: builds the dash effect and stroke width once and returns a
 * draw lambda taking the active column, so a scrub frame only issues one `drawLine`.
 */
internal fun CacheDrawScope.prepareScrubIndicator(
    plotRect: Rect,
    columnCount: Int,
    color: Color,
): DrawScope.(Int) -> Unit {
    if (columnCount <= 0) return {}
    val slot = plotRect.width / columnCount
    val dash = 3.dp.toPx()
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
    val strokePx = 1.dp.toPx()
    return { activeIndex ->
        val x = plotRect.left + slot * (activeIndex + 0.5f)
        drawLine(
            color = color,
            start = Offset(x, plotRect.top),
            end = Offset(x, plotRect.bottom),
            strokeWidth = strokePx,
            pathEffect = dashEffect,
        )
    }
}

/**
 * Screen-reader summary for a chart: per series its label with min, max and latest value, where
 * latest is the last point and carries its x label. Values go through [format] (pass
 * `axisOptions.valueFormatter`, the tooltip's formatter) so spoken values match the screen.
 * The chart itself is a silent Canvas; apply this via `semantics { contentDescription = ... }` on the
 * chart root. Compute it under `remember`, not per composition: it scans every point.
 * Like the charts, it counts only the first series' number of points per series; extra points in a
 * longer series are not drawn and are left out of min, max and latest.
 *
 * Example: `Chart, 2 series. Revenue: min 10, max 214, latest 214 (Jun). Costs: no data`.
 * No series gives `Chart, no data`; a series without points gives `<label>: no data`. With [stacked] the
 * label ends with `. Stacked, latest total 354 (Jun)` (sum over all series of the last category).
 */
internal fun chartSemanticsLabel(
    series: List<ChartSeries>,
    format: (Float) -> String,
    stacked: Boolean = false,
): String {
    if (series.isEmpty()) return "Chart, no data"
    // The charts draw only the first series' column count; later points are never shown.
    val columns = series.first().points.size
    // Stacked bars also read out the latest stack total, the figure the stack height shows.
    val stackSummary = if (stacked && columns > 0) {
        ". Stacked, latest total ${format(columnTotals(series, columns).last())} (${series.first().points.last().x})"
    } else ""
    return series.joinToString(prefix = "Chart, ${series.size} series. ", separator = ". ", postfix = stackSummary) { s ->
        val points = s.points.take(columns)
        val last = points.lastOrNull()
        if (last == null) {
            "${s.label}: no data"
        } else {
            val min = points.minOf { it.y }
            val max = points.maxOf { it.y }
            "${s.label}: min ${format(min)}, max ${format(max)}, latest ${format(last.y)} (${last.x})"
        }
    }
}

/** The y values of [series]: one array per series, one entry per point. */
internal fun seriesValues(series: List<ChartSeries>): List<FloatArray> =
    series.map { s -> FloatArray(s.points.size) { s.points[it].y } }

/**
 * Per-point linear interpolation from [from] (values by series key) to the values of [to] at [t]
 * (0 = [from]'s values, 1 = [to]'s). The result is laid out like [seriesValues] of [to]. Series match by
 * key and points by index; a series or point with no counterpart in [from] keeps its [to] value, and
 * series only in [from] are dropped.
 */
internal fun lerpValues(from: Map<String, FloatArray>, to: List<ChartSeries>, t: Float): List<FloatArray> =
    to.map { s ->
        val prev = from[s.key]
        FloatArray(s.points.size) { i ->
            val y = s.points[i].y
            if (t >= 1f || prev == null || i >= prev.size) y else prev[i] + (y - prev[i]) * t
        }
    }

/**
 * One data change as [ChartScaffold] shows it: [from] holds the values (by series key) that were on screen
 * when [target] became the data, and [morph] runs 0 to 1 between them (it starts at 1 when nothing should
 * animate).
 */
internal class SeriesTransition(
    val from: Map<String, FloatArray>,
    val target: List<ChartSeries>,
    val morph: Animatable<Float, AnimationVector1D>,
) {
    // Built once: a settled chart asks for these on every cache rebuild.
    private val targetValues by lazy { seriesValues(target) }

    /** The values on screen right now, laid out like [seriesValues] of [target]. Reads [morph]. Don't write to the arrays. */
    fun current(): List<FloatArray> {
        val t = morph.value
        return if (t >= 1f) targetValues else lerpValues(from, target, t)
    }

    /** [current] keyed by series key, the start of the next transition. */
    fun currentByKey(): Map<String, FloatArray> = target.map { it.key }.zip(current()).toMap()
}

/** Remembers the latest [SeriesTransition] so the next one can start from what it displays. */
private class SeriesTransitionHolder {
    var last: SeriesTransition? = null
}

/** Intro [progress] (0 to 1, once) and the current data [transition] of a chart, see [rememberChartAnimation]. */
@Stable
internal class ChartAnimation(
    val progress: Animatable<Float, AnimationVector1D>,
    val transition: SeriesTransition,
)

/**
 * The animation state shared by [ChartScaffold] and the horizontal bar layout: the intro (reveal /
 * grow-in) runs once, when the first data arrives, and a later change of [series] morphs every value from
 * the one displayed to the new one (see [ChartScaffold]). Both take [durationMillis]; with [animate] false
 * everything snaps.
 */
@Composable
internal fun rememberChartAnimation(series: List<ChartSeries>, animate: Boolean, durationMillis: Int): ChartAnimation {
    // Intro (reveal / grow-in): once, when the first data arrives. Not keyed on the series, so a data
    // change mid-intro doesn't cancel it.
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    val hasData = series.any { it.points.isNotEmpty() }
    LaunchedEffect(hasData, animate) {
        if (!animate) {
            progress.snapTo(1f)
        } else if (hasData && progress.value < 1f) {
            progress.animateTo(1f, tween(durationMillis = durationMillis))
        }
    }

    // Data changes: created in composition (not in an effect) so the very frame that shows the new
    // series already starts at `from` instead of flashing the new values. `from` is what the previous
    // transition displays right now, so an interrupted morph continues from where it was. The first
    // data, a change with animate off, and an equal list (same remember key) don't animate.
    val transitionHolder = remember { SeriesTransitionHolder() }
    val transition = remember(series) {
        val previous = transitionHolder.last
        if (animate && previous != null && previous.target.any { it.points.isNotEmpty() }) {
            // withoutReadObservation: the morph value must not subscribe composition to every frame.
            SeriesTransition(Snapshot.withoutReadObservation { previous.currentByKey() }, series, Animatable(0f))
        } else {
            SeriesTransition(emptyMap(), series, Animatable(1f))
        }
    }
    // Committed only with the composition, so an abandoned one can't leave `last` on a never-shown transition.
    SideEffect { transitionHolder.last = transition }
    LaunchedEffect(transition, animate) {
        if (!animate) {
            transition.morph.snapTo(1f)
        } else if (transition.morph.value < 1f) {
            transition.morph.animateTo(1f, tween(durationMillis = durationMillis, easing = FastOutSlowInEasing))
        }
    }
    return remember(progress, transition) { ChartAnimation(progress, transition) }
}

/**
 * Plot geometry handed to a chart's prepare phase by [ChartScaffold]. Rebuilt when the canvas size,
 * data or style change, and every frame while a data morph runs, never otherwise.
 *
 * @property series The data passed to [ChartScaffold]: structure and colors. Its y values are the targets.
 * @property values The y values to draw, one array per series and one entry per point: interpolated while
 *   morphing, else the data's own.
 */
@Immutable
internal class ChartPlotGeometry(
    val plotRect: Rect,
    val domain: ClosedFloatingPointRange<Float>,
    val span: Float,
    val columnCount: Int,
    val slotWidth: Float,
    val series: List<ChartSeries>,
    val values: List<FloatArray>,
) {
    /** Canvas y coordinate of [value] on the plot's domain (not clamped to the plot). */
    fun yFor(value: Float): Float = plotRect.bottom - ((value - domain.start) / span) * plotRect.height

    /** Canvas position of each value, one per column starting at column 0 (the point of column i is `values[i]`). */
    fun positions(values: FloatArray): List<Offset> =
        List(min(values.size, columnCount)) { Offset(plotRect.left + slotWidth * (it + 0.5f), yFor(values[it])) }
}

/**
 * Draws the scrub dot (series-coloured ring plus [innerColor] fill) of every series that has a point
 * at column [index]. Shared by line and area charts.
 */
internal fun DrawScope.drawScrubDots(
    geometry: ChartPlotGeometry,
    index: Int,
    dotPx: Float,
    innerColor: Color,
) {
    for (i in geometry.series.indices) {
        val values = geometry.values[i]
        if (index >= values.size) continue
        val center = Offset(geometry.plotRect.left + geometry.slotWidth * (index + 0.5f), geometry.yFor(values[index]))
        drawCircle(color = geometry.series[i].color, radius = dotPx + 1.5f, center = center)
        drawCircle(color = innerColor, radius = dotPx, center = center)
    }
}

/**
 * [ChartScaffold]'s `prepareOverlay` for line and area charts: draws the scrub dots of the displayed
 * ([ChartPlotGeometry.values]) values at the active column. Cheap, so it is rebuilt per overlay-cache
 * rebuild instead of being shared with the series layer.
 */
internal fun scrubDotsOverlay(dotPx: Float, innerColor: Color): (ChartPlotGeometry) -> (DrawScope.(Int) -> Unit) =
    { geo ->
        val draw: DrawScope.(Int) -> Unit = { index -> drawScrubDots(geo, index, dotPx, innerColor) }
        draw
    }

/** Geometry for [size], or null when there is nothing to draw (no columns / series, or a zero-height domain). */
private fun plotGeometryOrNull(
    size: Size,
    insets: PlotInsets,
    domain: ClosedFloatingPointRange<Float>,
    columnCount: Int,
    series: List<ChartSeries>,
    values: List<FloatArray>,
): ChartPlotGeometry? {
    val span = domain.endInclusive - domain.start
    if (columnCount <= 0 || series.isEmpty() || span <= 0f) return null
    val plotRect = computePlotRect(size, insets)
    return ChartPlotGeometry(
        plotRect = plotRect,
        domain = domain,
        span = span,
        columnCount = columnCount,
        slotWidth = plotRect.width / columnCount,
        series = series,
        values = values,
    )
}

/**
 * Shared chart scaffold behind [BarChart], [LineChart] and [AreaChart]. Owns the pinned y-axis,
 * horizontal-scroll wiring, tap / scrub gestures ([chartGestures]), axes/grid, scrub indicator and tooltip.
 * The legend is not part of it: the public charts wrap it with [ChartWithLegend].
 *
 * Drawing is split in three layers so animation and scrubbing stay cheap, each with its own `graphicsLayer`:
 *  - a static layer (grid + x labels) and the pinned y-axis, each a `drawWithCache` whose cache block
 *    lays out the text and builds geometry and whose draw block reads no animation / scrub state (x labels
 *    are measured outside it, so a resize doesn't measure them again);
 *  - a series layer whose cache block calls [preparePlot] once per size / data / style change (the
 *    chart builds its paths, brushes and bar rects there) and returns the draw lambda taking the intro
 *    progress. It never reads `scrub.index`, so scrubbing doesn't re-record bars / paths;
 *  - a scrub overlay layer, the only layer that reads `scrub.index`: the indicator line, then (when
 *    [prepareOverlay] is given) the chart's scrub dots. Its cache block reads the selection and, only
 *    while a column is selected, builds the geometry itself from the same inputs as the series layer (no
 *    shared mutable state, so it can't go stale) and (with [prepareOverlay]) reads the morph value too, so
 *    the dots follow the displayed values while a data morph runs.
 *
 * The tooltip is a separate composable that reads `scrub.index`, so a selection change doesn't recompose
 * the scaffold, and no canvas size goes through state. Only a [scrollable] chart subcomposes (to learn its
 * viewport); its content width is capped at [MaxScrollContentPx].
 *
 * Data updates: the intro (reveal / grow-in, `progress`) runs once, on the first data. A later
 * change of [series] tweens every value from the one displayed to the new one (matched by series key,
 * then point index) over [animationDurationMillis], interrupted transitions continuing from where
 * they were. The transition is set up in composition, so the frame that first shows new data already
 * draws the old values. The y domain, ticks and tooltip use the new data at once; [ChartPlotGeometry.values]
 * carries the interpolated values to [preparePlot] and [prepareOverlay]. With [animate] false values snap.
 *
 * Cache invalidation: `drawWithCache` rebuilds on size change and when state read in the cache block
 * changes, and its modifier element is equal only for the same lambda instance. The static and y-axis
 * cache blocks read no state; the series one reads only the transition's morph value, so it rebuilds every
 * frame while a data morph runs; the overlay one also reads `scrub.index`, so it rebuilds when the selected
 * column changes and follows the morph only while one is selected. Otherwise they rebuild only when their
 * captures change. Those captures are
 * plain values, and the Compose compiler (strong skipping, the default) memoizes the lambdas keyed on
 * exactly them. So a change to series,
 * domain / ticks, axis options, theme colours, label style, density, insets, [preparePlot] or [prepareOverlay] yields a
 * new lambda and a rebuild, while unrelated recompositions keep the cache.
 *
 * [scrollState] is owned by the caller so it survives [scrollable] / width changes; it drives the
 * horizontal scroll and the tooltip's visible bounds.
 *
 * [forceZeroBaseline] makes the domain include 0 regardless of [ChartAxisOptions.includeZero]
 * (bars). [stacked] (bars) fits the domain to the stack heights instead of the single values and adds
 * the stack total to the screen-reader summary; [preparePlot] does the stacking itself. Domain and tick computation is remembered on the data (not on the whole [axisOptions], whose
 * formatter lambdas defeat data-class equality), so scrubbing doesn't recompute them every frame.
 */
@Composable
internal fun ChartScaffold(
    series: List<ChartSeries>,
    modifier: Modifier,
    axisOptions: ChartAxisOptions,
    showTooltip: Boolean,
    chartHeight: Dp,
    scrollable: Boolean,
    minColumnWidth: Dp,
    scrollState: ScrollState,
    animate: Boolean,
    animationDurationMillis: Int,
    topInset: Dp,
    forceZeroBaseline: Boolean,
    stacked: Boolean = false,
    prepareOverlay: ((ChartPlotGeometry) -> (DrawScope.(Int) -> Unit))? = null,
    preparePlot: CacheDrawScope.(ChartPlotGeometry) -> (DrawScope.(Float) -> Unit),
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = chartLabelStyle()
    val gridColor = MaterialTheme.styles.border
    val labelColor = MaterialTheme.styles.mutedForeground
    val indicatorColor = MaterialTheme.styles.mutedForeground

    val xLabels = remember(series) { series.firstOrNull()?.points?.map { it.x } ?: emptyList() }
    val columnCount = xLabels.size

    val includeZero = axisOptions.includeZero || forceZeroBaseline
    val axis = remember(series, axisOptions.yDomain, axisOptions.yTickCount, includeZero, stacked) {
        valueAxis(series, stacked, axisOptions.yDomain, axisOptions.yTickCount, includeZero)
    }
    val domain = axis.domain
    val ticks = axis.ticks
    val yTickFormatter = remember(axisOptions.yLabelFormatter, ticks) { tickLabelFormatter(axisOptions.yLabelFormatter, ticks) }

    val density = LocalDensity.current
    val insets = AxisInsetsDp()
    val yAxisWidthDp = if (axisOptions.showY) insets.left else 0.dp
    val bottomInsetPx = with(density) { (if (axisOptions.showX) insets.bottom else 0.dp).toPx() }
    val labelHeightPx = remember(textMeasurer, labelStyle, density) {
        textMeasurer.measure("0", labelStyle).size.height
    }
    // The top y label is centred on the top tick, so it needs half its (font-scaled) height.
    val topPx = with(density) { topInset.toPx() }
        .let { if (axisOptions.showY) max(it, labelHeightPx / 2f) else it }
    val plotInsets = PlotInsets(0f, topPx, bottomInsetPx)

    val animation = rememberChartAnimation(series, animate, animationDurationMillis)
    val progress = animation.progress
    val transition = animation.transition

    val scrub = rememberChartScrubState()
    // A selection can outlive its column (data shrank) or its tooltip (showTooltip turned off).
    SideEffect {
        val idx = scrub.index
        if (idx != null && (!showTooltip || idx >= columnCount)) scrub.index = null
    }
    val showXLabels = axisOptions.showX
    val showHorizontalGrid = axisOptions.showHorizontalGrid
    val showVerticalGrid = axisOptions.showVerticalGrid
    val xLabelFormatter = axisOptions.xLabelFormatter
    // Outside the draw cache, so a resize doesn't measure them again.
    val measuredXLabels = remember(xLabels, showXLabels, xLabelFormatter, textMeasurer, labelStyle, density) {
        if (showXLabels) xLabels.map { textMeasurer.measure(xLabelFormatter(it), labelStyle) } else emptyList()
    }

    val a11yLabel = remember(series, axisOptions.valueFormatter, stacked) {
        chartSemanticsLabel(series, axisOptions.valueFormatter, stacked)
    }

    // Shared by the scrolling and the fixed container; [viewportPx] is null unless the plot really scrolls.
    val plotContent: @Composable (Modifier, Float?) -> Unit = { contentModifier, viewportPx ->
        // Sits on the content box, so pointer positions are already content coordinates when scrolled.
        val gestureMod = if (showTooltip && columnCount > 0) {
            Modifier.chartGestures(
                columnCount = columnCount,
                scrolls = viewportPx != null,
                selected = { scrub.index },
            ) { idx -> scrub.index = idx }
        } else Modifier

        Box(modifier = contentModifier.then(gestureMod)) {
            // Static layer: graphicsLayer gives it its own render layer, so draw invalidations of the
            // dynamic layer below don't re-record or replay the grid and x labels.
            Spacer(
                modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                    val plotRect = computePlotRect(size, plotInsets)
                    val draw = prepareAxesAndGrid(
                        plotRect = plotRect,
                        columnCount = columnCount,
                        measuredLabels = measuredXLabels,
                        yTicks = ticks,
                        domain = domain,
                        showHorizontalGrid = showHorizontalGrid,
                        showVerticalGrid = showVerticalGrid,
                        gridColor = gridColor,
                        labelColor = labelColor,
                    )
                    onDrawBehind(draw)
                },
            )

            // Series layer: geometry is prepared in the cache block; only the returned lambda runs
            // per frame and it reads only progress, never scrub.index. Its own graphicsLayer
            // confines the per-frame re-record to this layer.
            Spacer(
                modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                    // morph.value is read here (cache block) so the geometry rebuilds each frame only while morphing.
                    val geo = plotGeometryOrNull(size, plotInsets, domain, columnCount, series, transition.current())
                    val seriesDraw = geo?.let { preparePlot(it) }
                    onDrawBehind {
                        seriesDraw?.invoke(this, progress.value)
                    }
                },
            )

            // Scrub overlay layer, above the series, so a scrub frame never re-records bars / paths.
            Spacer(
                modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                    // Read here, not in the draw block: nothing is interpolated while nothing is selected.
                    val index = scrub.index?.takeIf { it < columnCount }
                        ?: return@drawWithCache onDrawBehind {}
                    // Displayed values (and the per-frame rebuild while morphing) only matter to the dots.
                    val values = if (prepareOverlay != null) transition.current() else emptyList()
                    val geo = plotGeometryOrNull(size, plotInsets, domain, columnCount, series, values)
                        ?: return@drawWithCache onDrawBehind {}
                    val drawIndicator = prepareScrubIndicator(geo.plotRect, columnCount, indicatorColor)
                    val drawOverlay = prepareOverlay?.invoke(geo)
                    onDrawBehind {
                        drawIndicator(index)
                        drawOverlay?.invoke(this, index)
                    }
                },
            )

            // Inside the content box, so placement works in content coordinates; the bounds lambda
            // (read at layout time only) gives the visible part of it.
            if (showTooltip) {
                ScaffoldTooltip(scrub, series, xLabels, axisOptions.valueFormatter, animate, scrollState, viewportPx)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = a11yLabel }
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
            if (axisOptions.showY) {
                Spacer(
                    modifier = Modifier.width(yAxisWidthDp).fillMaxHeight().graphicsLayer().drawWithCache {
                        val draw = prepareYAxis(
                            yAxisRect = computePlotRect(size, plotInsets),
                            yTicks = ticks,
                            domain = domain,
                            yLabelFormatter = yTickFormatter,
                            textMeasurer = textMeasurer,
                            labelStyle = labelStyle,
                            labelColor = labelColor,
                        )
                        onDrawBehind(draw)
                    },
                )
            }

            if (scrollable) {
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val viewportDp = maxWidth
                    val contentWidthDp = scrollContentWidth(
                        columnCount = columnCount,
                        minColumnWidth = minColumnWidth,
                        viewport = viewportDp,
                        max = with(density) { MaxScrollContentPx.toDp() },
                    )
                    val needsScroll = contentWidthDp > viewportDp

                    val scrollMod = if (needsScroll) {
                        Modifier.horizontalScroll(scrollState)
                    } else Modifier

                    Box(modifier = Modifier.fillMaxSize().then(scrollMod)) {
                        plotContent(
                            Modifier.width(contentWidthDp).fillMaxHeight(),
                            if (needsScroll) with(density) { viewportDp.toPx() } else null,
                        )
                    }
                }
            } else {
                // Nothing to measure the viewport for, so no subcomposition.
                plotContent(Modifier.weight(1f).fillMaxHeight(), null)
            }
        }
    }
}

/** The tooltip of the selected column. Its own composable, so only it recomposes when the selection moves. */
@Composable
private fun ScaffoldTooltip(
    scrub: ChartScrubState,
    series: List<ChartSeries>,
    xLabels: List<String>,
    format: (Float) -> String,
    animate: Boolean,
    scrollState: ScrollState,
    viewportPx: Float?,
) {
    val activeIdx = scrub.index?.takeIf { it in xLabels.indices } ?: return
    val gapPx = with(LocalDensity.current) { 8.dp.toPx() }
    ChartTooltip(
        title = xLabels[activeIdx],
        entries = tooltipEntries(series, activeIdx, format),
        modifier = Modifier.chartTooltipPlacement(
            anchorX = { contentWidth -> contentWidth / xLabels.size * (activeIdx + 0.5f) },
            gapPx = gapPx,
            topPx = gapPx,
            animate = animate,
            bounds = { contentWidth ->
                if (viewportPx != null) {
                    val left = scrollState.value.toFloat()
                    left..(left + viewportPx)
                } else 0f..contentWidth
            },
        ),
    )
}

/**
 * Widest scrollable content, in px: `Constraints` throws from 262,143 px up (for a height under 8,191 px),
 * which thousands of columns reach.
 */
private const val MaxScrollContentPx = 262_000

/**
 * Width of a scrollable plot: [minColumnWidth] per column, capped at [max], and never narrower than the
 * [viewport].
 */
internal fun scrollContentWidth(columnCount: Int, minColumnWidth: Dp, viewport: Dp, max: Dp): Dp =
    maxOf(minOf(minColumnWidth * columnCount, max), viewport)

/**
 * Y-axis tick formatter for [formatter] on an axis with [ticks]: the default one gets step-aware tick
 * labels ([formatTick]); a custom one is used unchanged.
 */
internal fun tickLabelFormatter(formatter: (Float) -> String, ticks: List<Float>): (Float) -> String =
    if (formatter === DefaultYLabelFormatter && ticks.size >= 2) {
        val step = (ticks[1] - ticks[0]).toDouble()
        val tickLabel: (Float) -> String = { formatTick(it, step) }
        tickLabel
    } else formatter

/** One tooltip row per series that has a point at [index], values through [format]. */
internal fun tooltipEntries(series: List<ChartSeries>, index: Int, format: (Float) -> String): List<TooltipEntry> =
    series.mapNotNull { s ->
        val p = s.points.getOrNull(index) ?: return@mapNotNull null
        TooltipEntry(s.label, format(p.y), s.color)
    }

/**
 * Left edge for a tooltip of [tooltipWidth] next to a scrub line at [anchorX], within
 * [boundsLeft]..[boundsRight] (all in the same coordinate space). Prefers the right of the line
 * (after [gapPx]), goes to the left when the right side would overflow, and is clamped into the
 * bounds when neither side fits (a tooltip wider than the bounds pins to [boundsLeft]).
 */
internal fun tooltipX(
    anchorX: Float,
    tooltipWidth: Float,
    gapPx: Float,
    boundsLeft: Float,
    boundsRight: Float,
): Float {
    val maxX = boundsRight - tooltipWidth
    val x = if (anchorX + gapPx <= maxX) anchorX + gapPx else anchorX - gapPx - tooltipWidth
    return x.coerceIn(boundsLeft, max(boundsLeft, maxX))
}

/**
 * Animated x of one tooltip. [target] and [anchor] are written at layout time and only observed by
 * [snapshotFlow]; [appliedAnchor] is the anchor the animation last followed.
 */
private class TooltipPlacementState {
    var target by mutableFloatStateOf(Float.NaN)
    var anchor = Float.NaN
    var appliedAnchor = Float.NaN
    var primed = false
    val x = Animatable(0f)
}

/**
 * Places a [ChartTooltip] by its measured width via [tooltipX], clamped to [bounds] (the visible
 * range in the parent's coordinates, e.g. the scroll viewport), [topPx] below the top. [anchorX] and
 * [bounds] get the parent's width (the incoming max width) at layout time, so the parent must have a fixed one.
 *
 * The final x is animated (not the anchor), so a side flip glides instead of jumping. Only a column
 * change ([anchorX]'s result differs) animates; the first placement and a target that moved with the same
 * anchor (scroll bounds or width changed) snap, so scrolling never makes it drift. The animated x and everything [bounds] reads are read only in the layout
 * lambda, so frames of the animation or of a scroll relayout this node and never recompose. The
 * animated value is re-clamped to [bounds] at placement, so it can never clip, even mid-scroll.
 */
@Composable
internal fun Modifier.chartTooltipPlacement(
    anchorX: (width: Float) -> Float,
    gapPx: Float,
    topPx: Float,
    animate: Boolean,
    bounds: (width: Float) -> ClosedFloatingPointRange<Float>,
): Modifier {
    val state = remember { TooltipPlacementState() }
    LaunchedEffect(state, animate) {
        snapshotFlow { state.target }.filter { !it.isNaN() }.collectLatest { target ->
            val anchor = state.anchor
            if (animate && state.primed && anchor != state.appliedAnchor) {
                state.appliedAnchor = anchor
                state.x.animateTo(target, spring(visibilityThreshold = 0.5f))
            } else {
                state.appliedAnchor = anchor
                state.x.snapTo(target)
                state.primed = true
            }
        }
    }
    return layout { measurable, constraints ->
        val parentWidth = constraints.maxWidth.toFloat()
        val range = bounds(parentWidth)
        val anchor = anchorX(parentWidth)
        // Cap at the visible width so a tooltip wider than the viewport wraps instead of clipping.
        val maxWidth = min(constraints.maxWidth.toFloat(), range.endInclusive - range.start).toInt().coerceAtLeast(0)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxWidth, minHeight = 0))
        val width = placeable.width.toFloat()
        val target = tooltipX(anchor, width, gapPx, range.start, range.endInclusive)
        state.anchor = anchor
        state.target = target
        // Until the first snap the animated x is stale, so the first frame uses the target directly.
        val x = if (state.primed) {
            state.x.value.coerceIn(range.start, max(range.start, range.endInclusive - width))
        } else target
        val top = topPx.roundToInt()
        layout(constraints.maxWidth, placeable.height + top) {
            placeable.place(x.roundToInt(), top)
        }
    }
}

/**
 * Tooltip card showing values for the active scrub column. Caller positions it.
 */
@Composable
internal fun ChartTooltip(
    title: String,
    entries: List<TooltipEntry>,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .wrapContentSize()
            .background(
                color = MaterialTheme.styles.popover,
                shape = RoundedCornerShape(MaterialTheme.radius.md),
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.styles.border,
                shape = RoundedCornerShape(MaterialTheme.radius.md),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        androidx.compose.foundation.layout.Column(
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.styles.popoverForeground,
            )
            entries.forEach { entry ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(color = entry.color, shape = CircleShape),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.styles.mutedForeground,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = entry.value,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.styles.popoverForeground,
                    )
                }
            }
        }
    }
}

@Immutable
internal data class TooltipEntry(val label: String, val value: String, val color: Color)

/** Standard label style for axis ticks. Kept centralised for consistency. */
@Composable
internal fun chartLabelStyle(): TextStyle = MaterialTheme.typography.labelSmall.copy(
    color = MaterialTheme.styles.mutedForeground,
    fontSize = 11.sp,
    textAlign = TextAlign.Center,
)

/** Default insets reserved for axis labels (in pixels). */
internal data class AxisInsetsDp(val left: Dp = 36.dp, val bottom: Dp = 22.dp)

/** Baseline top inset; [ChartScaffold] raises it to half the measured y-label height when needed. */
internal val ChartBaseTopInset = 8.dp

/** Radius of the scrub dot drawn by line and area charts (a 1.5px ring is added outside it). */
internal val ChartDotRadius = 3.dp

/** Top inset keeping a max-valued line's stroke and scrub dot (plus ring) on canvas. */
internal fun lineChartTopInset(strokeWidth: Dp): Dp =
    maxOf(ChartBaseTopInset, strokeWidth / 2 + ChartDotRadius + 2.dp) // 2.dp > 1.5px ring
