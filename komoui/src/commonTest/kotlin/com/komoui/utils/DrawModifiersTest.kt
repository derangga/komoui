package com.komoui.utils

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import kotlin.test.Test
import kotlin.test.assertEquals

class DrawModifiersTest {

    @Test
    fun insetMovesEdgesAndShrinksEachCorner() {
        val outer = RoundRect(
            left = 0f,
            top = 0f,
            right = 100f,
            bottom = 40f,
            topLeftCornerRadius = CornerRadius(8f),
            topRightCornerRadius = CornerRadius(4f),
            bottomRightCornerRadius = CornerRadius(20f),
            bottomLeftCornerRadius = CornerRadius(1f)
        )

        assertEquals(
            RoundRect(
                left = 2f,
                top = 2f,
                right = 98f,
                bottom = 38f,
                topLeftCornerRadius = CornerRadius(6f),
                topRightCornerRadius = CornerRadius(2f),
                bottomRightCornerRadius = CornerRadius(18f),
                bottomLeftCornerRadius = CornerRadius(0f)
            ),
            outer.insetBy(2f)
        )
    }
}
