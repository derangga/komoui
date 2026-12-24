package com.komoui.components

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarTest {

    private fun d(y: Int, m: Int, day: Int) = LocalDate(y, m, day)

    // --- leap years / month length ---

    @Test
    fun leapYearFollowsGregorianRules() {
        assertTrue(isLeapYear(2024))
        assertFalse(isLeapYear(2023))
        assertFalse(isLeapYear(1900)) // divisible by 100, not by 400
        assertTrue(isLeapYear(2000)) // divisible by 400
        assertFalse(isLeapYear(2100))
    }

    @Test
    fun monthLengths() {
        assertEquals(31, Month.JANUARY.length(false))
        assertEquals(28, Month.FEBRUARY.length(false))
        assertEquals(29, Month.FEBRUARY.length(true))
        assertEquals(30, Month.APRIL.length(false))
        assertEquals(30, Month.JUNE.length(false))
        assertEquals(30, Month.SEPTEMBER.length(false))
        assertEquals(30, Month.NOVEMBER.length(false))
        assertEquals(31, Month.DECEMBER.length(false))
        assertEquals(365, Month.entries.sumOf { it.length(false) })
        assertEquals(366, Month.entries.sumOf { it.length(true) })
    }

    @Test
    fun yearMonthLengthOfMonthUsesLeapYear() {
        assertEquals(29, YearMonth(2024, Month.FEBRUARY).lengthOfMonth())
        assertEquals(28, YearMonth(2023, Month.FEBRUARY).lengthOfMonth())
    }

    // --- weekday index ---

    @Test
    fun sundayStartIndex() {
        assertEquals(0, DayOfWeek.SUNDAY.indexInWeek(DayOfWeek.SUNDAY))
        assertEquals(1, DayOfWeek.MONDAY.indexInWeek(DayOfWeek.SUNDAY))
        assertEquals(6, DayOfWeek.SATURDAY.indexInWeek(DayOfWeek.SUNDAY))
    }

    @Test
    fun everyStartDayPutsEachDateInItsWeekdayColumn() {
        for (first in DayOfWeek.entries) {
            val dates = calendarGridDates(YearMonth(2024, Month.MARCH), first)
            assertEquals(0, dates.size % 7)
            dates.forEachIndexed { i, date -> assertEquals(i % 7, date.dayOfWeek.indexInWeek(first)) }
        }
    }

    // --- month navigation ---

    @Test
    fun plusMonthsRollsOverYear() {
        assertEquals(YearMonth(2025, Month.JANUARY), YearMonth(2024, Month.DECEMBER).plusMonths(1))
        assertEquals(YearMonth(2026, Month.FEBRUARY), YearMonth(2024, Month.DECEMBER).plusMonths(14))
    }

    @Test
    fun minusMonthsRollsBackYear() {
        assertEquals(YearMonth(2023, Month.DECEMBER), YearMonth(2024, Month.JANUARY).minusMonths(1))
        assertEquals(YearMonth(2022, Month.NOVEMBER), YearMonth(2024, Month.JANUARY).minusMonths(14))
    }

    @Test
    fun plusAndMinusZeroAreNoOps() {
        val ym = YearMonth(2024, Month.MARCH)
        assertEquals(ym, ym.plusMonths(0))
        assertEquals(ym, ym.minusMonths(0))
    }

    @Test
    fun withMonthAndYearReplaceOneField() {
        val ym = YearMonth(2024, Month.MARCH)
        assertEquals(YearMonth(2024, Month.JULY), ym.withMonth(7))
        assertEquals(YearMonth(1999, Month.MARCH), ym.withYear(1999))
        assertEquals(YearMonth(2024, Month.MARCH), YearMonth.from(d(2024, 3, 31)))
    }

    // --- grid shape ---

    private fun cells(ym: YearMonth): Int =
        calendarCellCount(ym.atDay(1).dayOfWeek.indexInWeek(DayOfWeek.SUNDAY), ym.lengthOfMonth())

    @Test
    fun cellCountIsAlwaysWholeWeeks() {
        for (month in Month.entries) {
            val count = cells(YearMonth(2024, month))
            assertEquals(0, count % 7)
            assertTrue(count in 28..42)
        }
    }

    @Test
    fun februaryStartingOnSundayInCommonYearFitsFourRows() {
        // Feb 2015: Sunday start, 28 days.
        assertEquals(28, cells(YearMonth(2015, Month.FEBRUARY)))
    }

    @Test
    fun longMonthStartingLateNeedsSixRows() {
        // Mar 2024 starts on Friday (index 5) with 31 days: 5 + 31 = 36 -> 42 cells.
        assertEquals(42, cells(YearMonth(2024, Month.MARCH)))
    }

    @Test
    fun cellCountExactMultipleDoesNotAddRow() {
        assertEquals(35, calendarCellCount(4, 31))
        assertEquals(35, calendarCellCount(0, 35))
        assertEquals(42, calendarCellCount(0, 36))
    }

    @Test
    fun gridDatesPadWholeWeeksWithNeighbouringMonths() {
        // Mar 2024 starts on a Friday and needs six rows.
        val dates = calendarGridDates(YearMonth(2024, Month.MARCH))
        assertEquals(42, dates.size)
        assertEquals(d(2024, 2, 25), dates.first())
        assertEquals(d(2024, 3, 1), dates[5])
        assertEquals(d(2024, 4, 6), dates.last())
    }

    @Test
    fun gridDatesCrossYearBoundaries() {
        // Jan 2023 starts on a Sunday; Dec 2024 ends mid-week and pads into 2025.
        assertEquals(d(2023, 1, 1), calendarGridDates(YearMonth(2023, Month.JANUARY)).first())
        assertEquals(d(2025, 1, 4), calendarGridDates(YearMonth(2024, Month.DECEMBER)).last())
    }

    @Test
    fun mondayAndSaturdayStartsShiftLeadingDays() {
        val march = YearMonth(2024, Month.MARCH) // starts on a Friday

        assertEquals(4, DayOfWeek.FRIDAY.indexInWeek(DayOfWeek.MONDAY))
        val monday = calendarGridDates(march, DayOfWeek.MONDAY)
        assertEquals(35, monday.size)
        assertEquals(d(2024, 2, 26), monday.first())

        assertEquals(6, DayOfWeek.FRIDAY.indexInWeek(DayOfWeek.SATURDAY))
        val saturday = calendarGridDates(march, DayOfWeek.SATURDAY)
        assertEquals(42, saturday.size)
        assertEquals(d(2024, 2, 24), saturday.first())
    }

    @Test
    fun monthStartingOnTheFirstDayOfWeekHasNoLeadingDays() {
        // Jun 2026 starts on a Monday, Aug 2026 on a Saturday.
        val june = calendarGridDates(YearMonth(2026, Month.JUNE), DayOfWeek.MONDAY)
        assertEquals(d(2026, 6, 1), june.first())
        assertEquals(35, june.size)
        val august = calendarGridDates(YearMonth(2026, Month.AUGUST), DayOfWeek.SATURDAY)
        assertEquals(d(2026, 8, 1), august.first())
        assertEquals(35, august.size)
    }

    // --- picker lists ---

    @Test
    fun pickerOpensAtSelectionOrTop() {
        assertEquals(2, initialListIndex(listOf(10, 20, 30), 30))
        assertEquals(0, initialListIndex(listOf(10, 20, 30), 10))
        assertEquals(0, initialListIndex(listOf(10, 20, 30), 99))
    }

    // --- date selection bounds ---

    @Test
    fun allModeAcceptsAnyDate() {
        val today = d(2024, 6, 15)
        assertTrue(isDateSelectable(d(1990, 1, 1), today, DateSelectionMode.All))
        assertTrue(isDateSelectable(d(2100, 1, 1), today, DateSelectionMode.All))
    }

    @Test
    fun pastOrTodayIncludesTodayButNotTomorrow() {
        val today = d(2024, 6, 15)
        assertTrue(isDateSelectable(d(2024, 6, 14), today, DateSelectionMode.PastOrToday))
        assertTrue(isDateSelectable(today, today, DateSelectionMode.PastOrToday))
        assertFalse(isDateSelectable(d(2024, 6, 16), today, DateSelectionMode.PastOrToday))
    }

    @Test
    fun futureOrTodayIncludesTodayButNotYesterday() {
        val today = d(2024, 6, 15)
        assertFalse(isDateSelectable(d(2024, 6, 14), today, DateSelectionMode.FutureOrToday))
        assertTrue(isDateSelectable(today, today, DateSelectionMode.FutureOrToday))
        assertTrue(isDateSelectable(d(2024, 6, 16), today, DateSelectionMode.FutureOrToday))
    }

    // --- range selection ---

    @Test
    fun firstClickStartsOpenRangeOnThatDay() {
        val s = RangeSelectionState().afterClick(d(2024, 6, 10))
        assertEquals(RangeSelectionState(d(2024, 6, 10), d(2024, 6, 10), false), s)
    }

    @Test
    fun secondLaterClickCompletesRange() {
        val s = RangeSelectionState().afterClick(d(2024, 6, 10)).afterClick(d(2024, 6, 20))
        assertEquals(RangeSelectionState(d(2024, 6, 10), d(2024, 6, 20), true), s)
    }

    @Test
    fun secondEarlierClickSwapsEnds() {
        val s = RangeSelectionState().afterClick(d(2024, 6, 10)).afterClick(d(2024, 6, 3))
        assertEquals(RangeSelectionState(d(2024, 6, 3), d(2024, 6, 10), true), s)
    }

    @Test
    fun secondClickOnSameDayGivesSingleDayCompleteRange() {
        val s = RangeSelectionState().afterClick(d(2024, 6, 10)).afterClick(d(2024, 6, 10))
        assertEquals(RangeSelectionState(d(2024, 6, 10), d(2024, 6, 10), true), s)
    }

    @Test
    fun clickAfterCompleteRangeStartsANewOne() {
        val done = RangeSelectionState(d(2024, 6, 3), d(2024, 6, 10), true)
        assertEquals(RangeSelectionState(d(2024, 7, 1), d(2024, 7, 1), false), done.afterClick(d(2024, 7, 1)))
    }

    @Test
    fun defaultStateIsEmptyAndIncomplete() {
        val s = RangeSelectionState()
        assertNull(s.start)
        assertNull(s.end)
        assertFalse(s.complete)
    }

    // --- two-month range layout ---

    private val jan = YearMonth(2026, Month.JANUARY)
    private val dec = YearMonth(2025, Month.DECEMBER)

    @Test
    fun paddingDaysOfTheOtherVisibleMonthAreBlank() {
        val visible = listOf(dec, jan)
        assertTrue(isShownInOtherMonth(d(2026, 1, 2), dec, visible))
        assertTrue(isShownInOtherMonth(d(2025, 12, 30), jan, visible))
        assertFalse(isShownInOtherMonth(d(2025, 12, 30), dec, visible))
        assertFalse(isShownInOtherMonth(d(2025, 11, 30), dec, visible))
        assertFalse(isShownInOtherMonth(d(2026, 1, 2), dec, listOf(dec)))
    }

    @Test
    fun pickingADayMovesOnlyAsFarAsNeeded() {
        val feb = YearMonth(2026, Month.FEBRUARY)
        assertEquals(jan, firstMonthShowing(d(2026, 1, 31), jan, 2))
        assertEquals(jan, firstMonthShowing(d(2026, 2, 28), jan, 2))
        assertEquals(feb, firstMonthShowing(d(2026, 3, 1), jan, 2))
        assertEquals(dec, firstMonthShowing(d(2025, 12, 31), jan, 2))
        // One month: always the picked day's month.
        assertEquals(feb, firstMonthShowing(d(2026, 2, 1), jan, 1))
        assertEquals(jan, firstMonthShowing(d(2026, 1, 1), dec, 1))
        // Across the new year.
        assertEquals(dec, firstMonthShowing(d(2026, 1, 1), YearMonth(2025, Month.NOVEMBER), 2))
    }

    @Test
    fun rangeBandRoundsAtItsEndsAndWhereAWeekWraps() {
        val start = d(2026, 1, 6)
        val end = d(2026, 1, 17)
        fun band(day: Int, rowStart: Boolean = false, rowEnd: Boolean = false) =
            rangeBandEnds(d(2026, 1, day), start, end, rowStart, rowEnd)

        assertNull(band(5))
        assertEquals(RangeBandEnds(true, false), band(6))
        assertEquals(RangeBandEnds(false, false), band(8))
        assertEquals(RangeBandEnds(false, true), band(10, rowEnd = true))
        assertEquals(RangeBandEnds(true, false), band(11, rowStart = true))
        assertEquals(RangeBandEnds(false, true), band(17, rowEnd = true))
        assertNull(band(18))
    }

    @Test
    fun rangeBandWrapsAtMondayStartRowEdges() {
        val band = calendarGridDates(YearMonth(2026, Month.JANUARY), DayOfWeek.MONDAY).chunked(7)
            .flatMap { week ->
                week.map { date ->
                    date to rangeBandEnds(
                        date, d(2026, 1, 6), d(2026, 1, 17), date == week.first(), date == week.last()
                    )
                }
            }.toMap()

        assertEquals(RangeBandEnds(false, false), band[d(2026, 1, 10)]) // Saturday, mid-row
        assertEquals(RangeBandEnds(false, true), band[d(2026, 1, 11)]) // Sunday ends the row
        assertEquals(RangeBandEnds(true, false), band[d(2026, 1, 12)]) // Monday starts it
    }

    @Test
    fun singleDayRangeHasNoBand() {
        val day = d(2026, 1, 6)
        assertNull(rangeBandEnds(day, day, day, isRowStart = false, isRowEnd = false))
        assertNull(rangeBandEnds(day, null, null, isRowStart = false, isRowEnd = false))
    }
}
