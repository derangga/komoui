package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandTest {

    private val items = listOf(
        CommandItem(label = "New file", onSelect = {}, keywords = listOf("create", "document")),
        CommandItem(label = "Settings", onSelect = {}),
    )

    private fun labels(query: String) = filterCommandItems(items, query).map { it.label }

    @Test
    fun filterMatchesTheLabelIgnoringCase() {
        assertEquals(listOf("Settings"), labels("TTIN"))
    }

    @Test
    fun filterMatchesAnyKeyword() {
        assertEquals(listOf("New file"), labels("Docu"))
    }

    @Test
    fun blankQueryKeepsEveryItemAndNoMatchKeepsNone() {
        assertEquals(listOf("New file", "Settings"), labels(" "))
        assertEquals(emptyList(), labels("zzz"))
    }
}
