package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import com.komoui.themes.KomoStyles
import com.komoui.themes.styles

/**
 * Displays a user's profile picture or a fallback if the image is not available or fails to load.
 *
 * @param model Either an [coil3.request.ImageRequest] or the [coil3.request.ImageRequest.data] value.
 * @param modifier Optional [Modifier] for this Avatar.
 * @param size The target size of the Avatar. Defaults to 40.dp.
 * @param contentDescription Text used by accessibility services to describe what this image
 *   represents. When [model] is null it is announced instead of [fallbackText].
 * @param fallbackText Text to display if the [model] is not provided or fails to load,
 *   and no specific [errorContent] is provided. This text is often
 *   initials or a placeholder character.
 * @param loadingContent An optional composable lambda to display while the image from [model]
 *   is loading. If null, a default loading indicator (or nothing) might be shown,
 *   or it might proceed directly to [fallbackText] or [errorContent]
 *   depending on the image loading implementation.
 * @param errorContent An optional composable lambda to display if loading the image from
 *   [model] fails. If null, [fallbackText] will typically be shown.
 * @param contentScale How the image (if loaded from [model]) should be scaled inside
 *   the bounds of the Avatar. Defaults to [ContentScale.Crop].
 */
@Composable
fun Avatar(
    model: Any?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    contentDescription: String? = null,
    loadingContent: @Composable (() -> Unit)? = null,
    errorContent: @Composable (() -> Unit)? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    val styles = MaterialTheme.styles

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, styles.border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (model == null) {
            // Replaces the initials' semantics, so only the description is announced.
            val description = if (contentDescription != null) {
                Modifier.clearAndSetSemantics {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }
            } else {
                Modifier
            }
            AvatarFallback(description, styles) {
                AvatarFallbackText(fallbackText, size, styles)
            }
        } else {
            // Keyed on an ImageRequest's data: a request rebuilt on each composition does not reload,
            // so it would never report success again.
            val loadState = remember(if (model is ImageRequest) model.data else model) {
                mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
            }
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                onState = { loadState.value = it },
                contentScale = contentScale
            )
            val state = loadState.value
            if (state !is AsyncImagePainter.State.Success) {
                AvatarFallback(
                    // A cached image succeeds during layout, after this was composed; skip that frame's draw.
                    modifier = Modifier.drawWithContent {
                        if (loadState.value !is AsyncImagePainter.State.Success) drawContent()
                    },
                    styles = styles
                ) {
                    val custom = if (state is AsyncImagePainter.State.Error) errorContent else loadingContent
                    if (custom != null) {
                        custom()
                    } else {
                        AvatarFallbackText(fallbackText, size, styles)
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarFallback(modifier: Modifier, styles: KomoStyles, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(styles.muted),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun AvatarFallbackText(fallbackText: String, size: Dp, styles: KomoStyles) {
    // Size the initials to the (fixed-dp) avatar via density, not font scale, so they don't
    // grow past the container and clip when the user enables large system fonts.
    val fontSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
    Text(
        text = fallbackText,
        style = TextStyle(
            color = styles.mutedForeground,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium
        )
    )
}
