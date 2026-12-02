package com.komoui.components.charts

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartLegendTest {

    private fun series(key: String) = ChartSeries(key, key.uppercase(), Color.Red, listOf(ChartPoint("x", 1f)))

    private val abc = listOf(series("a"), series("b"), series("c"))
    private val keys = abc.map { it.key }

    @Test
    fun hiddenSeriesAreFilteredOut() {
        assertEquals(listOf("a", "c"), visibleSeries(abc, setOf("b")).map { it.key })
    }

    @Test
    fun nothingHiddenKeepsTheSameList() {
        assertEquals(abc, visibleSeries(abc, emptySet()))
    }

    @Test
    fun hiddenKeysThatMatchNothingAreIgnored() {
        assertEquals(keys, visibleSeries(abc, setOf("gone")).map { it.key })
    }

    @Test
    fun hidingEverythingFallsBackToAllSeries() {
        // Can happen when the series list changed under a remembered hidden set.
        assertEquals(keys, visibleSeries(abc, setOf("a", "b", "c")).map { it.key })
    }

    @Test
    fun toggleHidesAVisibleKeyAndShowsAHiddenOne() {
        val hidden = toggleHiddenKey(emptySet(), "b", keys)
        assertEquals(setOf("b"), hidden)
        assertEquals(emptySet(), toggleHiddenKey(hidden, "b", keys))
    }

    @Test
    fun theLastVisibleSeriesCannotBeHidden() {
        val hidden = setOf("a", "b")
        assertEquals(hidden, toggleHiddenKey(hidden, "c", keys))
    }

    @Test
    fun aSingleSeriesCanNeverBeHidden() {
        assertEquals(emptySet(), toggleHiddenKey(emptySet(), "a", listOf("a")))
    }

    @Test
    fun staleHiddenKeysDoNotCountAsHiddenVisibleOnes() {
        // "gone" is no longer a series; hiding "b" still leaves "a" and "c".
        assertEquals(setOf("gone", "b"), toggleHiddenKey(setOf("gone"), "b", keys))
        // With only "a" left in the list, "a" is the last visible one even though "gone" is in the set.
        assertEquals(setOf("gone"), toggleHiddenKey(setOf("gone"), "a", listOf("a")))
    }

    @Test
    fun legendItemsFollowTheSeries() {
        assertEquals(
            listOf(ChartLegendItem("a", "A", Color.Red), ChartLegendItem("b", "B", Color.Red), ChartLegendItem("c", "C", Color.Red)),
            legendItems(abc),
        )
    }
}
