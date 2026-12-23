package com.komoui.components.charts

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BarLayoutTest {

    private fun series(key: String, vararg ys: Float, color: Color = Color.Red) =
        ChartSeries(key, key.uppercase(), color, ys.mapIndexed { i, y -> ChartPoint("c$i", y) })

    private fun assertNear(expected: Float, actual: Float) =
        assertTrue(abs(expected - actual) < 1e-3f, "expected $expected but was $actual")

    // Three categories with mixed signs:
    //   c0: A +10, B +20, C -4   c1: A -5, B +15, C -10   c2: A 0, B +7, C +3
    private val mixed = listOf(
        series("a", 10f, -5f, 0f),
        series("b", 20f, 15f, 7f),
        series("c", -4f, -10f, 3f),
    )

    @Test
    fun positivesStackUpAndNegativesStackDownSeparately() {
        val col = stackedSegments(mixed, 0)
        assertEquals(
            listOf(
                StackSegment(0, 0f, 10f, false),
                StackSegment(1, 10f, 30f, true),
                StackSegment(2, 0f, -4f, true),
            ),
            col.segments,
        )
        assertEquals(30f, col.positiveTotal)
        assertEquals(-4f, col.negativeTotal)
        assertEquals(26f, col.total)
    }

    @Test
    fun negativeStackStartsFromZeroNotFromThePositives() {
        val col = stackedSegments(mixed, 1)
        assertEquals(
            listOf(
                StackSegment(0, 0f, -5f, false),
                StackSegment(1, 0f, 15f, true),
                StackSegment(2, -5f, -15f, true),
            ),
            col.segments,
        )
        assertEquals(15f, col.positiveTotal)
        assertEquals(-15f, col.negativeTotal)
        assertEquals(0f, col.total)
    }

    @Test
    fun zeroValueIsAZeroLengthSegmentAndNeverOuter() {
        val col = stackedSegments(mixed, 2)
        assertEquals(StackSegment(0, 0f, 0f, false), col.segments[0])
        assertEquals(StackSegment(1, 0f, 7f, false), col.segments[1])
        assertEquals(StackSegment(2, 7f, 10f, true), col.segments[2])
    }

    @Test
    fun missingPointsAndNonFiniteValuesDoNotBreakTheStack() {
        val s = listOf(series("a", 5f, Float.NaN), series("b", 3f))
        val col = stackedSegments(s, 1)
        assertEquals(listOf(StackSegment(0, 0f, 0f, false)), col.segments)
        assertEquals(0f, col.total)
        assertEquals(listOf(StackSegment(0, 0f, 5f, false), StackSegment(1, 5f, 8f, true)), stackedSegments(s, 0).segments)
    }

    @Test
    fun noSeriesIsAnEmptyStack() {
        assertEquals(StackedColumn(emptyList(), 0f, 0f), stackedSegments(emptyList(), 0))
    }

    @Test
    fun stackedDomainValuesAreTheNegativeAndPositiveHeightsPerCategory() {
        assertEquals(listOf(-4f, 30f, -15f, 15f, 0f, 10f), stackedDomainValues(mixed, 3))
        assertEquals(emptyList(), stackedDomainValues(emptyList(), 0))
    }

    @Test
    fun stackedAxisFitsTheTallestStack() {
        // Single values span -10..20, but the stacks span -15..30.
        assertEquals(-20f..30f, valueAxis(mixed, stacked = true, override = null, tickCount = 4, includeZero = true).domain)
        assertEquals(-10f..20f, valueAxis(mixed, stacked = false, override = null, tickCount = 4, includeZero = true).domain)
    }

    @Test
    fun stackedAxisHonoursTheDomainOverride() {
        val axis = valueAxis(mixed, stacked = true, override = 0f..100f, tickCount = 4, includeZero = true)
        assertEquals(0f..100f, axis.domain)
    }

    @Test
    fun axisOfNoDataIsTheDegenerateDefault() {
        assertEquals(0f..1f, valueAxis(emptyList(), stacked = true, override = null, tickCount = 4, includeZero = true).domain)
    }

    @Test
    fun columnTotalsAreTheNetSums() {
        assertEquals(listOf(26f, 0f, 10f), columnTotals(mixed, 3))
    }

    @Test
    fun columnCountIsTheFirstSeriesPointCount() {
        assertEquals(3, columnCountOf(mixed))
        assertEquals(0, columnCountOf(emptyList()))
    }

    @Test
    fun groupedBarsSplitTheGroupAndStartAtTheBaseline() {
        val s = listOf(series("a", 10f, color = Color.Red), series("b", -5f, color = Color.Blue))
        // Slot 100..200 on the category axis; value axis flipped: px(v) = 200 - v (baseline at 200).
        val specs = barSpecsForSlot(s, 0, false, 100f, 100f, 0.5f) { 200f - it }
        assertEquals(2, specs.size)
        // Group is 50 wide (125..175), 25 per series, with 8% padding each side of a bar.
        assertNear(127f, specs[0].cross)
        assertNear(21f, specs[0].thickness)
        assertEquals(200f, specs[0].start)
        assertEquals(190f, specs[0].end)
        assertTrue(specs[0].positive)
        assertEquals(Color.Red, specs[0].color)
        assertNear(152f, specs[1].cross)
        assertEquals(205f, specs[1].end)
        assertTrue(!specs[1].positive)
        assertTrue(specs[0].roundEnd && specs[1].roundEnd)
        assertEquals(listOf(0, 1), specs.map { it.seriesIndex })
    }

    @Test
    fun groupedBarsSkipSeriesWithoutAPointInTheColumn() {
        val s = listOf(series("a", 1f), series("b", 1f, 2f))
        val specs = barSpecsForSlot(s, 1, false, 0f, 100f, 1f) { it }
        assertEquals(listOf(1), specs.map { it.seriesIndex })
    }

    @Test
    fun stackedSpecsShareTheFullBarAndRoundOnlyTheOuterEnds() {
        val s = listOf(series("a", 10f, color = Color.Red), series("b", -5f, color = Color.Blue), series("c", 4f, color = Color.Green))
        val specs = barSpecsForSlot(s, 0, true, 100f, 100f, 0.5f) { 200f - it }
        assertEquals(3, specs.size)
        for (spec in specs) {
            assertNear(125f, spec.cross)
            assertNear(50f, spec.thickness)
        }
        // a: 0..10 is no longer outermost once c stacks on it; c: 10..14 is.
        assertEquals(listOf(false, true, true), specs.map { it.roundEnd })
        assertEquals(200f, specs[0].start)
        assertEquals(190f, specs[0].end)
        assertEquals(205f, specs[1].end)
        assertTrue(!specs[1].positive)
        assertEquals(190f, specs[2].start)
        assertEquals(186f, specs[2].end)
        assertEquals(listOf(Color.Red, Color.Blue, Color.Green), specs.map { it.color })
    }

    @Test
    fun tooltipListsEverySeriesWithAPointThere() {
        val s = listOf(series("a", 1f, 2f, color = Color.Red), series("b", 3f, color = Color.Blue))
        val fmt: (Float) -> String = { it.toInt().toString() }
        assertEquals(
            listOf(TooltipEntry("A", "2", Color.Red)),
            tooltipEntries(s, 1, fmt),
        )
        assertEquals(2, tooltipEntries(s, 0, fmt).size)
    }

    @Test
    fun displayedValuesReplaceTheDataValues() {
        val s = listOf(series("a", 10f), series("b", 20f))
        val values = listOf(floatArrayOf(1f), floatArrayOf(-2f))
        assertEquals(1f, stackedSegments(s, 0, values).positiveTotal)
        assertEquals(-2f, stackedSegments(s, 0, values).negativeTotal)
        assertEquals(listOf(1f, -2f), barSpecsForSlot(s, 0, false, 0f, 100f, 1f, values) { it }.map { it.end })
    }

    // Horizontal layout geometry.

    private val insets = PlotInsets(left = 50f, top = 10f, bottom = 20f)

    @Test
    fun horizontalPlotRectLeavesTheInsets() {
        assertEquals(Rect(50f, 10f, 370f, 180f), horizontalPlotRect(Size(400f, 200f), insets, right = 30f))
    }

    @Test
    fun horizontalGeometryMapsValuesLeftToRightAndRowsTopToBottom() {
        val geo = assertNotNull(
            horizontalGeometryOrNull(Size(400f, 200f), insets, 30f, -10f..30f, 4, mixed),
        )
        assertEquals(50f, geo.xFor(-10f))
        assertEquals(130f, geo.xFor(0f))
        assertEquals(370f, geo.xFor(30f))
        assertEquals(42.5f, geo.slotHeight)
        assertEquals(10f, geo.rowTop(0))
        assertEquals(52.5f, geo.rowTop(1))
        assertEquals(73.75f, geo.rowCenter(1))
    }

    @Test
    fun horizontalGeometryIsNullWithNothingToDraw() {
        assertNull(horizontalGeometryOrNull(Size(400f, 200f), insets, 30f, 0f..10f, 0, mixed))
        assertNull(horizontalGeometryOrNull(Size(400f, 200f), insets, 30f, 0f..10f, 3, emptyList()))
        assertNull(horizontalGeometryOrNull(Size(400f, 200f), insets, 30f, 5f..5f, 3, mixed))
    }

    @Test
    fun rowsArePickedAlongTheVerticalAxis() {
        // Plot top 10, height 170, 4 rows of 42.5.
        assertEquals(0, columnAt(30f, 10f, 170f, 4))
        assertEquals(1, columnAt(60f, 10f, 170f, 4))
        assertEquals(3, columnAt(179f, 10f, 170f, 4))
    }
}
