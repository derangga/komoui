package com.komoui.components.charts

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Direction of a [BarChart]'s bars. */
enum class BarOrientation {
    /** Categories along the horizontal axis, bars grow upward (negative values downward). The default. */
    Vertical,

    /** Categories down the vertical axis, bars grow left to right (negative values to the left). */
    Horizontal,
}

/**
 * Bar chart supporting one or more series, grouped side by side or [stacked], vertical or horizontal.
 *
 * Each series in [series] is expected to share the same x-categories with the
 * first series; categories beyond the first series' point list are ignored.
 * When [showValueLabels] is true the y-value is drawn just past each bar's end (see [stacked] for stacks).
 * When [showTooltip] is true, tap a column to pin a tooltip with all series values
 * for it (tap again to clear), or drag along the category axis to scrub through categories
 * (whenever the chart isn't actually scrolling; otherwise long-press first). Tooltips list every
 * visible series' value, also when [stacked].
 *
 * **Stacked** ([stacked] = true): the series of a category stack on top of each other instead of sitting
 * side by side. Positive values stack up from zero and negative values down from zero, each on its own
 * running total, so mixed signs never cancel out. The value axis is fitted to the tallest stack (still
 * via a "nice" axis). Only the outermost segment end of each sign is rounded with [barCornerRadius]. A value
 * label ([showValueLabels]) shows the category's net total (sum of all series) just past the end of the
 * positive stack, not each segment's value. The screen-reader summary adds the latest total.
 *
 * **Horizontal** ([orientation] = [BarOrientation.Horizontal]): categories are rows (first category at the
 * top), values run along the bottom axis. The axis options keep their data meaning: `showX` /
 * `xLabelFormatter` apply to the category labels (left), `showY` / `yLabelFormatter` / `yTickCount` /
 * `yDomain` to the value axis (bottom), `showHorizontalGrid` draws the grid lines at the value ticks (they
 * run vertically) and `showVerticalGrid` the lines through the row centres. The rows share [chartHeight],
 * so give many categories a taller chart. Scrolling is not supported there: [scrollable], [minColumnWidth]
 * and [scrollState] are ignored. Tap a row to pin its tooltip, or long-press and drag to scrub (a plain
 * vertical drag is left to the surrounding scroll container). Category labels wider than 96.dp are ellipsized.
 *
 * When [scrollable] is true (vertical only) the plot area scrolls horizontally and each
 * x-category is given at least [minColumnWidth] of space. The y-axis labels
 * stay pinned on the left. The content is capped at 262,000 px (Compose's layout limit), so with thousands of
 * categories columns get narrower than [minColumnWidth]. Tooltips work in this mode too: tap a column, or long-press and drag to scrub
 * (a plain drag scrolls).
 *
 * [scrollState] is used only when [scrollable] is true, the content is wider than the viewport and the
 * chart is vertical. Pass your own to control scrolling, e.g. to start at the latest point:
 * `LaunchedEffect(state) { snapshotFlow { state.maxValue }.first { it in 1 until Int.MAX_VALUE }.let { state.scrollTo(it) } }`
 * (`maxValue` is `Int.MAX_VALUE` until the first layout).
 *
 * Bars are rounded only at the end away from the baseline (top for positive values, bottom for negative
 * ones; right / left when horizontal) with [barCornerRadius], clamped so short or narrow bars stay well formed.
 * While a column is selected or scrubbed, the other columns are dimmed with a translucent background wash so the active one stands out.
 *
 * Bars always start at a zero baseline: [ChartAxisOptions.includeZero] is ignored by this chart.
 *
 * Bars animate from length 0 to their final length on first composition when
 * [animate] is true; later changes of [series] animate each bar from its old length to the new one.
 *
 * **Legend**: with [showLegend] a [ChartLegend] is placed at [legendPosition]. With [legendToggleable] its
 * items are clickable and hide / show their series: a hidden series is left out of the bars, the value
 * axis, the tooltip and the screen-reader summary. The hidden set is remembered across recompositions.
 * The last visible series cannot be hidden (clicking it does nothing), so the chart is never empty.
 * Without [showLegend] there is nothing to click, so nothing is ever hidden.
 *
 * @param stacked Stack the series of a category instead of grouping them.
 * @param orientation [BarOrientation.Vertical] (default) or [BarOrientation.Horizontal].
 * @param legendPosition Where the legend sits relative to the plot; only used with [showLegend].
 * @param legendToggleable Make the legend clickable to hide / show series; only used with [showLegend].
 */
