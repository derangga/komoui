package com.komoui.components.charts

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartSeriesLerpTest {

    private fun series(key: String, vararg ys: Float, color: Color = Color.Red) =
        ChartSeries(key, key.uppercase(), color, ys.mapIndexed { i, y -> ChartPoint("x$i", y) })

    private fun List<ChartSeries>.ys(key: String): List<Float> =
        first { it.key == key }.points.map { it.y }

    @Test
    fun tZeroGivesFromValuesWithToStructure() {
        val from = listOf(series("a", 10f, 20f, color = Color.Red))
        val to = listOf(series("a", 30f, 40f, color = Color.Blue))
        val result = lerpSeries(from, to, 0f)
        assertEquals(listOf(10f, 20f), result.ys("a"))
        assertEquals(Color.Blue, result[0].color)
        assertEquals(to[0].points.map { it.x }, result[0].points.map { it.x })
    }

    @Test
    fun tOneEqualsTo() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f), series("b", 1f))
        assertEquals(to, lerpSeries(from, to, 1f))
    }

    @Test
    fun midpointIsHalfway() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f))
        assertEquals(listOf(20f, 30f), lerpSeries(from, to, 0.5f).ys("a"))
    }

    @Test
    fun newSeriesAndNewPointAppearAtTarget() {
        val from = listOf(series("a", 10f, 20f))
        val to = listOf(series("a", 30f, 40f, 50f), series("b", 7f, 8f))
        val result = lerpSeries(from, to, 0.5f)
        assertEquals(listOf(20f, 30f, 50f), result.ys("a"))
        assertEquals(listOf(7f, 8f), result.ys("b"))
    }

    @Test
    fun removedSeriesAndPointsAreGone() {
        val from = listOf(series("a", 10f, 20f, 30f), series("b", 5f))
        val to = listOf(series("a", 30f, 40f))
        val result = lerpSeries(from, to, 0f)
        assertEquals(listOf("a"), result.map { it.key })
        assertEquals(listOf(10f, 20f), result.ys("a"))
    }

    @Test
    fun matchesByKeyWhenSeriesOrderChanges() {
        val from = listOf(series("a", 10f), series("b", 100f))
        val to = listOf(series("b", 200f), series("a", 20f))
        val result = lerpSeries(from, to, 0.5f)
        assertEquals(listOf("b", "a"), result.map { it.key })
        assertEquals(listOf(150f), result.ys("b"))
        assertEquals(listOf(15f), result.ys("a"))
    }

    @Test
    fun interruptedTransitionContinuesFromDisplayedValues() {
        val first = listOf(series("a", 0f))
        val second = listOf(series("a", 100f))
        val displayed = lerpSeries(first, second, 0.5f) // 50, mid-flight
        val third = listOf(series("a", 150f))
        assertEquals(listOf(50f), lerpSeries(displayed, third, 0f).ys("a"))
        assertEquals(listOf(100f), lerpSeries(displayed, third, 0.5f).ys("a"))
    }
}
