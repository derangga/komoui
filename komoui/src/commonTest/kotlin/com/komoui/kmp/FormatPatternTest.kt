package com.komoui.kmp

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class FormatPatternTest {

    private val date = LocalDate(2024, 3, 7)

    @Test
    fun dateTokensMatchDateFormatter() {
        assertEquals("Mar 07, 2024", formatPattern("MMM dd, yyyy", date))
        assertEquals("March 7, 24", formatPattern("MMMM d, yy", date))
        assertEquals("03/07/2024", formatPattern("MM/dd/yyyy", date))
    }

    @Test
    fun timeLettersAreVerbatimWithoutTime() {
        assertEquals("2024 Hh:mm:ss a", formatPattern("yyyy Hh:mm:ss a", date))
    }

    @Test
    fun twentyFourHourTokens() {
        val time = LocalTime(9, 5, 3)
        assertEquals("09:05:03", formatPattern("HH:mm:ss", date, time))
        assertEquals("9:5:3", formatPattern("H:m:s", date, time))
    }

    @Test
    fun twelveHourTokensAndMarker() {
        assertEquals("12:00 AM", formatPattern("hh:mm a", date, LocalTime(0, 0)))
        assertEquals("12:30 PM", formatPattern("hh:mm a", date, LocalTime(12, 30)))
        assertEquals("1:15 PM", formatPattern("h:mm a", date, LocalTime(13, 15)))
        assertEquals("11:59 PM", formatPattern("h:mm a", date, LocalTime(23, 59)))
    }

    @Test
    fun mixedDateAndTime() {
        assertEquals(
            "Mar 07, 2024 14:45",
            formatPattern("MMM dd, yyyy HH:mm", date, LocalTime(14, 45))
        )
    }
}
