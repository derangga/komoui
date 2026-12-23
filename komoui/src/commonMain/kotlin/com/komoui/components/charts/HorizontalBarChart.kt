package com.komoui.components.charts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Widest a category label on the left may get before it is ellipsized. */
private val MaxCategoryLabelWidth = 96.dp

/**
 * [BarChart]'s horizontal layout: categories are rows on the vertical axis, values run left to right on
 * the horizontal axis. A separate path from [ChartScaffold] (which is built around a vertical value axis
 * and horizontal scrolling) that reuses its helpers: [valueAxis] / [niceAxis], [rememberChartAnimation],
 * [chartGestures] (along y), [tooltipEntries] / [ChartTooltip], [chartSemanticsLabel], [barSpecsForSlot],
 * [barCornerRadii] and the same three-layer drawing (static grid + labels, series, scrub overlay).
 *
 * No scrolling: the rows share the fixed [chartHeight]. See [BarChart] for what each option means here.
 */
@Composable
internal fun HorizontalBarPlot(
    series: List<ChartSeries>,
    modifier: Modifier,
    axisOptions: ChartAxisOptions,
    showTooltip: Boolean,
    showValueLabels: Boolean,
    stacked: Boolean,
    barCornerRadius: Dp,
    barWidthFraction: Float,
    animate: Boolean,
    chartHeight: Dp,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = chartLabelStyle()
    val gridColor = MaterialTheme.styles.border
    val labelColor = MaterialTheme.styles.mutedForeground
    val dimColor = MaterialTheme.styles.background.copy(alpha = BAR_DIM_ALPHA)
    val cornerPx = with(density) { barCornerRadius.toPx() }
    val valueFormatter = axisOptions.valueFormatter

    val rows = remember(series) { series.firstOrNull()?.points?.map { it.x } ?: emptyList() }
    val rowCount = rows.size

    // The value axis always includes 0: bars start at the zero baseline.
    val axis = remember(series, axisOptions.yDomain, axisOptions.yTickCount, stacked) {
        valueAxis(series, stacked, axisOptions.yDomain, axisOptions.yTickCount, includeZero = true)
    }
    val domain = axis.domain
    val ticks = axis.ticks
    val tickFormatter = remember(axisOptions.yLabelFormatter, ticks) { tickLabelFormatter(axisOptions.yLabelFormatter, ticks) }

    // Category labels: measured once per data change, ellipsized, and they decide the plot's left inset.
    val showCategories = axisOptions.showX
    val categoryFormatter = axisOptions.xLabelFormatter
    val maxCategoryPx = with(density) { MaxCategoryLabelWidth.roundToPx() }
    val categoryLabels = remember(rows, showCategories, categoryFormatter, textMeasurer, labelStyle, maxCategoryPx) {
        if (showCategories) {
            rows.map {
                textMeasurer.measure(
                    categoryFormatter(it),
                    labelStyle,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    constraints = Constraints(maxWidth = maxCategoryPx),
                )
            }
        } else emptyList()
    }
    val showTicks = axisOptions.showY
    // Outside the draw cache, so a resize doesn't measure them again.
    val tickLabels = remember(ticks, showTicks, tickFormatter, textMeasurer, labelStyle, density) {
        if (showTicks) ticks.map { textMeasurer.measure(tickFormatter(it), labelStyle) } else emptyList()
    }
    val valueLabels = remember(series, showValueLabels, stacked, valueFormatter, textMeasurer, labelStyle) {
        if (showValueLabels) measureValueLabels(series, stacked, valueFormatter, textMeasurer, labelStyle) else null
    }

    // A negative grouped bar reaching the domain start puts its value label left of the plot, so reserve room
    // for the widest one between the category labels and the plot. Stacked totals sit past the positive end.
    val negativeLabelPx = remember(series, valueLabels, stacked) {
        if (valueLabels != null && !stacked) {
            val widest = series.indices.maxOfOrNull { si ->
                series[si].points.indices.maxOfOrNull { i ->
                    if (series[si].points[i].y < 0f) valueLabels.getOrNull(si)?.getOrNull(i)?.size?.width ?: 0 else 0
                } ?: 0
            } ?: 0
            if (widest > 0) widest + VALUE_LABEL_GAP_PX else 0f
        } else 0f
    }
    val leftPx = remember(categoryLabels, negativeLabelPx, density) {
        (categoryLabels.maxOfOrNull { it.size.width }
            ?.let { it + with(density) { CategoryLabelGap.toPx() } } ?: 0f) + negativeLabelPx
    }
    val topPx = with(density) { ChartBaseTopInset.toPx() }
    val bottomPx = with(density) { (if (axisOptions.showY) AxisInsetsDp().bottom else 0.dp).toPx() }
    // Room right of the plot for the longest value label (it sits past the bar end) and the last tick label's half width.
    val rightPx = remember(valueLabels, density) {
        with(density) {
            val labelWidth = valueLabels?.maxOfOrNull { l -> l.maxOfOrNull { it.size.width } ?: 0 } ?: 0
            max(16.dp.toPx(), if (labelWidth > 0) labelWidth + VALUE_LABEL_GAP_PX else 0f)
        }
    }
    val plotInsets = PlotInsets(leftPx, topPx, bottomPx)

    val animation = rememberChartAnimation(series, animate, 600)
    val progress = animation.progress
    val transition = animation.transition

    val scrub = rememberChartScrubState()
    SideEffect {
        val idx = scrub.index
        if (idx != null && (!showTooltip || idx >= rowCount)) scrub.index = null
    }
    val a11yLabel = remember(series, valueFormatter, stacked) { chartSemanticsLabel(series, valueFormatter, stacked) }

    val showValueGrid = axisOptions.showHorizontalGrid
    val showCategoryGrid = axisOptions.showVerticalGrid

    // Rows are picked along y; scrolls = true so only a long press scrubs and a vertical drag stays with the parent.
    val gestureMod = if (showTooltip && rowCount > 0) {
        Modifier.chartGestures(
            columnCount = rowCount,
            scrolls = true,
            vertical = true,
            plotStart = topPx,
            plotEndInset = bottomPx,
            selected = { scrub.index },
        ) { idx -> scrub.index = idx }
    } else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight)
            .semantics(mergeDescendants = true) { contentDescription = a11yLabel }
            .then(gestureMod),
    ) {
        // Static layer: grid, tick labels, category labels.
        Spacer(
            modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                val plotRect = horizontalPlotRect(size, plotInsets, rightPx)
                val draw = prepareHorizontalAxes(
                    plotRect = plotRect,
                    canvasWidth = size.width,
                    domain = domain,
                    ticks = ticks,
                    tickLabels = tickLabels,
                    categoryLabels = categoryLabels,
                    categoryRightInset = negativeLabelPx,
                    rowCount = rowCount,
                    showValueGrid = showValueGrid,
                    showCategoryGrid = showCategoryGrid,
                    gridColor = gridColor,
                    labelColor = labelColor,
                )
                onDrawBehind(draw)
            },
        )

        // Series layer: geometry in the cache block (reads the morph value), only draw calls per frame.
        Spacer(
            modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                val geo = horizontalGeometryOrNull(size, plotInsets, rightPx, domain, rowCount, series, transition.current())
                val seriesDraw = geo?.let {
                    horizontalBarsDraw(it, stacked, barWidthFraction, cornerPx, valueLabels, labelColor)
                }
                onDrawBehind { seriesDraw?.invoke(this, progress.value) }
            },
        )

        // Scrub overlay: the only layer that reads scrub.index. Dims the other rows.
        Spacer(
            modifier = Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                val plot = horizontalPlotRect(size, plotInsets, rightPx)
                val slot = if (rowCount > 0) plot.height / rowCount else 0f
                onDrawBehind {
                    val index = scrub.index?.takeIf { it < rowCount } ?: return@onDrawBehind
                    val rowTop = plot.top + slot * index
                    val rowBottom = rowTop + slot
                    // To the canvas edge, so value labels in the right inset are dimmed too; category labels are not.
                    val width = size.width - plot.left
                    if (rowTop > plot.top) drawRect(dimColor, Offset(plot.left, plot.top), Size(width, rowTop - plot.top))
                    if (rowBottom < plot.bottom) drawRect(dimColor, Offset(plot.left, rowBottom), Size(width, plot.bottom - rowBottom))
                }
            },
        )

        if (showTooltip) {
            HorizontalBarTooltip(scrub, series, rows, stacked, domain, plotInsets, rightPx, valueFormatter)
        }
    }
}

