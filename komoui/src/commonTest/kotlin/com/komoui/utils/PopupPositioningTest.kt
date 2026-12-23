package com.komoui.utils

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class PopupPositioningTest {

    private val window = IntSize(1000, 800)
    private val popup = IntSize(200, 100)

    private fun position(
        anchor: IntRect,
        direction: LayoutDirection = LayoutDirection.Ltr,
        alignment: PopupAlignment = PopupAlignment.Start,
    ) = AnchoredPopupPositionProvider(gap = 4, alignment = alignment)
        .calculatePosition(anchor, window, direction, popup)

    @Test
    fun startFollowsTheLayoutDirection() {
        val anchor = IntRect(left = 300, top = 100, right = 700, bottom = 140)

        assertEquals(IntOffset(300, 144), position(anchor))
        assertEquals(IntOffset(500, 144), position(anchor, LayoutDirection.Rtl))
    }

    @Test
    fun centerIgnoresTheLayoutDirection() {
        val anchor = IntRect(left = 300, top = 100, right = 700, bottom = 140)

        LayoutDirection.entries.forEach {
            assertEquals(IntOffset(400, 144), position(anchor, it, PopupAlignment.Center))
        }
    }

    @Test
    fun staysInsideTheWindowHorizontally() {
        val nearRight = IntRect(left = 900, top = 100, right = 980, bottom = 140)
        val nearLeft = IntRect(left = 20, top = 100, right = 100, bottom = 140)

        assertEquals(800, position(nearRight).x)
        assertEquals(0, position(nearLeft, LayoutDirection.Rtl).x)
    }

    @Test
    fun flipsAboveOnlyWhenThereIsRoomThere() {
        val nearBottom = IntRect(left = 300, top = 700, right = 700, bottom = 740)
        val tall = IntRect(left = 300, top = 50, right = 700, bottom = 750)

        assertEquals(596, position(nearBottom).y)
        assertEquals(754, position(tall).y)
    }

    private fun submenuPosition(anchor: IntRect, direction: LayoutDirection = LayoutDirection.Ltr) =
        SubmenuPositionProvider.calculatePosition(anchor, window, direction, popup)

    @Test
    fun submenuOpensInTheReadingDirection() {
        val anchor = IntRect(left = 300, top = 100, right = 500, bottom = 140)

        assertEquals(IntOffset(500, 100), submenuPosition(anchor))
        assertEquals(IntOffset(100, 100), submenuPosition(anchor, LayoutDirection.Rtl))
    }

    @Test
    fun submenuFlipsAtTheWindowEdge() {
        val nearRight = IntRect(left = 700, top = 100, right = 900, bottom = 140)
        val nearLeft = IntRect(left = 100, top = 100, right = 300, bottom = 140)

        assertEquals(500, submenuPosition(nearRight).x)
        assertEquals(300, submenuPosition(nearLeft, LayoutDirection.Rtl).x)
    }

    @Test
    fun submenuStaysInsideTheWindow() {
        val nearBottom = IntRect(left = 300, top = 760, right = 500, bottom = 800)
        val fullWidth = IntRect(left = 0, top = 100, right = 1000, bottom = 140)

        assertEquals(700, submenuPosition(nearBottom).y)
        assertEquals(800, submenuPosition(fullWidth).x)
        assertEquals(0, submenuPosition(fullWidth, LayoutDirection.Rtl).x)
    }
}
