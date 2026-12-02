package com.komoui.components.charts

import androidx.compose.ui.geometry.Offset
import kotlin.math.floor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChartDecimationTest {

    @Test
    fun fewPointsAreUnchanged() {
        val points = List(5) { Offset(it * 10f, (it * 3 % 4).toFloat()) }
        assertEquals(points, decimateMinMax(points, bucketWidthPx = 2f))
    }

    @Test
    fun emptyAndSinglePointAreUnchanged() {
        assertEquals(emptyList<Offset>(), decimateMinMax(emptyList(), 2f))
        val one = listOf(Offset(3f, 4f))
        assertEquals(one, decimateMinMax(one, 2f))
    }

    @Test
    fun denseSeriesKeepsFirstMinMaxLastPerBucket() {
        // 1000 points over 99.9px, 1px buckets (100 buckets, 10 points each).
        val points = List(1000) { Offset(it * 0.1f, (it * 37 % 101).toFloat()) }
        val out = decimateMinMax(points, bucketWidthPx = 1f)

        assertTrue(out.size < points.size)
        assertEquals(points.first(), out.first())
        assertEquals(points.last(), out.last())
        assertEquals(points.minOf { it.y }, out.minOf { it.y })
        assertEquals(points.maxOf { it.y }, out.maxOf { it.y })
        for (i in 1 until out.size) assertTrue(out[i].x > out[i - 1].x, "x order at $i")
        out.groupBy { floor(it.x) }.forEach { (bucket, kept) ->
            assertTrue(kept.size <= 4, "bucket $bucket kept ${kept.size}")
        }
    }

    @Test
    fun bucketKeepsFirstPeakTroughLastInIndexOrder() {
        val ys = listOf(1f, 2f, 9f, 3f, -9f, 4f)
        val points = ys.mapIndexed { i, y -> Offset(i * 0.1f, y) } // all in one 1px bucket
        assertEquals(listOf(1f, 9f, -9f, 4f), decimateMinMax(points, 1f).map { it.y })
    }

    @Test
    fun decimateForPlotOnlyReducesBeyondOnePointPerBucket() {
        val sparse = List(50) { Offset(it * 4f, it.toFloat()) }
        assertEquals(sparse, decimateForPlot(sparse, plotWidth = 200f)) // 50 <= 200 / 2
        val dense = List(1000) { Offset(it * 0.2f, (it % 7).toFloat()) }
        assertTrue(decimateForPlot(dense, plotWidth = 200f).size < dense.size)
    }
}
