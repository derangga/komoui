package com.komoui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ScrollAreaTest {

    // Viewport 100, content 400 (maxScroll 300): thumb is 25 long on a 100 track.
    private fun thumb(scroll: Float, maxScroll: Float = 300f, minThumb: Float = 10f): ThumbGeometry =
        assertNotNull(scrollbarThumb(100f, maxScroll, scroll, minThumb))

    @Test
    fun noOverflowHasNoThumb() {
        assertNull(scrollbarThumb(100f, 0f, 0f, 10f))
    }

    @Test
    fun atTopThumbStartsAtZero() {
        assertEquals(ThumbGeometry(25f, 0f), thumb(0f))
    }

    @Test
    fun atBottomThumbEndsAtTrackEnd() {
        val t = thumb(300f)
        assertEquals(25f, t.length)
        assertEquals(100f, t.offset + t.length)
    }

    @Test
    fun middleThumbIsHalfwayAlongTheTrack() {
        assertEquals(ThumbGeometry(25f, 37.5f), thumb(150f))
    }

    @Test
    fun shortThumbIsClampedToMinLengthAndStillReachesTheEnd() {
        // Content 10x the viewport would give a 10 long thumb; min 30 wins.
        val t = assertNotNull(scrollbarThumb(100f, 900f, 900f, 30f))
        assertEquals(30f, t.length)
        assertEquals(100f, t.offset + t.length)
    }

    @Test
    fun clampedThumbAtTopStartsAtZero() {
        assertEquals(ThumbGeometry(30f, 0f), assertNotNull(scrollbarThumb(100f, 900f, 0f, 30f)))
    }

    @Test
    fun minThumbLargerThanViewportClampsToViewport() {
        assertEquals(ThumbGeometry(100f, 0f), thumb(150f, minThumb = 500f))
    }

    @Test
    fun scrollBeyondMaxIsClampedToTrackEnd() {
        val t = thumb(1000f)
        assertEquals(100f, t.offset + t.length)
    }

    @Test
    fun nonPositiveViewportHasNoThumb() {
        assertNull(scrollbarThumb(0f, 300f, 0f, 10f))
        assertNull(scrollbarThumb(-5f, 300f, 0f, 10f))
    }
}