/** The tooltip of the selected row. Its own composable, so only it recomposes when the selection moves. */
@Composable
private fun HorizontalBarTooltip(
    scrub: ChartScrubState,
    series: List<ChartSeries>,
    rows: List<String>,
    stacked: Boolean,
    domain: ClosedFloatingPointRange<Float>,
    plotInsets: PlotInsets,
    rightPx: Float,
    valueFormatter: (Float) -> String,
) {
    val activeIdx = scrub.index?.takeIf { it in rows.indices } ?: return
    val span = domain.endInclusive - domain.start
    // Right end of the row's longest bar: the tooltip sits to its right (left when there is no room), beside the row, never over a bar.
    val endValue = rowEndValue(series, activeIdx, stacked)
    val gapPx = with(LocalDensity.current) { 8.dp.toPx() }
    ChartTooltip(
        title = rows[activeIdx],
        entries = tooltipEntries(series, activeIdx, valueFormatter),
        modifier = Modifier.layout { measurable, constraints ->
            // The parent has a fixed size, so the constraints are the canvas size.
            val canvas = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
            val plot = horizontalPlotRect(canvas, plotInsets, rightPx)
            val slot = plot.height / rows.size
            val anchorX = if (span > 0f) plot.left + (endValue - domain.start) / span * plot.width else plot.left
            val anchorY = plot.top + slot * (activeIdx + 0.5f)
            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            val x = tooltipX(anchorX, placeable.width.toFloat(), gapPx, 0f, canvas.width)
            // Below the row (above when there is no room): the same one-dimensional rule as the x placement.
            val y = tooltipX(anchorY, placeable.height.toFloat(), slot / 2f + gapPx / 2f, 0f, canvas.height)
            layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(x.roundToInt(), y.roundToInt()) }
        },
    )
}