@Composable
fun BarChart(
    series: List<BarSeries>,
    modifier: Modifier = Modifier,
    axisOptions: ChartAxisOptions = ChartAxisOptions(),
    showTooltip: Boolean = true,
    showLegend: Boolean = false,
    showValueLabels: Boolean = false,
    barCornerRadius: Dp = 4.dp,
    barWidthFraction: Float = 0.7f,
    animate: Boolean = true,
    chartHeight: Dp = 220.dp,
    scrollable: Boolean = false,
    minColumnWidth: Dp = 56.dp,
    stacked: Boolean = false,
    orientation: BarOrientation = BarOrientation.Vertical,
    legendPosition: ChartLegendPosition = ChartLegendPosition.Bottom,
    legendToggleable: Boolean = false,
    scrollState: ScrollState = rememberScrollState(),
) {
    val visibility = rememberVisibleSeries(series, legendToggleable)
    ChartWithLegend(series, visibility, showLegend, legendPosition, modifier) { chartModifier ->
        if (orientation == BarOrientation.Horizontal) {
            HorizontalBarPlot(
                series = visibility.shown,
                modifier = chartModifier,
                axisOptions = axisOptions,
                showTooltip = showTooltip,
                showValueLabels = showValueLabels,
                stacked = stacked,
                barCornerRadius = barCornerRadius,
                barWidthFraction = barWidthFraction,
                animate = animate,
                chartHeight = chartHeight,
            )
        } else {
            VerticalBarPlot(
                series = visibility.shown,
                modifier = chartModifier,
                axisOptions = axisOptions,
                showTooltip = showTooltip,
                showValueLabels = showValueLabels,
                stacked = stacked,
                barCornerRadius = barCornerRadius,
                barWidthFraction = barWidthFraction,
                animate = animate,
                chartHeight = chartHeight,
                scrollable = scrollable,
                minColumnWidth = minColumnWidth,
                scrollState = scrollState,
            )
        }
    }
}

/** The vertical bars of [BarChart] (grouped or stacked) on [ChartScaffold]; [series] is already filtered by the legend. */
@Composable
private fun VerticalBarPlot(
    series: List<BarSeries>,
    modifier: Modifier,
    axisOptions: ChartAxisOptions,
    showTooltip: Boolean,
    showValueLabels: Boolean,
    stacked: Boolean,
    barCornerRadius: Dp,
    barWidthFraction: Float,
    animate: Boolean,
    chartHeight: Dp,
    scrollable: Boolean,
    minColumnWidth: Dp,
    scrollState: ScrollState,
) {
    val density = LocalDensity.current
    val cornerPx = with(density) { barCornerRadius.toPx() }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = chartLabelStyle()
    val labelColor = MaterialTheme.styles.mutedForeground
    val dimColor = MaterialTheme.styles.background.copy(alpha = BAR_DIM_ALPHA)
    // Remembered: a fresh lambda would rebuild the overlay cache.
    val overlay = remember(dimColor) { barHighlightOverlay(dimColor) }

    // One label line plus the 4px gap above the bar, so the tallest bar's label stays on canvas.
    val topInset = remember(textMeasurer, labelStyle, density, showValueLabels) {
        if (showValueLabels) {
            val labelHeightPx = textMeasurer.measure("0", labelStyle).size.height
            // ceil so the px->dp->px round trip never leaves the tallest label's top below 0.
            with(density) { ceil(labelHeightPx + VALUE_LABEL_GAP_PX).toDp() }.coerceAtLeast(ChartBaseTopInset)
        } else ChartBaseTopInset
    }

    // Value labels show the target values (like the tooltip) and are measured once per data change,
    // not on every frame of a data morph. Stacked: one list holding each category's total.
    val valueLabels = remember(series, showValueLabels, stacked, axisOptions.valueFormatter, textMeasurer, labelStyle) {
        if (showValueLabels) measureValueLabels(series, stacked, axisOptions.valueFormatter, textMeasurer, labelStyle) else null
    }

    ChartScaffold(
        series = series,
        modifier = modifier,
        axisOptions = axisOptions,
        showTooltip = showTooltip,
        chartHeight = chartHeight,
        scrollable = scrollable,
        minColumnWidth = minColumnWidth,
        scrollState = scrollState,
        animate = animate,
        animationDurationMillis = 600,
        topInset = topInset,
        forceZeroBaseline = true,
        stacked = stacked,
        prepareOverlay = overlay,
    ) { geo ->
        val plotRect = geo.plotRect
        val baselineY = geo.yFor(0f)
        val barPath = Path() // reused by every bar of every frame

        // Target (fully grown) bars plus value labels, built once per size / data change (per frame while morphing).
        val bars = ArrayList<BarSpec>(geo.columnCount * geo.series.size)
        val labels = ArrayList<PlacedLabel>()
        for (col in 0 until geo.columnCount) {
            val specs = barSpecsForSlot(
                geo.series, col, stacked, plotRect.left + geo.slotWidth * col, geo.slotWidth, barWidthFraction, geo.values,
            ) { geo.yFor(it) }
            bars.addAll(specs)
            if (valueLabels == null) continue
            if (stacked) {
                val label = valueLabels.firstOrNull()?.getOrNull(col) ?: continue
                val top = geo.yFor(stackedSegments(geo.series, col, geo.values).positiveTotal) - label.size.height - VALUE_LABEL_GAP_PX
                labels.add(PlacedLabel(label, plotRect.left + geo.slotWidth * (col + 0.5f) - label.size.width / 2f, top))
            } else {
                for (spec in specs) {
                    val label = valueLabels.getOrNull(spec.seriesIndex)?.getOrNull(col) ?: continue
                    labels.add(
                        PlacedLabel(
                            label,
                            spec.cross + spec.thickness / 2f - label.size.width / 2f,
                            // Label sits above the fully grown bar's top.
                            min(spec.start, spec.end) - label.size.height - VALUE_LABEL_GAP_PX,
                        )
                    )
                }
            }
        }

        val draw: DrawScope.(Float) -> Unit = { growth ->
            for (i in bars.indices) {
                val bar = bars[i]
                val animatedStart = baselineY + (bar.start - baselineY) * growth
                val animatedEnd = baselineY + (bar.end - baselineY) * growth
                val top = min(animatedStart, animatedEnd)
                val bottom = max(animatedStart, animatedEnd)
                if (bottom > top) {
                    // Far end from the baseline: the top of a positive bar, the bottom of a negative one;
                    // inner stacked segments are not rounded.
                    val radii = if (bar.roundEnd) {
                        barCornerRadii(bar.positive, cornerPx, bar.thickness, bottom - top)
                    } else BarCornerRadii(0f, 0f)
                    if (radii.top == 0f && radii.bottom == 0f) {
                        drawRect(bar.color, Offset(bar.cross, top), Size(bar.thickness, bottom - top))
                    } else {
                        val topCorner = CornerRadius(radii.top)
                        val bottomCorner = CornerRadius(radii.bottom)
                        barPath.reset()
                        barPath.addRoundRect(
                            RoundRect(
                                rect = Rect(bar.cross, top, bar.cross + bar.thickness, bottom),
                                topLeft = topCorner,
                                topRight = topCorner,
                                bottomRight = bottomCorner,
                                bottomLeft = bottomCorner,
                            )
                        )
                        drawPath(barPath, bar.color)
                    }
                }
            }
            if (growth >= 1f) {
                for (l in labels) drawText(textLayoutResult = l.layout, color = labelColor, topLeft = Offset(l.left, l.top))
            }
        }
        draw
    }
}

