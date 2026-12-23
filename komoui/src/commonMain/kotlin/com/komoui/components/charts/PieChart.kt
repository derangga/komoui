package com.komoui.components.charts

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.styles
import kotlinx.coroutines.launch

/** How far (in dp) the selected slice grows outward. */
private val SliceSelectExpand = 6.dp

/**
 * One slice of a [PieChart].
 *
 * @param key Stable identifier; used for selection, hidden-by-legend state and legend toggling.
 * @param label Human-readable label shown in the legend, tooltip and screen-reader summary.
 * @param value The slice's share. Slices with `value <= 0` (or non-finite) are not drawn.
 * @param color Slice fill color.
 */
@Immutable
data class PieSlice(
    val key: String,
    val label: String,
    val value: Float,
    val color: Color,
)

/**
 * Pie chart, or donut chart when [innerRadiusFraction] > 0.
 *
 * Slices start at 12 o'clock and run clockwise in [data] order, each sweeping its share of the total.
 * Slices with `value <= 0` are skipped (not drawn, not in the tooltip or screen-reader summary); empty or
 * all-zero data draws a faint empty circle.
 *
 * Tap a slice to select it: it grows outward with a short animation and, when [showTooltip] is true, a
 * tooltip shows its label, exact value and percentage. Tap it again, or tap outside any slice, to clear.
 *
 * The slice sweep plays once on first data when [animate] is true. Later changes to [data] (and legend
 * toggles) snap to the new angles instead of morphing.
 *
 * The chart is a square of [chartHeight] x [chartHeight], centered in the available width, with a
 * screen-reader summary of every slice's exact value and percentage.
 *
 * @param data Slices, drawn in order.
 * @param modifier Modifier for the whole chart including the legend.
 * @param innerRadiusFraction Hole radius as a fraction of the pie radius: 0 (default) draws a solid pie,
 *   values up to 0.95 a donut.
 * @param sliceGap Gap between neighbouring slices in degrees (ignored with fewer than two slices).
 * @param centerContent Content centered in the donut hole, sized to the hole; not shown for a solid pie.
 * @param valueFormatter Formats exact values for the tooltip and screen-reader summary.
 * @param showTooltip Show the tooltip for the selected slice.
 * @param showLegend Show a legend of all [data] items (including hidden ones).
 * @param legendPosition Where the legend sits relative to the chart.
 * @param legendToggleable When true, tapping a legend item hides or shows its slice; the remaining slices
 *   re-normalise to the full circle.
 * @param animate Play the intro sweep and selection animation.
 * @param chartHeight Height and width of the chart square.
 */
