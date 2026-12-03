package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class ComboboxTest {

    private val options = listOf("Apple", "Banana", "Pineapple", "Cherry")

    @Test
    fun blankQueryKeepsAllOptions() {
        assertEquals(options, filterComboboxOptions(options, ""))
        assertEquals(options, filterComboboxOptions(options, "   "))
    }

    @Test
    fun matchIsCaseInsensitive() {
        assertEquals(listOf("Banana"), filterComboboxOptions(options, "BAN"))
        assertEquals(listOf("Cherry"), filterComboboxOptions(options, "cherry"))
    }

    @Test
    fun matchesAnywhereInTheOptionAndKeepsOrder() {
        assertEquals(listOf("Apple", "Pineapple"), filterComboboxOptions(options, "apple"))
    }

    @Test
    fun noMatchGivesEmptyList() {
        assertEquals(emptyList(), filterComboboxOptions(options, "zzz"))
    }

    @Test
    fun emptyOptionsGiveEmptyList() {
        assertEquals(emptyList(), filterComboboxOptions(emptyList(), "a"))
        assertEquals(emptyList(), filterComboboxOptions(emptyList(), ""))
    }

    @Test
    fun queryIsNotTrimmed() {
        // A padded query is matched literally, so "an " (with a trailing space) matches nothing.
        assertEquals(emptyList(), filterComboboxOptions(options, "an "))
    }
}
