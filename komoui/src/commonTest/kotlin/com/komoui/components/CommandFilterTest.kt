package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CommandFilterTest {

    private fun item(label: String, vararg keywords: String) =
        CommandItem(label = label, onSelect = {}, keywords = keywords.toList())

    private val groups = listOf(
        CommandGroup("Suggestions", listOf(item("Calendar"), item("Search Emoji", "smile"))),
        CommandGroup("Settings", listOf(item("Profile"), item("Billing", "invoice"))),
    )

    private fun labels(result: List<CommandGroup>) = result.map { g -> g.items.map { it.label } }

    @Test
    fun blankQueryReturnsEverything() {
        assertEquals(groups, filterCommandGroups(groups, ""))
        assertEquals(groups, filterCommandGroups(groups, "   "))
        assertEquals(listOf("a", "b"), filterOptions(listOf("a", "b"), " "))
    }

    @Test
    fun matchIsCaseInsensitive() {
        assertEquals(listOf(listOf("Calendar")), labels(filterCommandGroups(groups, "CALEN")))
        assertEquals(listOf("Apple"), filterOptions(listOf("Apple", "Banana"), "pple"))
    }

    @Test
    fun keywordsAreMatched() {
        assertEquals(listOf(listOf("Billing")), labels(filterCommandGroups(groups, "invoice")))
    }

    @Test
    fun groupWithoutMatchesIsHidden() {
        val result = filterCommandGroups(groups, "profile")
        assertEquals(listOf("Settings"), result.map { it.heading })
        assertEquals(listOf(listOf("Profile")), labels(result))
    }

    @Test
    fun noMatchReturnsNoGroups() {
        assertTrue(filterCommandGroups(groups, "zzz").isEmpty())
        assertTrue(filterOptions(listOf("a"), "zzz").isEmpty())
    }
}