@Composable
fun PieChart(
    data: List<PieSlice>,
    modifier: Modifier = Modifier,
    innerRadiusFraction: Float = 0f,
    sliceGap: Float = 2f,
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    valueFormatter: (Float) -> String = DefaultValueFormatter,
    showTooltip: Boolean = true,
    showLegend: Boolean = false,
    legendPosition: ChartLegendPosition = ChartLegendPosition.Bottom,
    legendToggleable: Boolean = false,
    animate: Boolean = true,
    chartHeight: Dp = 240.dp,
) {
    var toggledKeys by remember { mutableStateOf(emptySet<String>()) }
    // Nothing is hidden without a toggleable legend to bring it back.
    val hiddenKeys = if (showLegend && legendToggleable) toggledKeys else emptySet()
    val visible = remember(data, hiddenKeys) {
        data.filter { it.key !in hiddenKeys && isDrawableValue(it.value) }
    }
    val arcs = remember(visible, sliceGap) { pieAngles(visible.map { it.value }, sliceGap) }
    val total = remember(visible) { visible.fold(0f) { sum, s -> sum + s.value } }
    val description = remember(visible, valueFormatter) { pieSemanticsLabel(visible, valueFormatter) }
    val legendItems = remember(data) { data.map { ChartLegendItem(it.key, it.label, it.color) } }

    val selection = remember { PolarSelectionState() }
    val scope = rememberCoroutineScope()
    val progress = rememberPolarIntro(animate, hasData = visible.isNotEmpty())

    val density = LocalDensity.current
    val expandPx = with(density) { SliceSelectExpand.toPx() }
    val tooltipGapPx = with(density) { 8.dp.toPx() }
    val emptyColor = MaterialTheme.styles.muted

    // The size is only read while drawing, laying out and handling taps, so a resize never recomposes.
    val holeFraction = innerRadiusFraction.coerceIn(0f, 0.95f)

    val toggle: (String) -> Unit = { key ->
        // Hiding the selected item clears the selection, so showing it again doesn't bring the tooltip back.
        if (key !in hiddenKeys && key == selection.selectedKey) scope.launch { selection.tap(key, animate) }
        toggledKeys = toggledKeys.toggled(key)
    }

    PolarChartLayout(
        description = description,
        showLegend = showLegend,
        legendItems = legendItems,
        legendPosition = legendPosition,
        hiddenKeys = hiddenKeys,
        onToggle = if (legendToggleable) toggle else null,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(chartHeight)
                .pointerInput(visible, arcs, expandPx, holeFraction, animate) {
                    detectTapGestures { offset ->
                        val frame = polarFrame(size.width.toFloat(), size.height.toFloat(), expandPx)
                        val innerRadius = frame.outerRadius * holeFraction
                        val hit = pieSliceAt(offset, frame.center, frame.outerRadius + expandPx, innerRadius, arcs)
                        scope.launch { selection.tap(hit?.let { visible[it].key }, animate) }
                    }
                }
                .graphicsLayer()
                .drawBehind {
                    val frame = polarFrame(size.width, size.height, expandPx)
                    if (frame.isEmpty) return@drawBehind
                    val innerRadius = frame.outerRadius * holeFraction
                    if (visible.isEmpty()) {
                        drawPolarArc(emptyColor, 0f, 360f, frame.center, innerRadius, frame.outerRadius)
                        return@drawBehind
                    }
                    val reveal = 360f * progress.value
                    visible.forEachIndexed { i, slice ->
                        val arc = arcs[i]
                        val sweep = (reveal - arc.start).coerceIn(0f, arc.sweep)
                        if (sweep <= 0f) return@forEachIndexed
                        val outer = frame.outerRadius + expandPx * selection.emphasis(slice.key)
                        drawPolarArc(slice.color, arc.start, sweep, frame.center, innerRadius, outer)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (holeFraction > 0f) {
                PolarCenterContent({ polarFrame(it.width, it.height, expandPx).outerRadius * holeFraction }, centerContent)
            }

            val selectedIndex = visible.indexOfFirst { it.key == selection.selectedKey }
            if (showTooltip && selectedIndex >= 0) {
                val slice = visible[selectedIndex]
                val arc = arcs[selectedIndex]
                ChartTooltip(
                    title = slice.label,
                    entries = listOf(
                        TooltipEntry(formatPercent(slice.value / total), valueFormatter(slice.value), slice.color),
                    ),
                    modifier = Modifier.polarTooltipPlacement(tooltipGapPx) { chartSize ->
                        val frame = polarFrame(chartSize.width, chartSize.height, expandPx)
                        if (frame.isEmpty) null
                        else polarPoint(frame.center, frame.outerRadius + expandPx, arc.start + arc.sweep / 2f)
                    },
                )
            }
        }
    }
}

/**
 * Start and sweep of each of [values] on a full circle: slices run clockwise from 12 o'clock in order and
 * their sweeps add up to 360 minus the gaps. A value that is not positive and finite gets a zero sweep.
 * [gapDegrees] (clamped so slices keep at least half their share) separates each neighbouring pair, half on
 * each side of every slice, and is ignored with fewer than two drawable slices. No drawable value gives all
 * zero arcs. The result has one arc per value.
 */
internal fun pieAngles(values: List<Float>, gapDegrees: Float = 0f): List<PolarArc> {
    val drawable = values.map { if (isDrawableValue(it)) it else 0f }
    val total = drawable.sum()
    val count = drawable.count { it > 0f }
    if (total <= 0f) return drawable.map { PolarArc(0f, 0f) }
    val gap = if (count > 1) gapDegrees.coerceIn(0f, 180f / count) else 0f
    val available = 360f - gap * count
    var cursor = 0f
    return drawable.map { v ->
        if (v <= 0f) {
            PolarArc(cursor, 0f)
        } else {
            val sweep = v / total * available
            PolarArc(cursor + gap / 2f, sweep).also { cursor += sweep + gap }
        }
    }
}

/**
 * Index in [arcs] of the slice under [offset], or null for a tap in the hole (inside [innerRadius]),
 * outside [outerRadius], or in a gap between slices.
 */
internal fun pieSliceAt(
    offset: Offset,
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    arcs: List<PolarArc>,
): Int? {
    val r = distanceFrom(offset, center)
    if (r > outerRadius || r < innerRadius) return null
    val angle = polarAngleOf(offset, center)
    return arcs.indexOfFirst { it.sweep > 0f && angleInArc(angle, it.start, it.sweep) }.takeIf { it >= 0 }
}

/**
 * Screen-reader summary of [slices] with exact values from [format] and each one's share of the total,
 * e.g. `Pie chart, 3 slices. Chrome: 275 (45.1%). Safari: 200 (32.8%). Other: 135 (22.1%), total 610`.
 * Slices with `value <= 0` are left out; nothing left gives `Pie chart, no data`.
 */
internal fun pieSemanticsLabel(slices: List<PieSlice>, format: (Float) -> String): String {
    val shown = slices.filter { isDrawableValue(it.value) }
    if (shown.isEmpty()) return "Pie chart, no data"
    val total = shown.fold(0f) { sum, s -> sum + s.value }
    val noun = if (shown.size == 1) "slice" else "slices"
    val items = shown.joinToString(separator = ". ") { "${it.label}: ${format(it.value)} (${formatPercent(it.value / total)})" }
    return "Pie chart, ${shown.size} $noun. $items, total ${format(total)}"
}
