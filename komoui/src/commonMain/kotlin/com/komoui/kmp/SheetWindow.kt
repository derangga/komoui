package com.komoui.kmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

/** Edge-to-edge, non-dismiss-on-outside-tap dialog properties; [Sheet][com.komoui.components.Sheet] draws its own scrim. */
internal expect fun sheetDialogProperties(dismissOnBackPress: Boolean): DialogProperties

/** Removes the platform's own dim behind the dialog window so only Sheet's animated scrim shows. */
@Composable
internal expect fun ClearPlatformDialogScrim()
