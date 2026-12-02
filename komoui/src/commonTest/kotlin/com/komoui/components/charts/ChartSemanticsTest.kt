package com.komoui.components.charts

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartSemanticsTest {

    private val fmt: (Float) -> String = { it.toInt().toString() }

    private fun series(label: String, vararg points: Pair<String, Float>) =
        ChartSeries(label.lowercase(), label, Color.Red, points.map { ChartPoint(it.first, it.second) })

    @Test
    fun noSeries() {
        assertEquals("Chart, no data", chartSemanticsLabel(emptyList(), fmt))
    }

    @Test
    fun seriesWithoutPoints() {
        assertEquals("Chart, 1 series. Revenue: no data", chartSemanticsLabel(listOf(series("Revenue")), fmt))
    }

    @Test
    fun singlePoint() {
        val label = chartSemanticsLabel(listOf(series("Revenue", "Jan" to 5f)), fmt)
        assertEquals("Chart, 1 series. Revenue: min 5, max 5, latest 5 (Jan)", label)
    }

    @Test
    fun twoSeriesMinMaxAndLatest() {
        val label = chartSemanticsLabel(
            listOf(
                series("Revenue", "Apr" to 10f, "May" to 214f, "Jun" to 100f),
                series("Costs", "Apr" to 7f),
            ),
            fmt,
        )
        assertEquals(
            "Chart, 2 series. Revenue: min 10, max 214, latest 100 (Jun). Costs: min 7, max 7, latest 7 (Apr)",
            label,
        )
    }

    @Test
    fun longerSeriesIsCutToFirstSeriesColumnCount() {
        val label = chartSemanticsLabel(
            listOf(
                series("A", "a" to 1f, "b" to 2f),
                series("B", "a" to 3f, "b" to 4f, "c" to 99f),
            ),
            fmt,
        )
        assertEquals("Chart, 2 series. A: min 1, max 2, latest 2 (b). B: min 3, max 4, latest 4 (b)", label)
    }

    @Test
    fun latestIsLastPointNotMax() {
        val label = chartSemanticsLabel(listOf(series("A", "a" to 9f, "b" to 1f)), fmt)
        assertEquals("Chart, 1 series. A: min 1, max 9, latest 1 (b)", label)
    }

    @Test
    fun negativeValues() {
        val label = chartSemanticsLabel(listOf(series("PnL", "Q1" to -30f, "Q2" to -5f, "Q3" to 12f)), fmt)
        assertEquals("Chart, 1 series. PnL: min -30, max 12, latest 12 (Q3)", label)
    }

    @Test
    fun usesGivenFormatter() {
        val label = chartSemanticsLabel(listOf(series("A", "x" to 1f)), { "${it.toInt()}K" })
        assertEquals("Chart, 1 series. A: min 1K, max 1K, latest 1K (x)", label)
    }

    @Test
    fun stackedAddsTheLatestTotal() {
        val label = chartSemanticsLabel(
            listOf(series("A", "Jan" to 10f, "Feb" to 20f), series("B", "Jan" to 5f, "Feb" to -8f)),
            fmt,
            stacked = true,
        )
        assertEquals(
            "Chart, 2 series. A: min 10, max 20, latest 20 (Feb). B: min -8, max 5, latest -8 (Feb). Stacked, latest total 12 (Feb)",
            label,
        )
    }

    @Test
    fun stackedWithoutPointsHasNoTotal() {
        assertEquals("Chart, 1 series. A: no data", chartSemanticsLabel(listOf(series("A")), fmt, stacked = true))
    }
}
