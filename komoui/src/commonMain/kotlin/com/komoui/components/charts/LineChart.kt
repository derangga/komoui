package com.komoui.components.charts

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sign

/**
 * Line chart supporting one or more series.
 *
 * When [smooth] is true points are connected with monotone cubic Bézier
 * segments, so the curve never overshoots the data range. When false,
 * straight line segments are drawn between points.
 *
 * When [scrollable] is true the plot area scrolls horizontally and each
 * x-category is given at least [minColumnWidth] of space. The y-axis labels
 * stay pinned on the left. The content is capped at 262,000 px (Compose's layout limit), so with thousands of
 * categories columns get narrower than [minColumnWidth]. Tooltips work in this mode too: tap a column, or long-press and drag to scrub
 * (a plain drag scrolls).
 *
 * [scrollState] is used only when [scrollable] is true and the content is wider than the viewport.
 * Pass your own to control scrolling, e.g. to start at the latest point:
 * `LaunchedEffect(state) { snapshotFlow { state.maxValue }.first { it in 1 until Int.MAX_VALUE }.let { state.scrollTo(it) } }`
 * (`maxValue` is `Int.MAX_VALUE` until the first layout).
 *
 * Lines animate from left to right on first composition when [animate] is
 * true; later changes of [series] animate each point from its old value to the new one. When [showTooltip] is true, tap a column to pin its tooltip (tap
 * again to clear), or drag horizontally to scrub (whenever the chart isn't actually scrolling; otherwise long-press first).
 *
 * When [showPoints] is true a ring marker (same style as the scrub dot) is drawn on every data point,
 * revealed together with the line. Markers are skipped when a column is narrower than a marker (dense series).
 *
 * When [showLegend] is true a [ChartLegend] is placed at [legendPosition]. With [legendToggleable] its items
 * are clickable and hide / show their series: a hidden series is left out of the plot, the y domain, the
 * tooltip and the screen-reader summary, and the last visible series cannot be hidden. The hidden set is
 * remembered across recompositions.
 */
@Composable
fun LineChart(
    series: List<LineSeries>,
    modifier: Modifier = Modifier,
    axisOptions: ChartAxisOptions = ChartAxisOptions(),
    showTooltip: Boolean = true,
    showLegend: Boolean = false,
    strokeWidth: Dp = 2.dp,
    smooth: Boolean = true,
    showPoints: Boolean = false,
    animate: Boolean = true,
    chartHeight: Dp = 220.dp,
    scrollable: Boolean = false,
    minColumnWidth: Dp = 56.dp,
    legendPosition: ChartLegendPosition = ChartLegendPosition.Bottom,
    legendToggleable: Boolean = false,
    scrollState: ScrollState = rememberScrollState(),
) {
    val visibility = rememberVisibleSeries(series, legendToggleable)
    val density = LocalDensity.current
    val strokePx = with(density) { strokeWidth.toPx() }
    val dotPx = with(density) { ChartDotRadius.toPx() }
    val dotInnerColor = MaterialTheme.styles.popover
    val overlay = remember(dotPx, dotInnerColor) { scrubDotsOverlay(dotPx, dotInnerColor) }

    ChartWithLegend(series, visibility, showLegend, legendPosition, modifier) { chartModifier ->
        ChartScaffold(
            series = visibility.shown,
            modifier = chartModifier,
            axisOptions = axisOptions,
            showTooltip = showTooltip,
            chartHeight = chartHeight,
            scrollable = scrollable,
            minColumnWidth = minColumnWidth,
            scrollState = scrollState,
            animate = animate,
            animationDurationMillis = 800,
            topInset = lineChartTopInset(strokeWidth),
            forceZeroBaseline = false,
            prepareOverlay = overlay,
        ) { geo ->
            val plotRect = geo.plotRect
            val stroke = Stroke(width = strokePx)
            val markers = ArrayList<List<Offset>>(geo.series.size)
            val paths = geo.values.map { values ->
                val raw = geo.positions(values)
                markers.add(pointMarkerPositions(raw, showPoints, geo.slotWidth, dotPx))
                buildLinePath(decimateForPlot(raw, plotRect.width), smooth)
            }

            val draw: DrawScope.(Float) -> Unit = { progress ->
                val clipRight = plotRect.left + plotRect.width * progress
                clipRect(left = 0f, top = 0f, right = clipRight, bottom = size.height) {
                    for (i in paths.indices) drawPath(path = paths[i], color = geo.series[i].color, style = stroke)
                    for (i in markers.indices) drawPointMarkers(markers[i], geo.series[i].color, dotPx, dotInnerColor)
                }
            }
            draw
        }
    }
}

/** Ring width added outside a point marker's [ChartDotRadius], same as [drawScrubDots]. */
private const val MARKER_RING_PX = 1.5f

/**
 * The positions to draw point markers at: [raw] (full-resolution, not decimated) when [show] is set and a
 * column is at least a marker wide, otherwise empty. Dense series therefore get no markers.
 */
internal fun pointMarkerPositions(raw: List<Offset>, show: Boolean, slotWidth: Float, dotPx: Float): List<Offset> =
    if (show && slotWidth >= 2f * (dotPx + MARKER_RING_PX)) raw else emptyList()

