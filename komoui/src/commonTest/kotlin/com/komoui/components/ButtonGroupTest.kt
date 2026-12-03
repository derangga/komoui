package com.komoui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class ButtonGroupTest {

    private val radius = 6.dp
    private val square = 0.dp

    private fun shape(index: Int, count: Int, orientation: ButtonGroupOrientation) =
        buttonGroupItemShape(index, count, orientation, radius)

    @Test
    fun horizontalFirstKeepsStartCorners() {
        assertEquals(
            RoundedCornerShape(topStart = radius, topEnd = square, bottomEnd = square, bottomStart = radius),
            shape(0, 3, ButtonGroupOrientation.Horizontal)
        )
    }

    @Test
    fun horizontalLastKeepsEndCorners() {
        assertEquals(
            RoundedCornerShape(topStart = square, topEnd = radius, bottomEnd = radius, bottomStart = square),
            shape(2, 3, ButtonGroupOrientation.Horizontal)
        )
    }

    @Test
    fun verticalFirstKeepsTopCorners() {
        assertEquals(
            RoundedCornerShape(topStart = radius, topEnd = radius, bottomEnd = square, bottomStart = square),
            shape(0, 3, ButtonGroupOrientation.Vertical)
        )
    }

    @Test
    fun verticalLastKeepsBottomCorners() {
        assertEquals(
            RoundedCornerShape(topStart = square, topEnd = square, bottomEnd = radius, bottomStart = radius),
            shape(2, 3, ButtonGroupOrientation.Vertical)
        )
    }

    @Test
    fun middleItemIsSquareInBothOrientations() {
        val none = RoundedCornerShape(square)
        assertEquals(none, shape(1, 3, ButtonGroupOrientation.Horizontal))
        assertEquals(none, shape(1, 3, ButtonGroupOrientation.Vertical))
    }

    @Test
    fun singleItemKeepsAllCorners() {
        val round = RoundedCornerShape(radius)
        assertEquals(round, shape(0, 1, ButtonGroupOrientation.Horizontal))
        assertEquals(round, shape(0, 1, ButtonGroupOrientation.Vertical))
    }

    @Test
    fun twoItemsSplitCornersBetweenFirstAndLast() {
        assertEquals(
            RoundedCornerShape(topStart = radius, topEnd = square, bottomEnd = square, bottomStart = radius),
            shape(0, 2, ButtonGroupOrientation.Horizontal)
        )
        assertEquals(
            RoundedCornerShape(topStart = square, topEnd = radius, bottomEnd = radius, bottomStart = square),
            shape(1, 2, ButtonGroupOrientation.Horizontal)
        )
        assertEquals(
            RoundedCornerShape(topStart = radius, topEnd = radius, bottomEnd = square, bottomStart = square),
            shape(0, 2, ButtonGroupOrientation.Vertical)
        )
        assertEquals(
            RoundedCornerShape(topStart = square, topEnd = square, bottomEnd = radius, bottomStart = radius),
            shape(1, 2, ButtonGroupOrientation.Vertical)
        )
    }
}
