package com.komoui.components.charts

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.komoui.themes.styles
import kotlin.math.abs
import kotlin.math.min
import kotlinx.coroutines.launch

/** How much (in dp) the selected ring thickens, split evenly over both edges. */
private val RingSelectExpand = 3.dp

/** Alpha of the faint track drawn behind each ring, applied to the ring's own color. */
private const val TRACK_ALPHA = 0.15f

/**
 * One ring of a [RadialChart].
 *
 * @param key Stable identifier; used for selection, hidden-by-legend state and legend toggling.
 * @param label Human-readable label shown in the legend, tooltip and screen-reader summary.
 * @param value The ring's value; its sweep is `value / max` of the chart's total sweep. Negative or
 *   non-finite values draw an empty ring.
 * @param color Ring color (the track behind it is a faint tint of the same color).
 */
@Immutable
data class RadialItem(
    val key: String,
    val label: String,
    val value: Float,
    val color: Color,
)

/**
 * Radial bar chart: one concentric ring per item, the first item outermost. Each ring sweeps
 * `value / max` of [sweepAngle] over a faint track, with rounded ends. A single item with
 * [centerContent] is a circular progress indicator.
 *
 * `max` is [maxValue] when given, else the largest value among the shown items (so the largest ring is
 * full). A value above [maxValue] draws a full ring. Rings start at [startAngle] (degrees, 0 = 12 o'clock)
 * and run clockwise. Rounded ends extend half a ring thickness past the exact sweep.
 *
 * Tap a ring (or its track) to select it: it thickens with a short animation and, when [showTooltip] is
 * true, a tooltip shows its label, exact value and percentage of max. Tap it again, or outside any ring,
 * to clear.
 *
 * The sweep plays once on first data when [animate] is true. Later changes to [data] (and legend
 * toggles) snap to the new sweeps instead of morphing. The chart is a square of [chartHeight] x
 * [chartHeight], centered in the available width, with a screen-reader summary of every ring's exact value.
 *
 * @param data Rings, outermost first.
 * @param modifier Modifier for the whole chart including the legend.
 * @param maxValue Value that fills a ring completely; null (default) uses the largest shown value.
 * @param startAngle Where rings start, in degrees clockwise from 12 o'clock.
 * @param sweepAngle Total sweep of a full ring in degrees, 0 to 360 (default 360).
 * @param centerContent Content centered inside the innermost ring, sized to that space.
 * @param valueFormatter Formats exact values for the tooltip and screen-reader summary.
 * @param showTooltip Show the tooltip for the selected ring.
 * @param showLegend Show a legend of all [data] items (including hidden ones).
 * @param legendPosition Where the legend sits relative to the chart.
 * @param legendToggleable When true, tapping a legend item hides or shows its ring; the remaining rings
 *   re-normalise (against the largest remaining value unless [maxValue] is set).
 * @param animate Play the intro sweep and selection animation.
 * @param chartHeight Height and width of the chart square.
 * @param ringThickness Preferred ring thickness; rings get thinner to fit when there are many.
 * @param ringGap Gap between neighbouring rings.
 * @param innerRadiusFraction Smallest hole radius as a fraction of the outer radius, kept free of rings.
 */
