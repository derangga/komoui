package com.komoui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.komoToggleable
import androidx.compose.ui.semantics.Role

/**
 * One legend entry: a colour dot plus [label].
 *
 * @param key Stable identifier, passed to [ChartLegend]'s `onToggle` and matched against
 *   `hiddenKeys`. For chart legends this is the series' [ChartSeries.key].
 */
@Immutable
data class ChartLegendItem(val key: String, val label: String, val color: Color)

/** Where a [ChartLegend] sits relative to its chart. */
enum class ChartLegendPosition {
    /** Above the chart, items in a wrapping row. */
    Top,

    /** Below the chart, items in a wrapping row. */
    Bottom,

    /** Left of the chart (right in right-to-left layouts), items in a column. */
    Start,

    /** Right of the chart (left in right-to-left layouts), items in a column. */
    End,
}

/**
 * Legend of colour-dot + label entries, used by the Bar, Line, Area, Pie and Radial charts and usable on its own.
 *
 * [position] only decides the arrangement of the items: [ChartLegendPosition.Top] and
 * [ChartLegendPosition.Bottom] lay them out in a centred, wrapping row, [ChartLegendPosition.Start] and
 * [ChartLegendPosition.End] in a column. The charts place the legend next to their plot accordingly; if you
 * use it standalone, put it where you want it.
 *
 * Items whose key is in [hiddenKeys] render dimmed and struck through. When [onToggle] is non-null every
 * item is clickable (announced as a checkbox, checked while visible) and calls it with the item's key;
 * the legend holds no state, the caller owns [hiddenKeys]. With `onToggle = null` the legend is static.
 *
 * Colours come from the theme (`mutedForeground` text); the dot is the item's own colour.
 *
 * @param items Entries to show; an empty list draws nothing.
 * @param modifier Applied to the legend container.
 * @param position Arrangement of the items, see above.
 * @param hiddenKeys Keys of items to show as hidden.
 * @param onToggle Called with an item's key when it is clicked, or null for a static legend.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartLegend(
    items: List<ChartLegendItem>,
    modifier: Modifier = Modifier,
    position: ChartLegendPosition = ChartLegendPosition.Bottom,
    hiddenKeys: Set<String> = emptySet(),
    onToggle: ((key: String) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    when (position) {
        ChartLegendPosition.Top, ChartLegendPosition.Bottom -> FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEach { LegendEntry(it, it.key in hiddenKeys, onToggle) }
        }

        ChartLegendPosition.Start, ChartLegendPosition.End -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEach { LegendEntry(it, it.key in hiddenKeys, onToggle) }
        }
    }
}

/** Dimmed alpha of a hidden legend item's dot and label. */
private const val HIDDEN_ITEM_ALPHA = 0.45f

@Composable
private fun LegendEntry(item: ChartLegendItem, hidden: Boolean, onToggle: ((String) -> Unit)?) {
    val shape = RoundedCornerShape(MaterialTheme.radius.sm)
    val interactive = if (onToggle != null) {
        // 32.dp: a sensible tap height for a dense legend row; wider than the dot + label on purpose.
        Modifier
            .defaultMinSize(minHeight = 32.dp)
            .komoToggleable(
                value = !hidden,
                onValueChange = { onToggle(item.key) },
                role = Role.Checkbox,
                shape = shape,
            )
            .padding(horizontal = 6.dp)
    } else Modifier
    Row(
        modifier = interactive.alpha(if (hidden) HIDDEN_ITEM_ALPHA else 1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(10.dp).background(color = item.color, shape = CircleShape))
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.styles.mutedForeground,
            textDecoration = if (hidden) TextDecoration.LineThrough else null,
        )
    }
}

/**
 * Places [legend] next to [content] according to [position]: above for Top, below for Bottom, beside for
 * Start / End, with a 12.dp gap. [content] gets the remaining space (`weight(1f)` for Start / End).
 * [modifier] applies to the whole arrangement. Shared by every chart so position handling lives in one place.
 */
