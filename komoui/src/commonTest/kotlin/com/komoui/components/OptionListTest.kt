package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class OptionListTest {

    private val all: (Int) -> Boolean = { true }
    private val none: (Int) -> Boolean = { false }

    @Test
    fun highlightMovesOffDisabledOptions() {
        assertEquals(1, resolveHighlight(1, 4, all))
        assertEquals(2, resolveHighlight(1, 4) { it != 1 })
        // Nothing enabled after it, so it falls back to the nearest one before.
        assertEquals(1, resolveHighlight(3, 4) { it < 2 })
    }

    @Test
    fun highlightStaysInsideTheList() {
        assertEquals(2, resolveHighlight(9, 3, all))
        assertEquals(0, resolveHighlight(-1, 3, all))
        assertEquals(-1, resolveHighlight(0, 0, all))
        assertEquals(-1, resolveHighlight(1, 3, none))
    }

    @Test
    fun arrowsSkipDisabledOptionsAndStopAtTheEnds() {
        assertEquals(2, nextEnabledIndex(0, 1, 4) { it != 1 })
        assertEquals(0, nextEnabledIndex(2, -1, 4) { it != 1 })
        assertEquals(3, nextEnabledIndex(3, 1, 4, all))
        assertEquals(0, nextEnabledIndex(0, -1, 4, all))
        assertEquals(1, nextEnabledIndex(1, 1, 4) { it < 2 })
    }

    @Test
    fun typingFindsAnOptionByPrefix() {
        val labels = listOf("Apple", "Apricot", "Banana", "Blueberry")

        assertEquals(2, typeAheadIndex(labels, "b", 0, all))
        assertEquals(3, typeAheadIndex(labels, "BL", 2, all))
        assertEquals(-1, typeAheadIndex(labels, "x", 0, all))
        assertEquals(3, typeAheadIndex(labels, "b", 0) { it != 2 })
    }

    @Test
    fun repeatingALetterCyclesThroughItsOptions() {
        val labels = listOf("Apple", "Apricot", "Banana")

        assertEquals(1, typeAheadIndex(labels, "a", 0, all))
        assertEquals(0, typeAheadIndex(labels, "aa", 1, all))
    }

    @Test
    fun aLongerPrefixKeepsTheCurrentMatch() {
        assertEquals(1, typeAheadIndex(listOf("Apple", "Apricot"), "apr", 1, all))
    }

    @Test
    fun groupsFollowUngroupedOptionsInFirstAppearanceOrder() {
        val groups = mapOf("Carrot" to "Vegetables", "Apple" to "Fruits", "Leek" to "Vegetables")

        val rows = groupOptions(listOf("Carrot", "Apple", "Water", "Leek")) { groups[it] }

        assertEquals(
            listOf(
                OptionRow.Item("Water", 0),
                OptionRow.Header("Vegetables"),
                OptionRow.Item("Carrot", 1),
                OptionRow.Item("Leek", 2),
                OptionRow.Header("Fruits"),
                OptionRow.Item("Apple", 3),
            ),
            rows
        )
        assertEquals(5, rowOf(rows, 3))
    }

    @Test
    fun theFirstOptionScrollsToItsHeader() {
        val rows = groupOptions(listOf("Apple", "Pear")) { "Fruits" }

        assertEquals(0, rowOf(rows, 0))
        assertEquals(2, rowOf(rows, 1))
        assertEquals(0, rowOf(rows, -1))
    }

    @Test
    fun filterMatchesTheLabel() {
        assertEquals(listOf(2), filterOptions(listOf(1, 2), "TWO") { if (it == 1) "One" else "Two" })
        assertEquals(listOf(1, 2), filterOptions(listOf(1, 2), " ") { "Item" })
    }
}
