package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider as ComposeSlider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoStyles
import com.komoui.themes.radius
import com.komoui.themes.styles
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * @param colors The [SliderStyle] resolving the slider's colors. See [SliderDefaults.colors].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    colors: SliderStyle = SliderDefaults.colors()
) {
    val radius = MaterialTheme.radius
    // Material3 1.13 removed the value-based overload that accepts thumb/track, so drive a
    // SliderState from the caller's value (same bridge the deprecated overload used).
    val state = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
    state.value = value
    ComposeSlider(
        state = state,
        onValueChange = onValueChange,
        // Caller modifier starts the chain; defaults follow so a caller can override size.
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        enabled = enabled,
        thumb = {
            val borderColor = if (enabled) colors.thumbBorder else colors.thumbBorder.copy(alpha = 0.5f)
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.thumb)
                    .border(2.dp, borderColor, CircleShape)
            )
        },
        track = { sliderState ->
            val trackColor = if (enabled) colors.track else colors.track.copy(alpha = 0.5f)
            val activeTrackColor = if (enabled) colors.activeTrack else colors.activeTrack.copy(alpha = 0.5f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(radius.full))
                    .background(trackColor)
                    .drawBehind {
                        // The value is read here so that a drag only redraws the track.
                        val active = sliderActiveRect(
                            trackSize = size,
                            fraction = sliderActiveFraction(sliderState.value, sliderState.trackRange),
                            isRtl = layoutDirection == LayoutDirection.Rtl,
                        )
                        val corner = min(radius.full.toPx(), min(active.width, active.height) / 2)
                        drawRoundRect(activeTrackColor, active.topLeft, active.size, CornerRadius(corner))
                    }
            )
        }
    )
}

/**
 * Fraction (0..1) of the track that is active. Guards the empty range and clamps out-of-range
 * values, so the active track stays inside the track.
 */
internal fun sliderActiveFraction(value: Float, valueRange: ClosedFloatingPointRange<Float>): Float {
    val span = valueRange.endInclusive - valueRange.start
    return if (span == 0f) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

/** The active part of a track, which grows from the right in right-to-left layouts. */
internal fun sliderActiveRect(trackSize: Size, fraction: Float, isRtl: Boolean): Rect {
    // Whole pixels, as the track's own edges are.
    val width = (trackSize.width * fraction).roundToInt().toFloat()
    val left = if (isRtl) trackSize.width - width else 0f
    return Rect(Offset(left, 0f), Size(width, trackSize.height))
}

/** Colors used by a [Slider]. Disabled states are derived at 50% alpha. */
data class SliderStyle(
    val thumb: Color,
    val thumbBorder: Color,
    val track: Color,
    val activeTrack: Color,
)

object SliderDefaults {
    private fun colorsFrom(styles: KomoStyles): SliderStyle = SliderStyle(
        thumb = styles.background,
        thumbBorder = styles.primary,
        track = styles.secondary,
        activeTrack = styles.primary,
    )

    /** [SliderStyle] with the default KomoUI color scheme. */
    @Composable
    fun colors(): SliderStyle = colorsFrom(MaterialTheme.styles)

    /** [SliderStyle] with the default scheme, mutated by [overrides]. */
    @Composable
    fun colors(overrides: SliderStyle.() -> SliderStyle): SliderStyle =
        colorsFrom(MaterialTheme.styles).overrides()
}
