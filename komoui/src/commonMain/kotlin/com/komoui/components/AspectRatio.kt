package com.komoui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A Jetpack Compose AspectRatio component for KomoUI.
 * Keeps its content at a fixed width-to-height [ratio]. It is layout only and draws nothing itself.
 *
 * Like [Modifier.aspectRatio], it sizes itself from the incoming constraints, so give it a bounded
 * width (e.g. `Modifier.fillMaxWidth()`) or a bounded height.
 *
 * @param ratio The width divided by the height, e.g. `16f / 9f`. Must be positive and finite.
 * @param modifier The modifier to be applied to the box.
 * @param content The content. It is forced to fill the box, so a child without `fillMaxSize()` still stretches to the ratio.
 */
@Composable
fun AspectRatio(
    ratio: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    require(ratio > 0f && ratio.isFinite()) { "AspectRatio ratio must be positive and finite, was $ratio" }
    Box(modifier = modifier.aspectRatio(ratio), propagateMinConstraints = true, content = content)
}
