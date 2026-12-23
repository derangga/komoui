package com.komoui.components

import com.komoui.themes.KomoStrings
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimePickerTest {

    @Test
    fun hourTo12MapsMidnightAndNoonToTwelve() {
        assertEquals(12, hourTo12(0))
        assertEquals(1, hourTo12(1))
        assertEquals(12, hourTo12(12))
        assertEquals(11, hourTo12(23))
    }

    @Test
    fun timeForCombinesHourAndPeriod() {
        assertEquals(LocalTime(0, 5), timeFor(12, 5, pm = false, is24Hour = false))
        assertEquals(LocalTime(12, 0), timeFor(12, 0, pm = true, is24Hour = false))
        assertEquals(LocalTime(15, 30), timeFor(3, 30, pm = true, is24Hour = false))
        assertEquals(LocalTime(9, 15), timeFor(9, 15, pm = false, is24Hour = false))
        assertEquals(LocalTime(18, 45), timeFor(18, 45, pm = false, is24Hour = true))
    }

    @Test
    fun formatTimeRespectsClockMode() {
        assertEquals("00:05", formatTime(LocalTime(0, 5), is24Hour = true))
        assertEquals("15:30", formatTime(LocalTime(15, 30), is24Hour = true))
        assertEquals("12:05 AM", formatTime(LocalTime(0, 5), is24Hour = false))
        assertEquals("12:00 PM", formatTime(LocalTime(12, 0), is24Hour = false))
        assertEquals("3:30 PM", formatTime(LocalTime(15, 30), is24Hour = false))
    }

    @Test
    fun formatTimeUsesTranslatedPeriods() {
        val strings = KomoStrings(am = "a. m.", pm = "p. m.")
        assertEquals("3:30 p. m.", formatTime(LocalTime(15, 30), is24Hour = false, strings))
        assertEquals("12:05 a. m.", formatTime(LocalTime(0, 5), is24Hour = false, strings))
    }
}
