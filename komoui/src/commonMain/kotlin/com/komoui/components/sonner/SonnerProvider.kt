package com.komoui.components.sonner

import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Represents a Sonner snackbar event to be dispatched through [SonnerProvider].
 *
 * @property message The primary message to display.
 * @property subMessage Optional secondary message displayed below the primary message.
 * @property action Optional action button configuration.
 * @property withDismissAction Whether to show a dismiss button.
 * @property variant The visual variant of the snackbar.
 * @property duration The display duration of the snackbar.
 * @property dismissOn When non-null, the snackbar is dismissed as soon as this job completes. If the
 * job completes while the snackbar is still queued behind another one, the snackbar is skipped and
 * never shown.
 * @property dismissible Whether the user can swipe the snackbar away.
 */
data class SonnerEvent(
    val message: String,
    val subMessage: String? = null,
    val action: SonnerAction? = null,
    val withDismissAction: Boolean = false,
    val variant: SonnerVariant = SonnerVariant.Default,
    val duration: SnackbarDuration = SnackbarDuration.Short,
    val dismissOn: Job? = null,
    val dismissible: Boolean = true
)

/**
 * Defines an action button for a Sonner snackbar.
 *
 * @property actionText The label displayed on the action button.
 * @property execute The callback invoked when the action button is clicked.
 */
data class SonnerAction(
    val actionText: String,
    val execute: () -> Unit
)

/**
 * Singleton provider for dispatching Sonner snackbar events.
 *
 * Exposes a [events] flow that [SonnerHost] observes to display snackbars.
 * Use [showMessage] for informational notifications and [showError] for error/destructive notifications.
 */
object SonnerProvider {
    // Buffered so show* callers don't suspend indefinitely when no host is
    // collecting (e.g. app backgrounded and repeatOnLifecycle cancelled collection).
    private val _events = Channel<SonnerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private suspend fun show(
        variant: SonnerVariant,
        message: String,
        subMessage: String? = null,
        action: SonnerAction? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        _events.send(
            SonnerEvent(
                message,
                subMessage,
                action,
                withDismissAction,
                variant,
                duration
            )
        )
    }

    suspend fun showMessage(
        message: String,
        subMessage: String? = null,
        action: SonnerAction? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        show(SonnerVariant.Default, message, subMessage, action, withDismissAction, duration)
    }

    suspend fun showError(
        message: String,
        subMessage: String? = null,
        action: SonnerAction? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        show(SonnerVariant.Destructive, message, subMessage, action, withDismissAction, duration)
    }

    /**
     * Shows a loading toast while [block] runs, then replaces it with a success or error toast.
     *
     * The loading toast is dismissed (or skipped, if it is still queued) exactly when [block] ends,
     * whether it succeeds, throws or is cancelled, and before the result toast is sent. The user
     * cannot swipe the loading toast away.
     *
     * A failure of [block] is shown as an error toast and returned as [Result.failure], so callers
     * in `scope.launch` do not crash. A [CancellationException] is never turned into a toast: it is
     * rethrown.
     *
     * @param loading The message of the loading toast.
     * @param success Builds the message of the success toast from the value returned by [block].
     * @param error Builds the message of the error toast from the exception thrown by [block].
     * @param block The work to run.
     * @return [Result.success] with the value of [block], or [Result.failure] with its exception.
     */
    suspend fun <T> promise(
        loading: String,
        success: (T) -> String,
        error: (Throwable) -> String,
        block: suspend () -> T
    ): Result<T> {
        val job = Job()
        val outcome = try {
            _events.send(
                SonnerEvent(
                    message = loading,
                    variant = SonnerVariant.Loading,
                    duration = SnackbarDuration.Indefinite,
                    dismissOn = job,
                    dismissible = false
                )
            )
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        } finally {
            job.complete()
        }
        outcome.fold(
            onSuccess = { show(SonnerVariant.Success, success(it)) },
            onFailure = { show(SonnerVariant.Destructive, error(it)) }
        )
        return outcome
    }
}