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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Gap in pixels between a bar's top and its value label. */
private const val VALUE_LABEL_GAP_PX = 4f

/**
 * Vertical bar chart supporting one or more grouped series.
 *
 * Each series in [series] is expected to share the same x-categories with the
 * first series; categories beyond the first series' point list are ignored.
 * When [showValueLabels] is true the y-value is drawn just above each bar.
 * When [showTooltip] is true, tap a column to pin a tooltip with all series values
 * for it (tap again to clear), or drag horizontally to scrub through categories
 * (whenever the chart isn't actually scrolling; otherwise long-press first).
 *
 * When [scrollable] is true the plot area scrolls horizontally and each
 * x-category is given at least [minColumnWidth] of space. The y-axis labels
 * stay pinned on the left. Tooltips work in this mode too: tap a column, or long-press and drag to scrub
 * (a plain drag scrolls).
 *
 * [scrollState] is used only when [scrollable] is true and the content is wider than the viewport.
 * Pass your own to control scrolling, e.g. to start at the latest point:
 * `LaunchedEffect(state) { snapshotFlow { state.maxValue }.first { it in 1 until Int.MAX_VALUE }.let { state.scrollTo(it) } }`
 * (`maxValue` is `Int.MAX_VALUE` until the first layout).
 *
 * Bars are rounded only at the end away from the baseline (top for positive values, bottom for negative
 * ones) with [barCornerRadius], clamped so short or narrow bars stay well formed. While a column is
 * selected or scrubbed, the other columns are dimmed with a translucent background wash so the active one stands out.
 *
 * Bars always start at a zero baseline: [ChartAxisOptions.includeZero] is ignored by this chart.
 *
 * Bars animate from height 0 to their final height on first composition when
 * [animate] is true; later changes of [series] animate each bar from its old height to the new one.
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
    scrollState: ScrollState = rememberScrollState(),
) {
    val density = LocalDensity.current
    val cornerPx = with(density) { barCornerRadius.toPx() }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = chartLabelStyle()
    val labelColor = MaterialTheme.styles.mutedForeground
    val dimColor = MaterialTheme.styles.background.copy(alpha = BAR_DIM_ALPHA)
    // Remembered: ChartScaffold recomposes per scrub frame, a fresh lambda would rebuild the overlay cache each time.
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
    // not on every frame of a data morph.
    val valueLabels = remember(series, showValueLabels, axisOptions.yLabelFormatter, textMeasurer, labelStyle) {
        if (showValueLabels) {
            series.map { s -> s.points.map { textMeasurer.measure(axisOptions.yLabelFormatter(it.y), labelStyle) } }
        } else null
    }

    ChartScaffold(
        series = series,
        modifier = modifier,
        axisOptions = axisOptions,
        showTooltip = showTooltip,
        showLegend = showLegend,
        chartHeight = chartHeight,
        scrollable = scrollable,
        minColumnWidth = minColumnWidth,
        scrollState = scrollState,
        animate = animate,
        animationDurationMillis = 600,
        topInset = topInset,
        forceZeroBaseline = true,
        prepareOverlay = overlay,
    ) { geo ->
        val plotRect = geo.plotRect
        val baselineY = geo.yFor(0f)
        val groupWidth = geo.slotWidth * barWidthFraction
        val barWidth = groupWidth / geo.series.size
        val barPath = Path() // reused by every bar of every frame

        // Target (fully grown) rect per bar, plus its value label, built once per size / data change (per frame while morphing).
        val bars = ArrayList<BarGeometry>(geo.columnCount * geo.series.size)
        for (col in 0 until geo.columnCount) {
            val slotCenter = plotRect.left + geo.slotWidth * (col + 0.5f)
            val groupLeft = slotCenter - groupWidth / 2f
            geo.series.forEachIndexed { si, s ->
                val point = s.points.getOrNull(col) ?: return@forEachIndexed
                val targetY = geo.yFor(point.y)
                val barLeft = groupLeft + si * barWidth
                val label = valueLabels?.get(si)?.getOrNull(col)
                bars.add(
                    BarGeometry(
                        left = barLeft + barWidth * 0.08f,
                        width = barWidth * 0.84f,
                        targetY = targetY,
                        color = s.color,
                        label = label,
                        labelLeft = label?.let { barLeft + barWidth / 2f - it.size.width / 2f } ?: 0f,
                        // Label sits above the fully grown bar's top.
                        labelTop = label?.let { min(targetY, baselineY) - it.size.height - VALUE_LABEL_GAP_PX } ?: 0f,
                    )
                )
            }
        }

        val draw: DrawScope.(Float) -> Unit = { growth ->
            for (i in bars.indices) {
                val bar = bars[i]
                val animatedTop = baselineY + (bar.targetY - baselineY) * growth
                val top = min(animatedTop, baselineY)
                val bottom = max(animatedTop, baselineY)
                if (bottom > top) {
                    // Far end from the baseline: the top of a positive bar, the bottom of a negative one.
                    val radii = barCornerRadii(bar.targetY <= baselineY, cornerPx, bar.width, bottom - top)
                    val topCorner = CornerRadius(radii.top)
                    val bottomCorner = CornerRadius(radii.bottom)
                    barPath.reset()
                    barPath.addRoundRect(
                        RoundRect(
                            rect = Rect(bar.left, top, bar.left + bar.width, bottom),
                            topLeft = topCorner,
                            topRight = topCorner,
                            bottomRight = bottomCorner,
                            bottomLeft = bottomCorner,
                        )
                    )
                    drawPath(barPath, bar.color)
                }
                if (bar.label != null && growth >= 1f) {
                    drawText(
                        textLayoutResult = bar.label,
                        color = labelColor,
                        topLeft = Offset(bar.labelLeft, bar.labelTop),
                    )
                }
            }
        }
        draw
    }
}

/** One bar's fully grown rect and (optional) pre-measured value label. */
private class BarGeometry(
    val left: Float,
    val width: Float,
    val targetY: Float,
    val color: Color,
    val label: TextLayoutResult?,
    val labelLeft: Float,
    val labelTop: Float,
)

/** Alpha of the background wash dimming the non-active columns while a column is selected. */
private const val BAR_DIM_ALPHA = 0.55f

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