@Composable
internal fun ChartLegendLayout(
    position: ChartLegendPosition,
    legend: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val gap = 12.dp
    when (position) {
        ChartLegendPosition.Top -> Column(modifier) {
            legend()
            Spacer(Modifier.size(gap))
            content()
        }

        ChartLegendPosition.Bottom -> Column(modifier) {
            content()
            Spacer(Modifier.size(gap))
            legend()
        }

        ChartLegendPosition.Start -> Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            legend()
            Spacer(Modifier.size(gap))
            Box(Modifier.weight(1f)) { content() }
        }

        ChartLegendPosition.End -> Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { content() }
            Spacer(Modifier.size(gap))
            legend()
        }
    }
}

/**
 * Series visibility as the charts apply it: [shown] is what the chart draws (and uses for its domain,
 * tooltip and screen-reader summary), [hiddenKeys] and [onToggle] feed the [ChartLegend].
 * [onToggle] is null unless the legend is toggleable.
 */
@Immutable
internal class VisibleSeries(
    val shown: List<ChartSeries>,
    val hiddenKeys: Set<String>,
    val onToggle: ((String) -> Unit)?,
)

/** Hidden series keys of one chart; survives recomposition through `remember`. */
@Stable
private class HiddenKeysState {
    var keys by mutableStateOf(emptySet<String>())
}

/**
 * [series] without the hidden ones (hidden state is remembered, and only changes through
 * [VisibleSeries.onToggle], which exists only when [toggleable]). Falls back to all of [series] if the
 * hidden keys would leave nothing, so a chart never ends up empty; see [toggleHiddenKey].
 */
@Composable
internal fun rememberVisibleSeries(series: List<ChartSeries>, toggleable: Boolean): VisibleSeries {
    val state = remember { HiddenKeysState() }
    val hidden = if (toggleable) state.keys else emptySet()
    val shown = remember(series, hidden) { visibleSeries(series, hidden) }
    val allKeys = remember(series) { series.map { it.key } }
    val onToggle: ((String) -> Unit)? = remember(state, allKeys, toggleable) {
        val toggle: (String) -> Unit = { key -> state.keys = toggleHiddenKey(state.keys, key, allKeys) }
        if (toggleable) toggle else null
    }
    return VisibleSeries(shown, hidden, onToggle)
}

/** [series] minus those whose key is in [hidden]; all of [series] when that would leave none. */
internal fun visibleSeries(series: List<ChartSeries>, hidden: Set<String>): List<ChartSeries> =
    if (hidden.isEmpty()) series else series.filter { it.key !in hidden }.ifEmpty { series }

/**
 * [hidden] after toggling [key]: shown again if it was hidden, hidden otherwise, except that hiding the
 * last visible one of [allKeys] is refused (returns [hidden] unchanged), so at least one series stays
 * visible. Keys not in [allKeys] don't count as visible.
 */
internal fun toggleHiddenKey(hidden: Set<String>, key: String, allKeys: List<String>): Set<String> {
    if (key in hidden) return hidden - key
    val stillVisible = allKeys.count { it != key && it !in hidden }
    return if (stillVisible > 0) hidden + key else hidden
}

/** [ChartLegendItem]s of [series], in order. */
internal fun legendItems(series: List<ChartSeries>): List<ChartLegendItem> =
    series.map { ChartLegendItem(it.key, it.label, it.color) }

/**
 * Wraps a chart with its legend: with [showLegend] false just calls [content] with [modifier]; otherwise
 * lays [ChartLegend] out next to it via [ChartLegendLayout] and gives [content] the remaining space.
 * The legend lists every one of [series], hidden ones dimmed, not just the visible ones.
 */
@Composable
internal fun ChartWithLegend(
    series: List<ChartSeries>,
    visibility: VisibleSeries,
    showLegend: Boolean,
    position: ChartLegendPosition,
    modifier: Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    if (!showLegend) {
        content(modifier)
        return
    }
    val items = remember(series) { legendItems(series) }
    ChartLegendLayout(
        position = position,
        legend = { ChartLegend(items, position = position, hiddenKeys = visibility.hiddenKeys, onToggle = visibility.onToggle) },
        modifier = modifier.fillMaxWidth(),
    ) { content(Modifier) }
}