@Composable
fun RadialChart(
    data: List<RadialItem>,
    modifier: Modifier = Modifier,
    maxValue: Float? = null,
    startAngle: Float = 0f,
    sweepAngle: Float = 360f,
    centerContent: (@Composable BoxScope.() -> Unit)? = null,
    valueFormatter: (Float) -> String = DefaultValueFormatter,
    showTooltip: Boolean = true,
    showLegend: Boolean = false,
    legendPosition: ChartLegendPosition = ChartLegendPosition.Bottom,
    legendToggleable: Boolean = false,
    animate: Boolean = true,
    chartHeight: Dp = 240.dp,
    ringThickness: Dp = 16.dp,
    ringGap: Dp = 4.dp,
    innerRadiusFraction: Float = 0.3f,
) {
    var toggledKeys by remember { mutableStateOf(emptySet<String>()) }
    // Nothing is hidden without a toggleable legend to bring it back.
    val hiddenKeys = if (showLegend && legendToggleable) toggledKeys else emptySet()
    val visible = remember(data, hiddenKeys) { data.filter { it.key !in hiddenKeys } }
    val sweep = sweepAngle.coerceIn(0f, 360f)
    val max = remember(visible, maxValue) { radialMaxValue(visible.map { it.value }, maxValue) }
    val sweeps = remember(visible, max, sweep) { radialSweeps(visible.map { it.value }, max, sweep) }
    val description = remember(visible, max, valueFormatter) { radialSemanticsLabel(visible, max, valueFormatter) }
    val legendItems = remember(data) { data.map { ChartLegendItem(it.key, it.label, it.color) } }

    val selection = remember { PolarSelectionState() }
    val scope = rememberCoroutineScope()
    val progress = rememberPolarIntro(animate, hasData = visible.isNotEmpty())

    val density = LocalDensity.current
    val expandPx = with(density) { RingSelectExpand.toPx() }
    val thicknessPx = with(density) { ringThickness.toPx() }
    val gapPx = with(density) { ringGap.toPx() }
    val tooltipGapPx = with(density) { 8.dp.toPx() }
    val emptyColor = MaterialTheme.styles.muted

    // Only called while drawing, laying out and handling taps, so a resize never recomposes.
    val geometryFor: (Size) -> RadialGeometry = remember(visible.size, expandPx, thicknessPx, gapPx, innerRadiusFraction) {
        { size -> radialGeometry(size, visible.size, expandPx / 2f, thicknessPx, gapPx, innerRadiusFraction) }
    }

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
                .pointerInput(visible, geometryFor, startAngle, sweep, animate) {
                    detectTapGestures { offset ->
                        val geometry = geometryFor(size.toSize())
                        val hit = if (visible.isEmpty()) null
                        else radialRingAt(offset, geometry.frame.center, geometry.rings, startAngle, sweep)
                        scope.launch { selection.tap(hit?.let { visible[it].key }, animate) }
                    }
                }
                .graphicsLayer()
                .drawWithCache {
                    val geometry = geometryFor(size)
                    val center = geometry.frame.center
                    onDrawBehind {
                        if (visible.isEmpty()) {
                            geometry.rings.firstOrNull()?.let {
                                drawStrokeArc(emptyColor, startAngle, sweep, center, it.radius, it.thickness, StrokeCap.Round)
                            }
                            return@onDrawBehind
                        }
                        val p = progress.value
                        geometry.rings.forEachIndexed { i, ring ->
                            val item = visible[i]
                            val width = ring.thickness + expandPx * selection.emphasis(item.key)
                            drawStrokeArc(
                                item.color.copy(alpha = TRACK_ALPHA), startAngle, sweep,
                                center, ring.radius, width, StrokeCap.Round,
                            )
                            if (sweeps[i] > 0f) {
                                drawStrokeArc(item.color, startAngle, sweeps[i] * p, center, ring.radius, width, StrokeCap.Round)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            PolarCenterContent({ geometryFor(it).holeRadius }, centerContent)

            val selectedIndex = visible.indexOfFirst { it.key == selection.selectedKey }
            if (showTooltip && selectedIndex >= 0) {
                val item = visible[selectedIndex]
                ChartTooltip(
                    title = item.label,
                    entries = listOf(
                        TooltipEntry(
                            formatPercent(radialFraction(item.value, max)),
                            valueFormatter(item.value),
                            item.color,
                        ),
                    ),
                    modifier = Modifier.polarTooltipPlacement(tooltipGapPx) { chartSize ->
                        val geometry = geometryFor(chartSize)
                        geometry.rings.getOrNull(selectedIndex)?.let { ring ->
                            polarPoint(geometry.frame.center, ring.radius, startAngle + sweeps[selectedIndex] / 2f)
                        }
                    },
                )
            }
        }
    }
}

/** One ring: [radius] is its center line, [thickness] its stroke width, both in pixels. */
@Immutable
internal data class RadialRing(val radius: Float, val thickness: Float)

/** Where a chart of a given size draws its [rings], and the [holeRadius] left inside them. */
internal class RadialGeometry(val frame: PolarFrame, val rings: List<RadialRing>, val holeRadius: Float)

/**
 * [RadialGeometry] of [count] rings in a chart of [size], kept [inset] from its edges. No rings ([count] 0)
 * still lays out one, drawn as the empty chart's track. [innerRadiusFraction] of the outer radius stays free.
 */
internal fun radialGeometry(
    size: Size,
    count: Int,
    inset: Float,
    thickness: Float,
    gap: Float,
    innerRadiusFraction: Float,
): RadialGeometry {
    val frame = polarFrame(size.width, size.height, inset)
    val minInner = frame.outerRadius * innerRadiusFraction.coerceIn(0f, 0.95f)
    val rings = radialRings(maxOf(count, 1), frame.outerRadius, thickness, gap, minInner)
    return RadialGeometry(frame, rings, rings.lastOrNull()?.let { it.radius - it.thickness / 2f } ?: minInner)
}

/**
 * Layout of [count] concentric rings, the first outermost, [gap] apart, inside [outerRadius]. Each is
 * [thickness] thick, or thinner so that all of them fit between [innerRadius] and [outerRadius]. No rings
 * (and an empty result) for a non-positive [count], [outerRadius] or fitted thickness.
 */
internal fun radialRings(
    count: Int,
    outerRadius: Float,
    thickness: Float,
    gap: Float,
    innerRadius: Float = 0f,
): List<RadialRing> {
    if (count <= 0 || outerRadius <= 0f) return emptyList()
    val t = min(thickness, (outerRadius - innerRadius - gap * (count - 1)) / count)
    if (t <= 0f) return emptyList()
    return List(count) { i -> RadialRing(radius = outerRadius - t / 2f - i * (t + gap), thickness = t) }
}

/** The value that fills a ring: [maxValue] when positive and finite, else the largest drawable of [values], else 0. */
internal fun radialMaxValue(values: List<Float>, maxValue: Float?): Float =
    maxValue?.takeIf { isDrawableValue(it) } ?: values.filter { isDrawableValue(it) }.maxOrNull() ?: 0f

/** [value] as a 0..1 fraction of [max]; 0 for a non-positive value or [max], capped at 1. */
internal fun radialFraction(value: Float, max: Float): Float =
    if (isDrawableValue(value) && max > 0f) (value / max).coerceAtMost(1f) else 0f

/** Sweep in degrees of each of [values] against [maxValue], where a value at or above it sweeps [sweepAngle]. */
internal fun radialSweeps(values: List<Float>, maxValue: Float, sweepAngle: Float): List<Float> =
    values.map { radialFraction(it, maxValue) * sweepAngle }

/**
 * Index in [rings] of the ring (its band of `thickness` around its radius) under [offset], or null for a tap
 * in a gap, the hole, outside, or outside the angular range [startAngle] .. [startAngle] + [sweepAngle].
 */
internal fun radialRingAt(
    offset: Offset,
    center: Offset,
    rings: List<RadialRing>,
    startAngle: Float = 0f,
    sweepAngle: Float = 360f,
): Int? {
    val r = distanceFrom(offset, center)
    val index = rings.indexOfFirst { abs(r - it.radius) <= it.thickness / 2f }
    if (index < 0) return null
    return index.takeIf { angleInArc(polarAngleOf(offset, center), startAngle, sweepAngle) }
}

/**
 * Screen-reader summary of [items] against [maxValue] with exact values from [format], e.g.
 * `Radial chart, 2 rings. Chrome: 275 of 300 (91.7%). Safari: 200 of 300 (66.7%)`. Without a positive
 * [maxValue] items read `Label: value`. No items gives `Radial chart, no data`.
 */
internal fun radialSemanticsLabel(items: List<RadialItem>, maxValue: Float, format: (Float) -> String): String {
    if (items.isEmpty()) return "Radial chart, no data"
    val noun = if (items.size == 1) "ring" else "rings"
    val body = items.joinToString(separator = ". ") {
        if (maxValue > 0f) {
            "${it.label}: ${format(it.value)} of ${format(maxValue)} (${formatPercent(radialFraction(it.value, maxValue))})"
        } else {
            "${it.label}: ${format(it.value)}"
        }
    }
    return "Radial chart, ${items.size} $noun. $body"
}