/** Gap between the category labels and the plot. */
private val CategoryLabelGap = 8.dp

/** Value the tooltip anchors on for [row]: the end of the longest positive bar or stack (0 when there is none). */
private fun rowEndValue(series: List<ChartSeries>, row: Int, stacked: Boolean): Float =
    if (stacked) {
        stackedSegments(series, row).positiveTotal
    } else {
        series.maxOfOrNull { it.points.getOrNull(row)?.y ?: 0f }?.coerceAtLeast(0f) ?: 0f
    }

/**
 * Cache phase of the horizontal chart's static layer: vertical grid lines at the value [ticks] (the
 * zero / domain-start line solid), optional horizontal lines between rows, tick labels under the plot and
 * category labels left of it (every Nth when the rows are too tight, via [xLabelStride]).
 */
private fun CacheDrawScope.prepareHorizontalAxes(
    plotRect: Rect,
    canvasWidth: Float,
    domain: ClosedFloatingPointRange<Float>,
    ticks: List<Float>,
    tickLabels: List<TextLayoutResult>,
    categoryLabels: List<TextLayoutResult>,
    categoryRightInset: Float,
    rowCount: Int,
    showValueGrid: Boolean,
    showCategoryGrid: Boolean,
    gridColor: Color,
    labelColor: Color,
): DrawScope.() -> Unit {
    val span = domain.endInclusive - domain.start
    if (span <= 0f || rowCount <= 0) return {}

    val strokePx = 1.dp.toPx()
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
    val tickX = FloatArray(ticks.size) { plotRect.left + (ticks[it] - domain.start) / span * plotRect.width }
    val slot = plotRect.height / rowCount
    val rowCenters = FloatArray(rowCount) { plotRect.top + slot * (it + 0.5f) }

    val tickLayout = xLabelLayout(
        centers = tickX.toList().take(tickLabels.size),
        widths = tickLabels.map { it.size.width.toFloat() },
        left = 0f,
        right = canvasWidth,
        minGap = 8.dp.toPx(),
        stride = 1,
    )
    val tickY = plotRect.bottom + 6.dp.toPx()

    val categoryGap = CategoryLabelGap.toPx()
    val categoryStride = if (categoryLabels.isNotEmpty()) {
        xLabelStride(
            widestLabelPx = categoryLabels.maxOf { it.size.height }.toFloat(),
            slotWidthPx = slot,
            minGapPx = 2.dp.toPx(),
        )
    } else 1

    return {
        if (showValueGrid) {
            for (i in tickX.indices) {
                drawLine(
                    color = gridColor,
                    start = Offset(tickX[i], plotRect.top),
                    end = Offset(tickX[i], plotRect.bottom),
                    strokeWidth = strokePx,
                    pathEffect = if (ticks[i] == domain.start || ticks[i] == 0f) null else dashEffect,
                )
            }
        }
        if (showCategoryGrid) {
            for (y in rowCenters) {
                drawLine(
                    color = gridColor,
                    start = Offset(plotRect.left, y),
                    end = Offset(plotRect.right, y),
                    strokeWidth = strokePx,
                    pathEffect = dashEffect,
                )
            }
        }
        for ((i, x) in tickLayout) {
            drawText(textLayoutResult = tickLabels[i], color = labelColor, topLeft = Offset(x, tickY))
        }
        for (i in categoryLabels.indices step categoryStride) {
            val label = categoryLabels[i]
            drawText(
                textLayoutResult = label,
                color = labelColor,
                topLeft = Offset(plotRect.left - categoryRightInset - categoryGap - label.size.width, rowCenters[i] - label.size.height / 2f),
            )
        }
    }
}

