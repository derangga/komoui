package com.komoui.components.charts

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ChartAxisTest {

    private fun isNiceStep(step: Double): Boolean {
        val mantissa = step / 10.0.pow(floor(log10(step)))
        return listOf(1.0, 2.0, 5.0).any { abs(mantissa - it) < 1e-4 }
    }

    private fun assertNiceAxis(axis: NiceAxis) {
        assertTrue(axis.ticks.size >= 2, "ticks: ${axis.ticks}")
        val step = (axis.ticks[1] - axis.ticks[0]).toDouble()
        assertTrue(isNiceStep(step), "step $step is not 1/2/5 x 10^n")
        axis.ticks.zipWithNext().forEach { (a, b) ->
            assertEquals(step, (b - a).toDouble(), step * 1e-4)
        }
    }

    private fun assertClean(axis: NiceAxis) {
        (axis.ticks + axis.domain.start + axis.domain.endInclusive).forEach {
            assertTrue(it.isFinite(), "non-finite value $it")
            // -0.0 == 0f in Kotlin, so compare the raw bits.
            assertTrue(it != 0f || it.toRawBits() == 0f.toRawBits(), "negative zero")
        }
    }

    @Test
    fun positiveDataGivesNiceTicksWithTightTop() {
        for (max in listOf(5f, 7f, 120f, 980f)) {
            val axis = niceAxis(0f, max, 4)
            assertNiceAxis(axis)
            assertEquals(0f, axis.domain.start)
            val step = axis.ticks[1] - axis.ticks[0]
            assertTrue(axis.domain.endInclusive >= max, "top below max for $max")
            assertTrue(axis.domain.endInclusive - step < max, "top wastes a full step for $max")
            assertEquals(axis.ticks.first(), axis.domain.start)
            assertEquals(axis.ticks.last(), axis.domain.endInclusive)
        }
    }

    @Test
    fun knownDomains() {
        assertEquals(0f..5f, niceAxis(0f, 5f, 4).domain)
        assertEquals(0f..8f, niceAxis(0f, 7f, 4).domain)
        assertEquals(0f..120f, niceAxis(0f, 120f, 4).domain)
        assertEquals(0f..1000f, niceAxis(0f, 980f, 4).domain)
    }

    @Test
    fun negativeMinIncludesExactZero() {
        val axis = niceAxis(-75f, 120f, 4)
        assertNiceAxis(axis)
        assertClean(axis)
        assertTrue(0f in axis.ticks)
        assertTrue(axis.domain.start <= -75f && axis.domain.endInclusive >= 120f)
        assertEquals(-100f..150f, axis.domain)
    }

    @Test
    fun allNegativeDataEndsAtZero() {
        val axis = niceAxis(-30f, -10f, 4)
        assertNiceAxis(axis)
        assertClean(axis)
        assertEquals(-30f..0f, axis.domain)
        assertTrue(0f in axis.ticks)
    }

    @Test
    fun fractionalDataSnapsToStepWithoutDrift() {
        val axis = niceAxis(0f, 0.7f, 4)
        assertNiceAxis(axis)
        assertEquals(listOf(0f, 0.2f, 0.4f, 0.6f, 0.8f), axis.ticks)
    }

    @Test
    fun overrideDomainIsExactAndTicksAreInside() {
        val override = 3f..97f
        val axis = niceAxis(0f, 500f, 4, override)
        assertEquals(override, axis.domain)
        assertEquals(listOf(20f, 40f, 60f, 80f), axis.ticks)

        val axis2 = niceAxis(0f, 1f, 4, 0f..5f)
        assertEquals(0f..5f, axis2.domain)
        assertEquals(listOf(0f, 1f, 2f, 3f, 4f, 5f), axis2.ticks)
    }

    @Test
    fun overrideWithNegativeStartHasExactZeroTick() {
        val axis = niceAxis(0f, 1f, 4, -50f..100f)
        assertEquals(-50f..100f, axis.domain)
        assertNiceAxis(axis)
        assertClean(axis)
        assertTrue(0f in axis.ticks)
        assertTrue(axis.ticks.all { it in -50f..100f })
    }

    @Test
    fun degenerateInputsDoNotCrash() {
        val cases = listOf(
            niceAxis(0f, 0f, 4), // all zeros / max == 0 / empty series
            niceAxis(5f, 5f, 4), // single point
            niceAxis(-5f, -5f, 4), // single negative point
            niceAxis(Float.NaN, Float.NaN, 4),
            niceAxis(0f, Float.POSITIVE_INFINITY, 4),
            niceAxis(0f, 10f, 0),
            niceAxis(0f, 10f, -3),
            niceAxis(0f, 10f, Int.MAX_VALUE),
            niceAxis(0f, 10f, 4, 5f..5f),
        )
        cases.forEach { axis ->
            assertClean(axis)
            assertTrue(axis.ticks.isNotEmpty())
        }
        assertEquals(0f..1f, niceAxis(0f, 0f, 4).domain)
        assertEquals(0f..1f, niceAxis(Float.NaN, Float.NaN, 4).domain)
        assertEquals(0f..5f, niceAxis(5f, 5f, 4).domain)
        assertEquals(-5f..0f, niceAxis(-5f, -5f, 4).domain)
    }

    @Test
    fun fitModeExcludesZeroAndHugsTheData() {
        val axis = niceAxis(980f, 1020f, 4, includeZero = false)
        assertNiceAxis(axis)
        assertClean(axis)
        // 5% pad -> 978..1022, step 10, snapped outward.
        assertEquals(970f..1030f, axis.domain)
        assertEquals(listOf(970f, 980f, 990f, 1000f, 1010f, 1020f, 1030f), axis.ticks)
        assertTrue(0f !in axis.domain)
    }

    @Test
    fun includeZeroTrueIsUnchanged() {
        val axis = niceAxis(980f, 1020f, 4, includeZero = true)
        assertEquals(0f..1200f, axis.domain)
        assertEquals(niceAxis(980f, 1020f, 4), axis)
    }

    @Test
    fun fitModeWithNegativeOnlyDataExcludesZero() {
        val axis = niceAxis(-30f, -10f, 4, includeZero = false)
        assertNiceAxis(axis)
        assertClean(axis)
        // pad 1 -> -31..-9, step 5.
        assertEquals(-35f..-5f, axis.domain)
        assertTrue(0f !in axis.domain)
    }

    @Test
    fun fitModeWithZeroSpanPadsAroundTheValue() {
        val axis = niceAxis(5f, 5f, 4, includeZero = false) // pad 10% of |5|
        assertNiceAxis(axis)
        assertClean(axis)
        assertTrue(axis.domain.start < 5f && 5f < axis.domain.endInclusive)
        assertTrue(0f !in axis.domain)

        // All zeros: the padding is clamped at 0 on both sides, so it is the 0..1 fallback.
        assertEquals(0f..1f, niceAxis(0f, 0f, 4, includeZero = false).domain)
        assertEquals(0f..1f, niceAxis(Float.NaN, Float.NaN, 4, includeZero = false).domain)
    }

    @Test
    fun fitModePaddingDoesNotCrossZero() {
        // pad 5 -> clamped to 0..105, step 20 -> 0..120 (not -20..120).
        val nonNegative = niceAxis(0f, 100f, 4, includeZero = false)
        assertNiceAxis(nonNegative)
        assertClean(nonNegative)
        assertEquals(0f..120f, nonNegative.domain)

        val nonPositive = niceAxis(-100f, 0f, 4, includeZero = false)
        assertNiceAxis(nonPositive)
        assertClean(nonPositive)
        assertEquals(-120f..0f, nonPositive.domain)

        // Data that really spans zero is still padded on both sides.
        assertTrue(niceAxis(-1f, 100f, 4, includeZero = false).domain.start < 0f)
    }

    private fun tickLabels(ticks: List<Float>, step: Double) = ticks.map { formatTick(it, step) }

    @Test
    fun formatTickKeepsConsecutiveTicksDistinct() {
        assertEquals(
            listOf("980", "990", "1000", "1010", "1020", "1030"),
            tickLabels(listOf(980f, 990f, 1000f, 1010f, 1020f, 1030f), 10.0),
        )
        assertEquals(
            listOf("0", "0.05", "0.1", "0.15", "0.2"),
            tickLabels(listOf(0f, 0.05f, 0.1f, 0.15f, 0.2f), 0.05),
        )
        assertEquals(
            listOf("1000", "1050", "1100", "1150", "1200"),
            tickLabels(listOf(1000f, 1050f, 1100f, 1150f, 1200f), 50.0),
        )
        assertEquals(listOf("1M", "1.5M", "2M"), tickLabels(listOf(1e6f, 1.5e6f, 2e6f), 500_000.0))
        assertEquals(listOf("-1.5K", "-1K", "-500", "0"), tickLabels(listOf(-1500f, -1000f, -500f, 0f), 500.0))
    }

    @Test
    fun formatTickMatchesDefaultFormatterForNormalRanges() {
        val ticks = niceAxis(0f, 1020f, 4).ticks // 0, 200, ..., 1200
        assertEquals(listOf("0", "200", "400", "600", "800", "1K", "1.2K"), tickLabels(ticks, 200.0))
        assertEquals(ticks.map(::defaultYFormatter), tickLabels(ticks, 200.0))
        assertEquals(defaultYFormatter(1234f), formatTick(1234f, 0.0)) // no usable step -> default
    }

    @Test
    fun overrideBeatsIncludeZeroFalse() {
        val axis = niceAxis(980f, 1020f, 4, 900f..1100f, includeZero = false)
        assertEquals(900f..1100f, axis.domain)
        assertEquals(listOf(900f, 950f, 1000f, 1050f, 1100f), axis.ticks)
        assertEquals(axis, niceAxis(980f, 1020f, 4, 900f..1100f, includeZero = true))
    }

    @Test
    fun niceStepPicksOneTwoFive() {
        assertEquals(1.0, niceStep(1.25), 1e-9)
        assertEquals(2.0, niceStep(1.75), 1e-9)
        assertEquals(50.0, niceStep(40.0), 1e-9)
        assertEquals(0.2, niceStep(0.25), 1e-9)
        assertEquals(1.0, niceStep(0.0), 1e-9)
        assertEquals(1.0, niceStep(Double.NaN), 1e-9)
    }

    @Test
    fun formatterRoundsHalfUpToOneDecimal() {
        assertEquals("3.8", defaultYFormatter(3.75f))
        assertEquals("1.3", defaultYFormatter(1.25f))
        assertEquals("0.5", defaultYFormatter(0.5f))
        assertEquals("1.5", defaultYFormatter(1.5f))
        assertEquals("1", defaultYFormatter(1f))
        assertEquals("0", defaultYFormatter(-0f))
        assertEquals("0", defaultYFormatter(0f))
        assertEquals("-0.5", defaultYFormatter(-0.5f))
        assertEquals("1.5K", defaultYFormatter(1500f))
        assertEquals("2.5M", defaultYFormatter(2_500_000f))
    }

    @Test
    fun valueFormatterKeepsExactValues() {
        assertEquals("1234", formatValue(1234f))
        assertEquals("1234.5", formatValue(1234.5f))
        assertEquals("2500000", formatValue(2_500_000f))
        assertEquals("3.75", formatValue(3.75f))
        assertEquals("-12.5", formatValue(-12.5f))
        assertEquals("0.12", formatValue(0.123f))
        assertEquals("0.004", formatValue(0.004f))
        assertEquals("0", formatValue(0f))
        assertEquals("0", formatValue(-0f))
    }

    @Test
    fun valueFormatterIsDefaultOnlyWithDefaultTickFormatter() {
        assertSame(DefaultValueFormatter, ChartAxisOptions().valueFormatter)
        val custom: (Float) -> String = { "$it%" }
        assertSame(custom, ChartAxisOptions(yLabelFormatter = custom).valueFormatter)
    }

    @Test
    fun xLabelStrideIsOneWhenLabelsFit() {
        assertEquals(1, xLabelStride(widestLabelPx = 30f, slotWidthPx = 60f, minGapPx = 8f)) // 38 <= 60
        assertEquals(1, xLabelStride(widestLabelPx = 52f, slotWidthPx = 60f, minGapPx = 8f)) // 60 == 60
        assertEquals(1, xLabelStride(widestLabelPx = 0f, slotWidthPx = 10f, minGapPx = 8f))
    }

    @Test
    fun xLabelStrideThinsDenseLabels() {
        // 30 labels in 300px -> 10px slots; (40 + 8) / 10 = 4.8 -> every 5th.
        assertEquals(5, xLabelStride(widestLabelPx = 40f, slotWidthPx = 300f / 30, minGapPx = 8f))
        // Exact multiple does not round up: (42 + 8) / 10 = 5.
        assertEquals(5, xLabelStride(widestLabelPx = 42f, slotWidthPx = 10f, minGapPx = 8f))
        // (43 + 8) / 10 = 5.1 -> 6.
        assertEquals(6, xLabelStride(widestLabelPx = 43f, slotWidthPx = 10f, minGapPx = 8f))
    }

    @Test
    fun xLabelStrideIsSafeForDegenerateInput() {
        assertEquals(1, xLabelStride(40f, 0f, 8f))
        assertEquals(1, xLabelStride(40f, -10f, 8f))
        assertEquals(1, xLabelStride(40f, Float.NaN, 8f))
        assertEquals(1, xLabelStride(Float.NaN, 10f, 8f))
        assertEquals(1, xLabelStride(Float.POSITIVE_INFINITY, 10f, 8f))
    }

    @Test
    fun clampLabelLeftKeepsInteriorLabelsCentred() {
        assertEquals(40f, clampLabelLeft(centerX = 50f, labelWidth = 20f, left = 0f, right = 100f))
    }

    @Test
    fun clampLabelLeftKeepsEdgeLabelsInsideThePlot() {
        // Centred would start at -5.
        assertEquals(0f, clampLabelLeft(centerX = 5f, labelWidth = 20f, left = 0f, right = 100f))
        // Centred would end at 105 -> left 85; clamped to 100 - 20.
        assertEquals(80f, clampLabelLeft(centerX = 95f, labelWidth = 20f, left = 0f, right = 100f))
        // Non-zero plot left (y-axis inset).
        assertEquals(40f, clampLabelLeft(centerX = 45f, labelWidth = 20f, left = 40f, right = 140f))
    }

    @Test
    fun clampLabelLeftPinsLabelWiderThanThePlotToLeft() {
        assertEquals(10f, clampLabelLeft(centerX = 60f, labelWidth = 120f, left = 10f, right = 110f))
        assertEquals(10f, clampLabelLeft(centerX = 60f, labelWidth = 100f, left = 10f, right = 110f))
    }

    private fun layout(count: Int, slot: Float, width: Float, stride: Int, minGap: Float = 8f) =
        xLabelLayout(
            centers = List(count) { slot * (it + 0.5f) },
            widths = List(count) { width },
            left = 0f,
            right = slot * count,
            minGap = minGap,
            stride = stride,
        )

    private fun assertNoOverlap(layout: List<Pair<Int, Float>>, width: Float, minGap: Float) {
        layout.zipWithNext().forEach { (a, b) ->
            assertTrue(b.second >= a.second + width + minGap, "labels $a and $b overlap")
        }
    }

    @Test
    fun xLabelLayoutStrideOneIsUnchanged() {
        // 3 slots of 100px, 40px labels: all fit, centred, no clamping.
        val result = layout(count = 3, slot = 100f, width = 40f, stride = 1)
        assertEquals(listOf(0 to 30f, 1 to 130f, 2 to 230f), result)
    }

    @Test
    fun xLabelLayoutSkipsLabelThatCollidesWithClampedFirst() {
        // 11 slots of 10px, 42px labels, stride 5. Label 0 is clamped to [0, 42]; label 5 would
        // start at 34, so it is skipped. Label 10 (centre 105 -> 84) is clamped to 110 - 42 = 68.
        val result = layout(count = 11, slot = 10f, width = 42f, stride = 5)
        assertEquals(listOf(0 to 0f, 10 to 68f), result)
        assertNoOverlap(result, 42f, 8f)
    }

    @Test
    fun xLabelLayoutKeepsLastLabelAndEvictsPrevious() {
        // 26 slots of 10px, 42px labels, stride 5. 0 -> [0, 42]; 5 skipped (34 < 50);
        // 10 -> 84; 15 -> 134 (exactly 126 + 8); 20 -> 184 (right edge 226).
        // 25 is clamped to 260 - 42 = 218 < 226 + 8, so 20 is evicted; 218 >= 176 + 8 keeps 15.
        val result = layout(count = 26, slot = 10f, width = 42f, stride = 5)
        assertEquals(listOf(0 to 0f, 10 to 84f, 15 to 134f, 25 to 218f), result)
        assertNoOverlap(result, 42f, 8f)
    }

    @Test
    fun labelsMatchTickValues() {
        val axis = niceAxis(0f, 1.5f, 3)
        assertEquals(listOf("0", "0.5", "1", "1.5"), axis.ticks.map(::defaultYFormatter))
    }
}
