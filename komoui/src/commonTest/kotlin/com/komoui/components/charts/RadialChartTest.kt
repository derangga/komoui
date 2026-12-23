package com.komoui.components.charts

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RadialChartTest {

    private val fmt: (Float) -> String = { it.toInt().toString() }
    private val center = Offset(100f, 100f)

    private fun item(label: String, value: Float) = RadialItem(label.lowercase(), label, value, Color.Red)

    // radialRings

    @Test
    fun ringsStackInwardFromOuterRadius() {
        val rings = radialRings(count = 3, outerRadius = 100f, thickness = 10f, gap = 5f)
        assertEquals(listOf(95f, 80f, 65f), rings.map { it.radius })
        assertEquals(listOf(10f, 10f, 10f), rings.map { it.thickness })
    }

    @Test
    fun ringsShrinkToFitAboveTheHole() {
        val many = radialRings(count = 5, outerRadius = 100f, thickness = 30f, gap = 0f)
        assertEquals(listOf(90f, 70f, 50f, 30f, 10f), many.map { it.radius })
        assertEquals(20f, many[0].thickness, 1e-4f)

        val single = radialRings(count = 1, outerRadius = 100f, thickness = 80f, gap = 0f, innerRadius = 50f)
        assertEquals(RadialRing(radius = 75f, thickness = 50f), single.single())
    }

    @Test
    fun ringsNoneWhenNothingFits() {
        assertEquals(emptyList(), radialRings(0, 100f, 10f, 5f))
        assertEquals(emptyList(), radialRings(2, 0f, 10f, 5f))
        assertEquals(emptyList(), radialRings(2, 100f, 10f, 5f, innerRadius = 100f))
    }

    // radialGeometry

    @Test
    fun geometryFollowsTheChartSize() {
        val g = radialGeometry(Size(204f, 204f), count = 2, inset = 2f, thickness = 10f, gap = 5f, innerRadiusFraction = 0.3f)
        assertEquals(Offset(102f, 102f), g.frame.center)
        assertEquals(listOf(95f, 80f), g.rings.map { it.radius })
        assertEquals(75f, g.holeRadius)
    }

    @Test
    fun geometryKeepsOneTrackWithoutItemsAndNoneWithoutRoom() {
        val empty = radialGeometry(Size(200f, 200f), count = 0, inset = 0f, thickness = 10f, gap = 5f, innerRadiusFraction = 0f)
        assertEquals(1, empty.rings.size)

        val noRoom = radialGeometry(Size.Zero, count = 2, inset = 2f, thickness = 10f, gap = 5f, innerRadiusFraction = 0.3f)
        assertEquals(emptyList(), noRoom.rings)
        assertEquals(0f, noRoom.holeRadius)
    }

    // max, fractions and sweeps

    @Test
    fun maxIsCallerValueElseLargest() {
        assertEquals(200f, radialMaxValue(listOf(50f, 200f, 120f), null))
        assertEquals(500f, radialMaxValue(listOf(50f, 200f), 500f))
        assertEquals(200f, radialMaxValue(listOf(50f, 200f), 0f))
        assertEquals(0f, radialMaxValue(emptyList(), null))
        assertEquals(0f, radialMaxValue(listOf(0f, -4f), null))
    }

    @Test
    fun sweepsAreProportionalAndClamped() {
        assertEquals(listOf(180f, 360f, 360f, 0f, 0f), radialSweeps(listOf(50f, 100f, 200f, -5f, 0f), 100f, 360f))
        assertEquals(listOf(90f, 180f), radialSweeps(listOf(50f, 100f), 100f, 180f))
    }

    @Test
    fun sweepsAreZeroWithoutAPositiveMax() {
        assertEquals(listOf(0f, 0f), radialSweeps(listOf(5f, 0f), 0f, 360f))
        assertEquals(listOf(0f), radialSweeps(listOf(Float.NaN), 100f, 360f))
    }

    // radialRingAt

    private val rings = radialRings(count = 2, outerRadius = 100f, thickness = 10f, gap = 10f) // radii 95 and 75

    @Test
    fun hitTestFindsRingByRadius() {
        assertEquals(0, radialRingAt(Offset(195f, 100f), center, rings))
        assertEquals(1, radialRingAt(Offset(175f, 100f), center, rings))
        assertEquals(1, radialRingAt(Offset(100f, 100f - 78f), center, rings))
    }

    @Test
    fun hitTestGapHoleAndOutsideAreNull() {
        assertNull(radialRingAt(Offset(185f, 100f), center, rings)) // 85: in the gap
        assertNull(radialRingAt(Offset(110f, 100f), center, rings)) // hole
        assertNull(radialRingAt(Offset(210f, 100f), center, rings)) // outside
        assertNull(radialRingAt(Offset(195f, 100f), center, emptyList()))
    }

    @Test
    fun hitTestRespectsAngularRange() {
        // Half circle from 12 o'clock clockwise (right side only).
        assertEquals(0, radialRingAt(Offset(195f, 100f), center, rings, startAngle = 0f, sweepAngle = 180f))
        assertNull(radialRingAt(Offset(5f, 100f), center, rings, startAngle = 0f, sweepAngle = 180f))
    }

    // radialSemanticsLabel

    @Test
    fun labelListsValueMaxAndPercent() {
        val label = radialSemanticsLabel(listOf(item("Chrome", 275f), item("Safari", 200f)), 300f, fmt)
        assertEquals("Radial chart, 2 rings. Chrome: 275 of 300 (91.7%). Safari: 200 of 300 (66.7%)", label)
    }

    @Test
    fun labelSingleRingAndOverMax() {
        assertEquals("Radial chart, 1 ring. A: 400 of 300 (100%)", radialSemanticsLabel(listOf(item("A", 400f)), 300f, fmt))
    }

    @Test
    fun labelWithoutMaxAndEmpty() {
        assertEquals("Radial chart, 1 ring. A: 0", radialSemanticsLabel(listOf(item("A", 0f)), 0f, fmt))
        assertEquals("Radial chart, no data", radialSemanticsLabel(emptyList(), 100f, fmt))
    }
}
