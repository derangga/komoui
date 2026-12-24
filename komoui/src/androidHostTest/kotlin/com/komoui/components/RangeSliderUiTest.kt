package com.komoui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.komoui.themes.KomoTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
// Robolectric ships a fixed set of SDK jars; compileSdk is newer than any of them.
@Config(sdk = [35])
class RangeSliderUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val reported = mutableListOf<ClosedFloatingPointRange<Float>>()

    private fun setSlider(steps: Int = 0, enabled: Boolean = true, apply: Boolean = true) {
        rule.setContent {
            var value by remember { mutableStateOf(20f..80f) }
            KomoTheme(isDarkTheme = false) {
                RangeSlider(
                    value = value,
                    onValueChange = {
                        reported += it
                        if (apply) value = it
                    },
                    modifier = Modifier.testTag("slider"),
                    valueRange = 0f..100f,
                    steps = steps,
                    enabled = enabled,
                )
            }
        }
    }

    /** Drags from one fraction of the slider's width to another. */
    private fun drag(from: Float, to: Float, tag: String = "slider") {
        rule.onNodeWithTag(tag).performTouchInput {
            swipe(centerLeft.copy(x = width * from), centerLeft.copy(x = width * to))
        }
        rule.waitForIdle()
    }

    private fun SemanticsNodeInteraction.progress(): Float =
        fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current

    private fun startThumb() = rule.onNodeWithContentDescription("Range start")

    private fun endThumb() = rule.onNodeWithContentDescription("Range end")

    @Test
    fun draggingEitherThumbReportsTheNewRange() {
        setSlider()

        drag(from = 0.2f, to = 0.4f)
        assertEquals(80f, reported.last().endInclusive)
        assertEquals(40f, reported.last().start, absoluteTolerance = 3f)
        assertEquals(reported.last().start, startThumb().progress())

        drag(from = 0.8f, to = 0.6f)
        assertEquals(60f, reported.last().endInclusive, absoluteTolerance = 3f)
        assertEquals(reported.last().endInclusive, endThumb().progress())
    }

    @Test
    fun thumbsCannotCross() {
        setSlider()

        drag(from = 0.2f, to = 1f)
        assertEquals(80f..80f, reported.last())
    }

    @Test
    fun endThumbStopsAtTheStartThumb() {
        setSlider()

        drag(from = 0.8f, to = 0f)
        assertEquals(20f..20f, reported.last())
    }

    @Test
    fun dragsMatchANewSliderAfterTheValueRangeChanges() {
        var max by mutableStateOf(100f)
        var changed by mutableStateOf(40f..160f)
        var new by mutableStateOf(40f..160f)
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                Column {
                    RangeSlider(changed, { changed = it }, Modifier.testTag("slider"), valueRange = 0f..max)
                    RangeSlider(new, { new = it }, Modifier.testTag("new"), valueRange = 0f..200f)
                }
            }
        }
        max = 200f
        rule.waitForIdle()

        drag(from = 0.2f, to = 0.4f)
        drag(from = 0.2f, to = 0.4f, tag = "new")

        assertEquals(80f, new.start, absoluteTolerance = 6f)
        assertEquals(new, changed)
    }

    @Test
    fun stepsSnapBothThumbs() {
        setSlider(steps = 9)

        drag(from = 0.2f, to = 0.43f)
        drag(from = 0.8f, to = 0.67f)

        assertEquals(40f..70f, reported.last())
    }

    @Test
    fun keepsTheCallersValueWhenTheChangeIsNotApplied() {
        setSlider(apply = false)

        drag(from = 0.2f, to = 0.4f)

        assertEquals(true, reported.isNotEmpty())
        assertEquals(20f, startThumb().progress())
        assertEquals(80f, endThumb().progress())
    }

    @Test
    fun followsAValueThatJumpsPastTheOldRange() {
        var value by mutableStateOf(10f..20f)
        rule.setContent {
            KomoTheme(isDarkTheme = false) {
                RangeSlider(value = value, onValueChange = {}, valueRange = 0f..100f)
            }
        }

        value = 60f..90f
        rule.waitForIdle()
        assertEquals(60f, startThumb().progress())
        assertEquals(90f, endThumb().progress())

        value = 10f..20f
        rule.waitForIdle()
        assertEquals(10f, startThumb().progress())
        assertEquals(20f, endThumb().progress())
    }

    @Test
    fun disabledSliderIgnoresDrags() {
        setSlider(enabled = false)

        drag(from = 0.2f, to = 0.4f)

        assertEquals(emptyList(), reported)
        startThumb().assertIsNotEnabled()
        endThumb().assertIsNotEnabled()
    }
}
