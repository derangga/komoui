package com.komoui.components.charts

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle

/** Fraction of a bar's slot share left empty on each side between neighbouring grouped bars (0.08 + 0.84 + 0.08). */
private const val GROUPED_BAR_PADDING = 0.08f

/**
 * One segment of a stacked bar, in data units along the value axis.
 *
 * @property seriesIndex Index into the series list the stack was built from.
 * @property start Value the segment starts at (the stack height so far on its side of zero).
 * @property end Value the segment ends at; `end >= start` for a positive value, `end < start` for a negative one.
 * @property outer True for the outermost segment of its sign (last non-zero positive / negative one), the
 *   only one that gets rounded corners.
 */
@Immutable
internal data class StackSegment(val seriesIndex: Int, val start: Float, val end: Float, val outer: Boolean)

/** The stack of one category: its [segments] plus the heights of the positive and negative halves. */
@Immutable
internal data class StackedColumn(
    val segments: List<StackSegment>,
    val positiveTotal: Float,
    val negativeTotal: Float,
) {
    /** Net sum of all values of the category. */
    val total: Float get() = positiveTotal + negativeTotal
}

/** Number of categories a chart draws: the first series' point count (later points are not drawn). */
internal fun columnCountOf(series: List<ChartSeries>): Int = series.firstOrNull()?.points?.size ?: 0

/**
 * Stack of category [column]: segments in series order. Positive values stack up from zero and negative
 * values stack down from zero, each on its own running total, so mixed signs never cancel out. A series
 * without a point there, or with a zero / non-finite value, gets a zero-length segment (or none when
 * missing) that is never [StackSegment.outer]. [values] (see [seriesValues]) replaces the data's y values.
 */
internal fun stackedSegments(series: List<ChartSeries>, column: Int, values: List<FloatArray>? = null): StackedColumn {
    var pos = 0f
    var neg = 0f
    var lastPos = -1
    var lastNeg = -1
    val segments = ArrayList<StackSegment>(series.size)
    series.forEachIndexed { si, s ->
        val y = (if (values == null) s.points.getOrNull(column)?.y else values[si].getOrNull(column))
            ?: return@forEachIndexed
        when {
            !y.isFinite() || y == 0f -> segments.add(StackSegment(si, pos, pos, false))
            y > 0f -> {
                lastPos = segments.size
                segments.add(StackSegment(si, pos, pos + y, false))
                pos += y
            }
            else -> {
                lastNeg = segments.size
                segments.add(StackSegment(si, neg, neg + y, false))
                neg += y
            }
        }
    }
    if (lastPos >= 0) segments[lastPos] = segments[lastPos].copy(outer = true)
    if (lastNeg >= 0) segments[lastNeg] = segments[lastNeg].copy(outer = true)
    return StackedColumn(segments, pos, neg)
}

/**
 * Values the y domain of a stacked chart is fitted to: for each of the [columnCount] categories the
 * negative and the positive stack height. Feed the min and max to [niceAxis].
 */
internal fun stackedDomainValues(series: List<ChartSeries>, columnCount: Int): List<Float> =
    (0 until columnCount).flatMap { c ->
        val col = stackedSegments(series, c)
        listOf(col.negativeTotal, col.positiveTotal)
    }

/**
 * Value axis (domain + ticks) of a bar chart via [niceAxis]. Grouped bars use every value; [stacked] bars
 * use the stack heights ([stackedDomainValues]), so the tallest stack fits.
 */
internal fun valueAxis(
    series: List<ChartSeries>,
    stacked: Boolean,
    override: ClosedFloatingPointRange<Float>?,
    tickCount: Int,
    includeZero: Boolean,
): NiceAxis {
    val values = if (stacked) {
        stackedDomainValues(series, columnCountOf(series))
    } else {
        series.flatMap { s -> s.points.map { it.y } }
    }
    return niceAxis(values.minOrNull() ?: 0f, values.maxOrNull() ?: 0f, tickCount, override, includeZero)
}

/** Net total of each of the [columnCount] categories (sum of all series' values), for stacked value labels. */
internal fun columnTotals(series: List<ChartSeries>, columnCount: Int): List<Float> =
    List(columnCount) { stackedSegments(series, it).total }

/**
 * One bar (or stacked segment) in canvas pixels, orientation-agnostic: [cross] / [thickness] are along the
 * category axis (x for vertical bars, y for horizontal), [start] / [end] along the value axis (y for
 * vertical bars, x for horizontal). [start] is the end at the baseline (or the inner end of a stacked segment).
 *
 * @property positive True when the value is positive (the bar points away from the baseline in the positive direction).
 * @property roundEnd Whether the [end] gets rounded corners.
 */
@Immutable
internal class BarSpec(
    val seriesIndex: Int,
    val cross: Float,
    val thickness: Float,
    val start: Float,
    val end: Float,
    val color: Color,
    val positive: Boolean,
    val roundEnd: Boolean,
)