/**
 * Series layer of the horizontal chart: builds every bar of [geo] (and its pre-measured value label) once
 * and returns a lambda taking the intro progress that grows them from the zero baseline to the right
 * (negative values to the left). Rounds only the end away from the baseline, like the vertical bars.
 */
private fun horizontalBarsDraw(
    geo: HorizontalPlotGeometry,
    stacked: Boolean,
    widthFraction: Float,
    cornerPx: Float,
    valueLabels: List<List<TextLayoutResult>>?,
    labelColor: Color,
): DrawScope.(Float) -> Unit {
    val baselineX = geo.xFor(0f)
    val bars = ArrayList<BarSpec>()
    val labels = ArrayList<PlacedLabel>()
    for (row in 0 until geo.rowCount) {
        val specs = barSpecsForSlot(geo.series, row, stacked, geo.rowTop(row), geo.slotHeight, widthFraction, geo.values) { geo.xFor(it) }
        bars.addAll(specs)
        if (valueLabels == null) continue
        if (stacked) {
            // One label per stack: the net total, past the end of the positive stack.
            val label = valueLabels.firstOrNull()?.getOrNull(row) ?: continue
            val x = geo.xFor(stackedSegments(geo.series, row, geo.values).positiveTotal) + VALUE_LABEL_GAP_PX
            labels.add(PlacedLabel(label, x, geo.rowCenter(row) - label.size.height / 2f))
        } else {
            for (spec in specs) {
                val label = valueLabels.getOrNull(spec.seriesIndex)?.getOrNull(row) ?: continue
                val left = if (spec.positive) spec.end + VALUE_LABEL_GAP_PX else spec.end - VALUE_LABEL_GAP_PX - label.size.width
                labels.add(PlacedLabel(label, left, spec.cross + spec.thickness / 2f - label.size.height / 2f))
            }
        }
    }

    val barPath = Path() // reused by every bar of every frame
    return { growth ->
        for (bar in bars) {
            val a = baselineX + (bar.start - baselineX) * growth
            val b = baselineX + (bar.end - baselineX) * growth
            val left = min(a, b)
            val right = max(a, b)
            if (right > left) {
                val radii = if (bar.roundEnd) barCornerRadii(bar.positive, cornerPx, bar.thickness, right - left) else BarCornerRadii(0f, 0f)
                // barCornerRadii speaks in top / bottom; for a horizontal bar the far end is the right (positive) or left one.
                val far = CornerRadius(max(radii.top, radii.bottom))
                val near = CornerRadius.Zero
                if (far == near) {
                    drawRect(bar.color, Offset(left, bar.cross), Size(right - left, bar.thickness))
                } else {
                    barPath.reset()
                    barPath.addRoundRect(
                        RoundRect(
                            rect = Rect(left, bar.cross, right, bar.cross + bar.thickness),
                            topLeft = if (bar.positive) near else far,
                            bottomLeft = if (bar.positive) near else far,
                            topRight = if (bar.positive) far else near,
                            bottomRight = if (bar.positive) far else near,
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
}
