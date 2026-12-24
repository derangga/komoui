package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class ComboboxTest {

    private val options = listOf("Apple", "Banana", "Pineapple", "Cherry")

    private fun filter(options: List<String>, query: String) = filterOptions(options, query) { it }

    @Test
    fun blankQueryKeepsAllOptions() {
        assertEquals(options, filter(options, ""))
        assertEquals(options, filter(options, "   "))
    }

    @Test
    fun matchIsCaseInsensitive() {
        assertEquals(listOf("Banana"), filter(options, "BAN"))
        assertEquals(listOf("Cherry"), filter(options, "cherry"))
    }

    @Test
    fun matchesAnywhereInTheOptionAndKeepsOrder() {
        assertEquals(listOf("Apple", "Pineapple"), filter(options, "apple"))
    }

    @Test
    fun noMatchGivesEmptyList() {
        assertEquals(emptyList(), filter(options, "zzz"))
    }

    @Test
    fun emptyOptionsGiveEmptyList() {
        assertEquals(emptyList(), filter(emptyList(), "a"))
        assertEquals(emptyList(), filter(emptyList(), ""))
    }

    @Test
    fun queryIsNotTrimmed() {
        // A padded query is matched literally, so "an " (with a trailing space) matches nothing.
        assertEquals(emptyList(), filter(options, "an "))
    }
}
