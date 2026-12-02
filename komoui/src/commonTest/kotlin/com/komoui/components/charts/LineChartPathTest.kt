package com.komoui.components.charts

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LineChartPathTest {

    private val eps = 1e-4f

    private fun pts(vararg ys: Float, dx: Float = 10f) =
        ys.mapIndexed { i, y -> Offset(i * dx, y) }

    private fun assertWithinSegments(points: List<Offset>) {
        val cps = monotoneControlPoints(points)
        assertEquals(points.size - 1, cps.size)
        cps.forEachIndexed { i, (c1, c2) ->
            val lo = minOf(points[i].y, points[i + 1].y) - eps
            val hi = maxOf(points[i].y, points[i + 1].y) + eps
            assertTrue(c1.y in lo..hi, "c1.y ${c1.y} outside [$lo, $hi] at segment $i")
            assertTrue(c2.y in lo..hi, "c2.y ${c2.y} outside [$lo, $hi] at segment $i")
        }
    }

    @Test
    fun spikeSeriesStaysWithinDataRange() {
        val points = pts(0f, 0f, 100f, 0f, 0f)
        assertWithinSegments(points)
        monotoneControlPoints(points).forEach { (c1, c2) ->
            assertTrue(c1.y >= -eps && c1.y <= 100f + eps)
            assertTrue(c2.y >= -eps && c2.y <= 100f + eps)
        }
    }

    @Test
    fun sharpAndMixedSeriesStayWithinSegmentRange() {
        assertWithinSegments(pts(0f, 1f, 100f, 101f, 0f, 50f, 50f, 3f))
        assertWithinSegments(pts(5f, 1f, 9f, 2f, 8f))
    }

    @Test
    fun flatNeighboursProduceFlatSegment() {
        val cps = monotoneControlPoints(pts(0f, 0f, 100f, 0f, 0f))
        // First and last segments connect equal ys.
        assertEquals(0f, cps.first().first.y, eps)
        assertEquals(0f, cps.first().second.y, eps)
        assertEquals(0f, cps.last().first.y, eps)
        assertEquals(0f, cps.last().second.y, eps)
    }

    @Test
    fun localExtremaHaveZeroSlope() {
        val points = pts(0f, 100f, 0f)
        val cps = monotoneControlPoints(points)
        // Peak at index 1: incoming c2 and outgoing c1 sit at the peak's y.
        assertEquals(100f, cps[0].second.y, eps)
        assertEquals(100f, cps[1].first.y, eps)
    }

    @Test
    fun nonUniformSpacingStaysWithinRangeAndInsideSegmentX() {
        val points = listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(50f, 100f), Offset(52f, 0f), Offset(100f, 0f))
        assertWithinSegments(points)
        monotoneControlPoints(points).forEachIndexed { i, (c1, c2) ->
            assertTrue(c1.x >= points[i].x && c1.x <= points[i + 1].x)
            assertTrue(c2.x >= points[i].x && c2.x <= points[i + 1].x)
        }
    }

    @Test
    fun twoPointsGiveStraightLine() {
        val points = pts(0f, 30f)
        val (c1, c2) = monotoneControlPoints(points).single()
        assertEquals(10f, c1.y, eps)
        assertEquals(20f, c2.y, eps)
    }

    @Test
    fun emptyAndSinglePointDoNotCrash() {
        assertTrue(monotoneControlPoints(emptyList()).isEmpty())
        assertTrue(monotoneControlPoints(pts(5f)).isEmpty())
    }

    @Test
    fun nonUniformSameSignSlopesUseDxWeightedTangent() {
        // h = [1, 49], s = [10, 10/49]; interior m = 2 * min(|s0|, |s1|, 0.5|p|) = 20/49.
        val points = listOf(Offset(0f, 0f), Offset(1f, 10f), Offset(50f, 20f))
        assertWithinSegments(points)
        val cps = monotoneControlPoints(points)
        assertEquals(10f - 20f / 49f / 3f, cps[0].second.y, 1e-3f)
        assertEquals(10f + 20f / 49f * 49f / 3f, cps[1].first.y, 1e-3f)
        cps.forEachIndexed { i, (c1, c2) ->
            assertTrue(c1.x >= points[i].x && c1.x <= points[i + 1].x)
            assertTrue(c2.x >= points[i].x && c2.x <= points[i + 1].x)
        }
    }
}
