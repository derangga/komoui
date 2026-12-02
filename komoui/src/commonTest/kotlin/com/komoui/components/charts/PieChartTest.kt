package com.komoui.components.charts

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PieChartTest {

    private val fmt: (Float) -> String = { it.toInt().toString() }
    private val center = Offset(100f, 100f)

    private fun slice(label: String, value: Float) = PieSlice(label.lowercase(), label, value, Color.Red)

    private fun assertArc(expectedStart: Float, expectedSweep: Float, arc: PolarArc) {
        assertEquals(expectedStart, arc.start, 1e-3f)
        assertEquals(expectedSweep, arc.sweep, 1e-3f)
    }

    // pieAngles

    @Test
    fun anglesProportionalFromTwelveClockwise() {
        val arcs = pieAngles(listOf(1f, 1f, 2f))
        assertArc(0f, 90f, arcs[0])
        assertArc(90f, 90f, arcs[1])
        assertArc(180f, 180f, arcs[2])
    }

    @Test
    fun anglesSkipNonPositiveAndNonFinite() {
        val arcs = pieAngles(listOf(1f, 0f, -3f, Float.NaN, 1f))
        assertEquals(listOf(180f, 0f, 0f, 0f, 180f), arcs.map { it.sweep })
        assertEquals(180f, arcs[4].start, 1e-3f)
    }

    @Test
    fun emptyAndAllZeroGiveNoSweep() {
        assertEquals(emptyList(), pieAngles(emptyList()))
        val arcs = pieAngles(listOf(0f, -1f), gapDegrees = 5f)
        assertEquals(listOf(0f, 0f), arcs.map { it.sweep })
        assertEquals(false, arcs.any { it.start.isNaN() || it.sweep.isNaN() })
    }

    @Test
    fun sweepsPlusGapsFillTheCircle() {
        val arcs = pieAngles(listOf(1f, 1f), gapDegrees = 20f)
        assertArc(10f, 160f, arcs[0])
        assertArc(190f, 160f, arcs[1])
        val many = pieAngles(listOf(5f, 3f, 2f, 7f), gapDegrees = 4f)
        assertEquals(360f, many.sumOf { it.sweep.toDouble() }.toFloat() + 4 * 4f, 1e-2f)
    }

    @Test
    fun lonelySliceIgnoresGapAndHugeGapIsClamped() {
        assertArc(0f, 360f, pieAngles(listOf(7f), gapDegrees = 30f).single())
        val arcs = pieAngles(listOf(1f, 1f, 1f, 1f), gapDegrees = 1000f)
        assertEquals(45f, arcs[0].sweep, 1e-3f)
        assertEquals(360f, arcs.sumOf { it.sweep.toDouble() }.toFloat() + 4 * 45f, 1e-2f)
    }

    // pieSliceAt

    @Test
    fun hitTestFindsSliceByAngle() {
        val arcs = pieAngles(listOf(1f, 1f))
        assertEquals(0, pieSliceAt(Offset(175f, 100f), center, 100f, 50f, arcs)) // right, 90 degrees
        assertEquals(1, pieSliceAt(Offset(25f, 100f), center, 100f, 50f, arcs)) // left, 270 degrees
        assertEquals(0, pieSliceAt(Offset(100f, 20f), center, 100f, 50f, arcs)) // just clockwise of 12 o'clock
    }

    @Test
    fun hitTestHoleAndOutsideAreNull() {
        val arcs = pieAngles(listOf(1f, 1f))
        assertNull(pieSliceAt(Offset(100f, 130f), center, 100f, 50f, arcs))
        assertNull(pieSliceAt(Offset(220f, 100f), center, 100f, 50f, arcs))
    }

    @Test
    fun hitTestPieCenterCountsAsASlice() {
        val arcs = pieAngles(listOf(1f, 1f))
        assertEquals(0, pieSliceAt(Offset(110f, 100f), center, 100f, 0f, arcs))
    }

    @Test
    fun hitTestGapsAndEmptyAreNull() {
        val arcs = pieAngles(listOf(1f, 1f), gapDegrees = 20f)
        assertNull(pieSliceAt(Offset(100f, 180f), center, 100f, 50f, arcs)) // 180 degrees: between slices
        assertNull(pieSliceAt(Offset(100f, 20f), center, 100f, 50f, arcs)) // 0 degrees: between slices
        assertNull(pieSliceAt(Offset(175f, 100f), center, 100f, 50f, emptyList()))
        assertNull(pieSliceAt(Offset(175f, 100f), center, 100f, 50f, pieAngles(listOf(0f))))
    }

    // pieSemanticsLabel

    @Test
    fun labelListsValuesAndShares() {
        val label = pieSemanticsLabel(listOf(slice("Chrome", 275f), slice("Safari", 200f), slice("Other", 135f)), fmt)
        assertEquals(
            "Pie chart, 3 slices. Chrome: 275 (45.1%). Safari: 200 (32.8%). Other: 135 (22.1%), total 610",
            label,
        )
    }

    @Test
    fun labelSingleSlice() {
        assertEquals("Pie chart, 1 slice. A: 5 (100%), total 5", pieSemanticsLabel(listOf(slice("A", 5f)), fmt))
    }

    @Test
    fun labelSkipsNonPositiveSlices() {
        val label = pieSemanticsLabel(listOf(slice("A", 3f), slice("B", 0f), slice("C", -2f), slice("D", 1f)), fmt)
        assertEquals("Pie chart, 2 slices. A: 3 (75%). D: 1 (25%), total 4", label)
    }

    @Test
    fun labelEmptyAndAllZero() {
        assertEquals("Pie chart, no data", pieSemanticsLabel(emptyList(), fmt))
        assertEquals("Pie chart, no data", pieSemanticsLabel(listOf(slice("A", 0f)), fmt))
    }

    @Test
    fun labelUsesCallerFormatter() {
        val label = pieSemanticsLabel(listOf(slice("A", 3f), slice("B", 1f)), { "$" + it.toInt() })
        assertEquals("Pie chart, 2 slices. A: $3 (75%). B: $1 (25%), total $4", label)
    }
}
