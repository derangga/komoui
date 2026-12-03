package com.komoui.components

import androidx.compose.ui.text.input.KeyboardType
import kotlin.test.Test
import kotlin.test.assertEquals

class InputOTPTest {

    @Test
    fun numericKeyboardsKeepOnlyDigits() {
        listOf(KeyboardType.Number, KeyboardType.NumberPassword, KeyboardType.Decimal).forEach {
            assertEquals("123456", sanitizeOtp("12 3-4a5.6", it, 6))
        }
    }

    @Test
    fun filtersBeforeTruncating() {
        // Non-digits must not consume slots: filter first, then take(length).
        assertEquals("1234", sanitizeOtp("a1b2c3d4e5f6", KeyboardType.NumberPassword, 4))
    }

    @Test
    fun truncatesPastedValueToLength() {
        assertEquals("123456", sanitizeOtp("1234567890", KeyboardType.NumberPassword, 6))
    }

    @Test
    fun shorterValueIsUnchanged() {
        assertEquals("12", sanitizeOtp("12", KeyboardType.NumberPassword, 6))
    }

    @Test
    fun emptyAndAllInvalidInputGiveEmpty() {
        assertEquals("", sanitizeOtp("", KeyboardType.Number, 6))
        assertEquals("", sanitizeOtp("abc !", KeyboardType.Number, 6))
    }

    @Test
    fun zeroLengthGivesEmpty() {
        assertEquals("", sanitizeOtp("123", KeyboardType.Number, 0))
    }

    @Test
    fun textKeyboardsKeepLettersButStillTruncate() {
        assertEquals("a1b2", sanitizeOtp("a1b2c3", KeyboardType.Text, 4))
        assertEquals("ab c", sanitizeOtp("ab cd", KeyboardType.Ascii, 4))
    }
}