/** Alpha of the background wash dimming the non-active columns while a column is selected. */
internal const val BAR_DIM_ALPHA = 0.55f

/** Corner radii in px of the top and bottom ends of a bar; the end at the baseline has radius 0. */
internal data class BarCornerRadii(val top: Float, val bottom: Float)

/**
 * Rounds only the end of a bar away from the baseline: the top when [towardTop] (positive value), else the
 * bottom. The radius is [radiusPx] clamped to at most half the [barWidth] and at most the [barHeight], and to
 * at least 0, so a short or narrow bar (or one mid-growth) never draws a malformed shape.
 */
internal fun barCornerRadii(towardTop: Boolean, radiusPx: Float, barWidth: Float, barHeight: Float): BarCornerRadii {
    val r = minOf(radiusPx, barWidth / 2f, barHeight).coerceAtLeast(0f)
    return if (towardTop) BarCornerRadii(top = r, bottom = 0f) else BarCornerRadii(top = 0f, bottom = r)
}

/**
 * [ChartScaffold]'s `prepareOverlay` for bar charts: washes [dimColor] over the plot area left and right of the
 * active slot (from the canvas top down to the plot bottom, covering value labels) so the active column stands out. Lives in the overlay layer, so scrubbing never re-records the bars.
 */
private fun barHighlightOverlay(dimColor: Color): (ChartPlotGeometry) -> (DrawScope.(Int) -> Unit) = { geo ->
    val draw: DrawScope.(Int) -> Unit = { index ->
        val plot = geo.plotRect
        val slotLeft = plot.left + geo.slotWidth * index
        val slotRight = slotLeft + geo.slotWidth
        // From the canvas top (not plot.top) so value labels in the top inset are dimmed too; x labels below the plot are not.
        if (slotLeft > plot.left) {
            drawRect(dimColor, Offset(plot.left, 0f), Size(slotLeft - plot.left, plot.bottom))
        }
        if (slotRight < plot.right) {
            drawRect(dimColor, Offset(slotRight, 0f), Size(plot.right - slotRight, plot.bottom))
        }
    }
    draw
}
