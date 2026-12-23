package com.komoui.components.charts

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles

/**
 * Area chart supporting one or more series. Each series renders as a stroked
 * line over a filled area down to the baseline.
 *
 * When [gradientFill] is true the fill is a vertical gradient from the series
 * color (alpha 0.4 at top) to transparent at the baseline. When false a flat
 * fill at [fillAlpha] is used.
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
 * Lines reveal left to right on first composition when [animate] is true; later changes of
 * [series] animate each point from its old value to the new one.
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
fun AreaChart(
    series: List<AreaSeries>,
    modifier: Modifier = Modifier,
    axisOptions: ChartAxisOptions = ChartAxisOptions(),
    showTooltip: Boolean = true,
    showLegend: Boolean = false,
    strokeWidth: Dp = 2.dp,
    smooth: Boolean = true,
    gradientFill: Boolean = true,
    fillAlpha: Float = 0.25f,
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
            // 0 clamped into the domain: the plot edge nearest to 0 when the domain excludes it.
            val zero = 0f.coerceIn(geo.domain.start, geo.domain.endInclusive)
            val baselineY = geo.yFor(zero)
            // Gradient runs from the far edge toward the baseline (baseline at the domain top -> start at the bottom).
            val gradientStartY = if (zero >= geo.domain.endInclusive) plotRect.bottom else plotRect.top

            val layers = geo.series.indices.mapNotNull { i ->
                val s = geo.series[i]
                val raw = geo.positions(geo.values[i])
                val points = decimateForPlot(raw, plotRect.width)
                if (points.isEmpty()) return@mapNotNull null

                val linePath = buildLinePath(points, smooth)
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, baselineY)
                    lineTo(points.first().x, baselineY)
                    close()
                }
                val brush = if (gradientFill) {
                    Brush.verticalGradient(
                        colors = listOf(s.color.copy(alpha = 0.40f), s.color.copy(alpha = 0.0f)),
                        startY = gradientStartY,
                        endY = baselineY,
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(s.color.copy(alpha = fillAlpha), s.color.copy(alpha = fillAlpha)),
                    )
                }
                AreaLayer(linePath, areaPath, brush, s.color, pointMarkerPositions(raw, showPoints, geo.slotWidth, dotPx))
            }

            val draw: DrawScope.(Float) -> Unit = { progress ->
                val clipRight = plotRect.left + plotRect.width * progress
                clipRect(left = 0f, top = 0f, right = clipRight, bottom = size.height) {
                    for (i in layers.indices) {
                        val layer = layers[i]
                        drawPath(path = layer.area, brush = layer.brush)
                        drawPath(path = layer.line, color = layer.color, style = stroke)
                        drawPointMarkers(layer.markers, layer.color, dotPx, dotInnerColor)
                    }
                }
            }
            draw
        }
    }
}

/** Geometry for one series, built once per size / data change and replayed every frame. */
private class AreaLayer(
    val line: Path,
    val area: Path,
    val brush: Brush,
    val color: Color,
    val markers: List<Offset>,
)
