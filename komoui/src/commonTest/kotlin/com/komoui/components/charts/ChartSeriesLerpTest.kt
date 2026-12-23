package com.komoui.components.charts

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartSeriesLerpTest {

    private fun series(key: String, vararg ys: Float) =
        ChartSeries(key, key.uppercase(), Color.Red, ys.mapIndexed { i, y -> ChartPoint("x$i", y) })

    /** The values on screen [t] of the way from [from] to [to], by series key in [to]'s order. */
    private fun lerp(from: List<ChartSeries>, to: List<ChartSeries>, t: Float): Map<String, List<Float>> {
        val values = lerpValues(from.valuesByKey(), to, t)
        return to.indices.associate { to[it].key to values[it].toList() }
    }

    private fun List<ChartSeries>.valuesByKey() = map { it.key }.zip(seriesValues(this)).toMap()

    @Test
    fun tZeroGivesFromValuesWithToStructure() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f))
        assertEquals(mapOf("a" to listOf(10f, 20f)), lerp(from, to, 0f))
    }

    @Test
    fun tOneEqualsTo() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f), series("b", 1f))
        assertEquals(mapOf("a" to listOf(30f, 40f), "b" to listOf(1f)), lerp(from, to, 1f))
    }

    @Test
    fun midpointIsHalfway() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f))
        assertEquals(listOf(20f, 30f), lerp(from, to, 0.5f)["a"])
    }

    @Test
    fun newSeriesAndNewPointAppearAtTarget() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f, 50f), series("b", 7f, 8f))
        val result = lerp(from, to, 0.5f)
        assertEquals(listOf(20f, 30f, 50f), result["a"])
        assertEquals(listOf(7f, 8f), result["b"])
    }

    @Test
    fun removedSeriesAndPointsAreGone() {
        val from = listOf(series("a", 10f, 20f, 30f), series("b", 5f))
        val to = listOf(series("a", 30f, 40f))
        assertEquals(mapOf("a" to listOf(10f, 20f)), lerp(from, to, 0f))
    }

    @Test
    fun matchesByKeyWhenSeriesOrderChanges() {
        val from = listOf(series("a", 10f), series("b", 100f))
        val to = listOf(series("b", 200f), series("a", 20f))
        val result = lerp(from, to, 0.5f)
        assertEquals(listOf("b", "a"), result.keys.toList())
        assertEquals(listOf(150f), result["b"])
        assertEquals(listOf(15f), result["a"])
    }

    @Test
    fun interruptedTransitionContinuesFromDisplayedValues() {
        val first = listOf(series("a", 0f))
        val second = listOf(series("a", 100f))
        // 50, mid-flight
        val displayed = mapOf("a" to lerpValues(first.valuesByKey(), second, 0.5f).single())
        val third = listOf(series("a", 150f))
        assertEquals(50f, lerpValues(displayed, third, 0f).single().single())
        assertEquals(100f, lerpValues(displayed, third, 0.5f).single().single())
    }
}
