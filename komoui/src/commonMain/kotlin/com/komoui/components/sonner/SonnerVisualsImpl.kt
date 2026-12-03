package com.komoui.components.sonner

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive

/**
 * Defines the visual style variants for the Sonner snackbar.
 *
 * - [Default] uses the standard snackbar colors from the theme.
 * - [Destructive] uses destructive/error colors to indicate a failure.
 * - [Success] fills the container green with white content.
 * - [Info]/[Warning] tint the border and content to match shadcn's rich-color toasts.
 * - [Loading] uses neutral colors, intended for in-progress notifications.
 */
enum class SonnerVariant {
    Default,
    Destructive,
    Success,
    Info,
    Warning,
    Loading,
}

/**
 * Implementation of [SnackbarVisuals] that carries Sonner-specific data.
 *
 * Extends the standard snackbar visuals with a [subMessage] for secondary text,
 * a [variant] to control the visual styling and a [dismissible] flag for swiping.
 *
 * @property message The primary message to display.
 * @property actionLabel Optional label for the action button.
 * @property withDismissAction Whether to show a dismiss button.
 * @property duration The display duration of the snackbar.
 * @property subMessage Optional secondary message displayed below the primary message.
 * @property variant The visual variant, either [SonnerVariant.Default] or [SonnerVariant.Destructive].
 * @property dismissible Whether the user can swipe the snackbar away.
 */
data class SonnerVisualsImpl(
    override val message: String,
    override val actionLabel: String?,
    override val withDismissAction: Boolean,
    override val duration: SnackbarDuration,
    val subMessage: String? = null,
    val variant: SonnerVariant = SonnerVariant.Default,
    val dismissible: Boolean = true
) : SnackbarVisuals

/**
 * Extension function on [SnackbarHostState] to display a Sonner-styled snackbar.
 *
 * Converts a [SonnerEvent] into [SonnerVisualsImpl] and shows it using the host state.
 *
 * When the user taps the action button, the event's [SonnerAction.execute] callback is invoked.
 *
 * If [SonnerEvent.dismissOn] is set, only this snackbar's `showSnackbar` call is cancelled when the
 * job completes, so a queued snackbar is skipped and a showing one is dismissed without touching others.
 *
 * @param event The [SonnerEvent] containing the message, variant, and action configuration.
 * @return The [SnackbarResult] indicating whether the snackbar was dismissed or the action was performed.
 */
suspend fun SnackbarHostState.showSonner(event: SonnerEvent): SnackbarResult {
    val visuals = SonnerVisualsImpl(
        message = event.message,
        subMessage = event.subMessage,
        actionLabel = event.action?.actionText,
        withDismissAction = event.withDismissAction,
        duration = event.duration,
        variant = event.variant,
        dismissible = event.dismissible
    )
    val dismissOn = event.dismissOn
    val result = if (dismissOn == null) {
        showSnackbar(visuals)
    } else if (dismissOn.isCompleted) {
        SnackbarResult.Dismissed
    } else {
        coroutineScope {
            val toast = async { showSnackbar(visuals) }
            val handle = dismissOn.invokeOnCompletion { toast.cancel() }
            try {
                toast.await()
            } catch (e: CancellationException) {
                ensureActive() // outer cancellation propagates; only our toast was cancelled otherwise
                SnackbarResult.Dismissed
            } finally {
                handle.dispose()
            }
        }
    }
    if (result == SnackbarResult.ActionPerformed) {
        event.action?.execute?.invoke()
    }
    return result
}