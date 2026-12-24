package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.komoui.kmp.ClearPlatformDialogScrim
import com.komoui.kmp.sheetDialogProperties
import com.komoui.themes.komoStrings

/**
 * A command palette: a [Command] list in a dialog near the top of the window.
 *
 * The search field takes focus on open and starts empty. Escape, back and a click outside close it.
 * Picking an action calls [onDismissRequest] first, then its `onSelect`, so `onSelect` may open
 * another dialog.
 *
 * [CommandItem.shortcut] is only text that is shown, and the dialog registers no key binding. To open
 * it with Cmd+K or Ctrl+K:
 * ```
 * var open by remember { mutableStateOf(false) }
 * Box(
 *     Modifier.onPreviewKeyEvent { event ->
 *         val opens = event.type == KeyEventType.KeyDown && event.key == Key.K &&
 *             (event.isMetaPressed || event.isCtrlPressed)
 *         if (opens) open = true
 *         opens
 *     }
 * ) {
 *     AppContent()
 * }
 * CommandDialog(open = open, onDismissRequest = { open = false }, items = items)
 * ```
 * The key only arrives while something inside that modifier has focus.
 *
 * @param open Boolean state controlling the visibility of the dialog.
 * @param onDismissRequest Callback invoked to close the dialog. Set [open] to false in it.
 * @param items The actions to list.
 * @param modifier The modifier to be applied to the panel.
 * @param placeholder The placeholder of the search field.
 */
@Composable
fun CommandDialog(
    open: Boolean,
    onDismissRequest: () -> Unit,
    items: List<CommandItem>,
    modifier: Modifier = Modifier,
    placeholder: String = MaterialTheme.komoStrings.commandPlaceholder,
) {
    if (!open) return
    val paneName = MaterialTheme.komoStrings.dialog

    // The platform dialog is centered, so this fills the window and draws its own scrim, as Sheet does.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = sheetDialogProperties(dismissOnBackPress = true)
    ) {
        ClearPlatformDialogScrim()
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest
                    )
            )
            CommandList(
                items = items,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 16.dp, top = 48.dp, end = 16.dp, bottom = 16.dp)
                    .widthIn(max = 512.dp) // shadcn sm:max-w-lg
                    .then(modifier)
                    .semantics { paneTitle = paneName }
                    // Swallow taps so they don't reach the scrim behind the panel.
                    .pointerInput(Unit) { detectTapGestures {} },
                placeholder = placeholder,
                maxHeight = 300.dp,
                autoFocus = true,
                onPick = {
                    onDismissRequest()
                    it.onSelect()
                },
            )
        }
    }
}
