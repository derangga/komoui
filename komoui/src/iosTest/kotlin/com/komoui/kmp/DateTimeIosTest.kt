package com.komoui.kmp

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DateTimeIosTest {

    @Test
    fun localDateFormatKeepsTheMonth() {
        assertEquals("2024-01-15", LocalDate(2024, 1, 15).format("yyyy-MM-dd"))
        assertEquals("2024-12-31", LocalDate(2024, 12, 31).format("yyyy-MM-dd"))
    }
}
