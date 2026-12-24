package com.komoui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RangeSlider as ComposeRangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A slider with two thumbs, which selects a range within [valueRange]. The thumbs cannot cross.
 *
 * @param colors The [SliderStyle] resolving the slider's colors. See [SliderDefaults.colors].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    colors: SliderStyle = SliderDefaults.colors()
) {
    val enabled = fieldEnabled(enabled)
    // As in Slider, drive a state from the caller's value.
    val state = remember(steps, valueRange) {
        RangeSliderState(value.start, value.endInclusive, steps, valueRange)
    }
    // Each setter stops at the other thumb, so move the end first when the range jumps past it.
    if (value.start > state.endValue) {
        state.endValue = value.endInclusive
        state.startValue = value.start
    } else {
        state.startValue = value.start
        state.endValue = value.endInclusive
    }
    ComposeRangeSlider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        enabled = enabled,
        startThumb = { SliderThumb(colors, enabled) },
        endThumb = { SliderThumb(colors, enabled) },
        track = { rangeState ->
            // The values are read in the draw phase, so that a drag only redraws the track.
            SliderTrack(colors, enabled) { isRtl ->
                sliderActiveRect(
                    trackSize = size,
                    fraction = sliderActiveFraction(rangeState.endValue, rangeState.trackRange),
                    isRtl = isRtl,
                    startFraction = sliderActiveFraction(rangeState.startValue, rangeState.trackRange),
                )
            }
        }
    )
}
