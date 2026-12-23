package com.komoui.utils

import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals

class TimeUtilsTest {

    private val march = YearMonth(2024, Month.MARCH)

    @Test
    fun plusMonthsMovesForwardBackwardAndNotAtAll() {
        assertEquals(YearMonth(2024, Month.JUNE), march.plusMonths(3))
        assertEquals(march, march.plusMonths(0))
        assertEquals(YearMonth(2024, Month.JANUARY), march.plusMonths(-2))
    }

    @Test
    fun plusMonthsCrossesYears() {
        assertEquals(YearMonth(2025, Month.JANUARY), YearMonth(2024, Month.DECEMBER).plusMonths(1))
        assertEquals(YearMonth(2022, Month.DECEMBER), march.plusMonths(-15))
    }

    @Test
    fun minusMonthsIsTheInverseOfPlusMonths() {
        assertEquals(YearMonth(2023, Month.NOVEMBER), march.minusMonths(4))
        assertEquals(YearMonth(2024, Month.MAY), march.minusMonths(-2))
        assertEquals(march, march.plusMonths(14).minusMonths(14))
    }

    @Test
    fun lengthOfMonthCountsTheDaysInTheMonth() {
        assertEquals(31, YearMonth(2024, Month.JANUARY).lengthOfMonth())
        assertEquals(29, YearMonth(2024, Month.FEBRUARY).lengthOfMonth())
        assertEquals(28, YearMonth(2023, Month.FEBRUARY).lengthOfMonth())
        assertEquals(30, YearMonth(2024, Month.APRIL).lengthOfMonth())
        assertEquals(31, YearMonth(2024, Month.DECEMBER).lengthOfMonth())
    }
}