/**
 * Bars of one category slot, which spans [slotSize] pixels from [slotStart] on the category axis;
 * [valueToPx] maps a data value to a canvas coordinate on the value axis. The bars fill
 * [widthFraction] of the slot, centred.
 *
 * Grouped: one bar per series that has a point in [column], side by side in series order, from the
 * zero baseline to the value, all rounded at their [BarSpec.end]. [stacked]: one segment per series on the
 * full bar thickness, see [stackedSegments]; only the outermost segment of each sign is rounded.
 * [values] (see [seriesValues]) replaces the data's y values.
 */
internal fun barSpecsForSlot(
    series: List<ChartSeries>,
    column: Int,
    stacked: Boolean,
    slotStart: Float,
    slotSize: Float,
    widthFraction: Float,
    values: List<FloatArray>? = null,
    valueToPx: (Float) -> Float,
): List<BarSpec> {
    val groupSize = slotSize * widthFraction
    val groupStart = slotStart + (slotSize - groupSize) / 2f
    if (stacked) {
        return stackedSegments(series, column, values).segments.map { seg ->
            BarSpec(
                seriesIndex = seg.seriesIndex,
                cross = groupStart,
                thickness = groupSize,
                start = valueToPx(seg.start),
                end = valueToPx(seg.end),
                color = series[seg.seriesIndex].color,
                positive = seg.end >= seg.start,
                roundEnd = seg.outer,
            )
        }
    }
    val barSize = groupSize / series.size
    val baseline = valueToPx(0f)
    return series.mapIndexedNotNull { si, s ->
        val value = (if (values == null) s.points.getOrNull(column)?.y else values[si].getOrNull(column))
            ?: return@mapIndexedNotNull null
        BarSpec(
            seriesIndex = si,
            cross = groupStart + si * barSize + barSize * GROUPED_BAR_PADDING,
            thickness = barSize * (1f - 2f * GROUPED_BAR_PADDING),
            start = baseline,
            end = valueToPx(value),
            color = s.color,
            positive = value >= 0f,
            roundEnd = true,
        )
    }
}

/**
 * Measures the value labels of a bar chart's target [series], formatted with [format]: one list per series
 * (one label per point), or, when [stacked], a single list with the net total of each category. Call under
 * `remember` (text measuring is expensive).
 */
internal fun measureValueLabels(
    series: List<ChartSeries>,
    stacked: Boolean,
    format: (Float) -> String,
    textMeasurer: TextMeasurer,
    style: TextStyle,
): List<List<TextLayoutResult>> =
    if (stacked) {
        listOf(columnTotals(series, columnCountOf(series)).map { textMeasurer.measure(format(it), style) })
    } else {
        series.map { s -> s.points.map { textMeasurer.measure(format(it.y), style) } }
    }

/** Gap in pixels between a bar's end and its value label. */
internal const val VALUE_LABEL_GAP_PX = 4f

/** A pre-measured value label at a canvas position. */
internal class PlacedLabel(val layout: TextLayoutResult, val left: Float, val top: Float)

/**
 * Plot geometry of the horizontal bar layout, the transpose of [ChartPlotGeometry]: categories are rows
 * (top to bottom), values run left to right. Rebuilt like [ChartPlotGeometry].
 *
 * @property series The chart's data: structure and colors.
 * @property values The y values to draw, see [ChartPlotGeometry.values].
 */
@Immutable
internal class HorizontalPlotGeometry(
    val plotRect: Rect,
    val domain: ClosedFloatingPointRange<Float>,
    val span: Float,
    val rowCount: Int,
    val slotHeight: Float,
    val series: List<ChartSeries>,
    val values: List<FloatArray>,
) {
    /** Canvas x of [value] on the plot's domain (not clamped to the plot). */
    fun xFor(value: Float): Float = plotRect.left + ((value - domain.start) / span) * plotRect.width

    /** Canvas y of the top of row [row]. */
    fun rowTop(row: Int): Float = plotRect.top + slotHeight * row

    /** Canvas y of the vertical centre of row [row]. */
    fun rowCenter(row: Int): Float = rowTop(row) + slotHeight / 2f
}

/** Plot rectangle of the horizontal layout: [insets] left / top / bottom plus a [right] inset (value labels, last tick). */
internal fun horizontalPlotRect(size: Size, insets: PlotInsets, right: Float): Rect =
    Rect(insets.left, insets.top, size.width - right, size.height - insets.bottom)

/** Horizontal geometry, or null when there is nothing to draw (no rows / series, or a zero-width domain). */
internal fun horizontalGeometryOrNull(
    size: Size,
    insets: PlotInsets,
    right: Float,
    domain: ClosedFloatingPointRange<Float>,
    rowCount: Int,
    series: List<ChartSeries>,
    values: List<FloatArray> = seriesValues(series),
): HorizontalPlotGeometry? {
    val span = domain.endInclusive - domain.start
    if (rowCount <= 0 || series.isEmpty() || span <= 0f) return null
    val plotRect = horizontalPlotRect(size, insets, right)
    return HorizontalPlotGeometry(plotRect, domain, span, rowCount, plotRect.height / rowCount, series, values)
}