/** Draws a ring marker (series-coloured ring, [innerColor] fill, as in [drawScrubDots]) at each of [positions]. Shared by line and area charts. */
internal fun DrawScope.drawPointMarkers(positions: List<Offset>, color: Color, dotPx: Float, innerColor: Color) {
    for (p in positions) {
        drawCircle(color = color, radius = dotPx + MARKER_RING_PX, center = p)
        drawCircle(color = innerColor, radius = dotPx, center = p)
    }
}

/** Pixel width of one decimation bucket; a series denser than one point per bucket is decimated. */
private const val DECIMATION_BUCKET_PX = 2f

/**
 * [points] reduced with [decimateMinMax] when there are more of them than [DECIMATION_BUCKET_PX]-wide
 * buckets in [plotWidth]; otherwise [points] itself. Only for building the drawn path: scrub dots and
 * the tooltip use the full-resolution values.
 */
internal fun decimateForPlot(points: List<Offset>, plotWidth: Float): List<Offset> =
    if (points.size > plotWidth / DECIMATION_BUCKET_PX) decimateMinMax(points, DECIMATION_BUCKET_PX) else points

/**
 * Min/max bucketing for dense lines. [points] (ascending x) are grouped into buckets [bucketWidthPx]
 * wide, measured from the first point; each bucket keeps its first, lowest-y, highest-y and last
 * points, in index order and without duplicates (at most 4 per bucket). Peaks and troughs survive
 * where plain striding would drop them. Fewer than 3 points, or a non-positive width, return [points].
 */
internal fun decimateMinMax(points: List<Offset>, bucketWidthPx: Float): List<Offset> {
    if (points.size <= 2 || !(bucketWidthPx > 0f)) return points
    val x0 = points[0].x
    fun bucketOf(i: Int) = floor((points[i].x - x0) / bucketWidthPx)
    val out = ArrayList<Offset>()
    var start = 0
    while (start < points.size) {
        val bucket = bucketOf(start)
        var end = start + 1
        while (end < points.size && bucketOf(end) == bucket) end++
        var lo = start
        var hi = start
        for (i in start + 1 until end) {
            if (points[i].y < points[lo].y) lo = i
            if (points[i].y > points[hi].y) hi = i
        }
        val keep = intArrayOf(start, lo, hi, end - 1).apply { sort() }
        for (k in keep.indices) if (k == 0 || keep[k] != keep[k - 1]) out.add(points[keep[k]])
        start = end
    }
    return out
}

/**
 * Builds a Path through [points]. When [smooth] is true uses monotone cubic
 * Bézier segments (Steffen tangents) so the curve never overshoots the data;
 * otherwise uses straight segments.
 */
internal fun buildLinePath(points: List<Offset>, smooth: Boolean): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    if (points.size == 1) return path

    if (!smooth) {
        for (i in 1 until points.size) {
            path.lineTo(points[i].x, points[i].y)
        }
        return path
    }

    forEachMonotoneSegment(points) { i, c1x, c1y, c2x, c2y ->
        val end = points[i + 1]
        path.cubicTo(c1x, c1y, c2x, c2y, end.x, end.y)
    }
    return path
}

/**
 * Bézier control points `(c1, c2)` for each segment of [points] (size - 1 pairs),
 * using Steffen's monotone tangents. Each control point's y lies between the
 * segment's endpoint ys, flat neighbours give flat segments and local extrema
 * get a zero slope. Uses per-segment dx, so x spacing may be non-uniform.
 */
internal fun monotoneControlPoints(points: List<Offset>): List<Pair<Offset, Offset>> {
    val out = ArrayList<Pair<Offset, Offset>>()
    forEachMonotoneSegment(points) { _, c1x, c1y, c2x, c2y -> out.add(Offset(c1x, c1y) to Offset(c2x, c2y)) }
    return out
}

/** The maths behind [monotoneControlPoints], handing each segment's control points to [emit] unboxed. */
private inline fun forEachMonotoneSegment(
    points: List<Offset>,
    emit: (segment: Int, c1x: Float, c1y: Float, c2x: Float, c2y: Float) -> Unit,
) {
    val n = points.size
    if (n < 2) return

    val h = FloatArray(n - 1) { points[it + 1].x - points[it].x }
    val s = FloatArray(n - 1) { if (h[it] > 0f) (points[it + 1].y - points[it].y) / h[it] else 0f }

    val m = FloatArray(n)
    m[0] = s[0]
    m[n - 1] = s[n - 2]
    for (i in 1 until n - 1) {
        val span = h[i - 1] + h[i]
        val p = if (span > 0f) (s[i - 1] * h[i] + s[i] * h[i - 1]) / span else 0f
        m[i] = (sign(s[i - 1]) + sign(s[i])) * minOf(abs(s[i - 1]), abs(s[i]), 0.5f * abs(p))
    }

    for (i in 0 until n - 1) {
        val a = points[i]
        val b = points[i + 1]
        emit(i, a.x + h[i] / 3f, a.y + m[i] * h[i] / 3f, b.x - h[i] / 3f, b.y - m[i + 1] * h[i] / 3f)
    }
}
