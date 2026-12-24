package com.komoui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.komoui.kmp.ClearPlatformDialogScrim
import com.komoui.kmp.sheetDialogProperties
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons

/** The screen edge a [Sheet] slides in from. */
enum class SheetSide { Top, Right, Bottom, Left }

private val SheetMaxWidth = 384.dp // shadcn sm:max-w-sm
private const val SheetWidthFraction = 0.75f // shadcn w-3/4

/**
 * A Jetpack Compose Sheet component for KomoUI.
 * A panel that slides in from any screen edge over a scrim, with a title, description,
 * content and an optional footer. [Drawer] is bottom-only; use Sheet for the other edges.
 *
 * Closing (whether via [onDismissRequest] or by setting [open] to false) plays the
 * slide-out animation before the content is removed from composition.
 *
 * Left and Right sheets fill the height and take 75% of the width up to 384dp.
 * Top and Bottom sheets fill the width and wrap their content.
 *
 * @param open Boolean state controlling the visibility of the sheet.
 * @param onDismissRequest Callback invoked when the user taps the scrim, presses back
 *  (see [shouldDismissOnBackPress]) or taps the close button.
 * @param title The composable content for the sheet's title (e.g., using [DrawerTitle]).
 * @param description The composable content for the sheet's description (e.g., using [DrawerDescription]).
 * @param modifier The modifier to be applied to the sheet panel.
 * @param side The [SheetSide] the sheet slides in from.
 * @param showCloseButton Whether to render an explicit close (X) button in the header.
 * @param shouldDismissOnBackPress Whether a back press dismisses the sheet.
 * @param footer The composable content for the sheet's footer (e.g., action buttons).
 * @param content The main content of the sheet, placed between the description and the footer.
 */
@Composable
fun Sheet(
    open: Boolean,
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    description: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    side: SheetSide = SheetSide.Right,
    showCloseButton: Boolean = true,
    shouldDismissOnBackPress: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles
    val paneName = MaterialTheme.komoStrings.sheet

    // Keep the dialog composed until the exit animation finishes.
    val visibleState = remember { MutableTransitionState(false) }
    visibleState.targetState = open

    if (visibleState.currentState || visibleState.targetState) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = sheetDialogProperties(shouldDismissOnBackPress) // outside taps go to our scrim
        ) {
            CompositionLocalProvider(LocalFieldState provides null) {
                ClearPlatformDialogScrim()
                val noRipple = remember { MutableInteractionSource() }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                                .clickable(
                                    interactionSource = noRipple,
                                    indication = null,
                                    onClick = onDismissRequest
                                )
                        )
                    }

                    val isSide = side == SheetSide.Left || side == SheetSide.Right
                    val panelSize = if (isSide) {
                        Modifier.width((maxWidth * SheetWidthFraction).coerceAtMost(SheetMaxWidth)).fillMaxHeight()
                    } else {
                        Modifier.fillMaxWidth()
                    }

                    AnimatedVisibility(
                        visibleState = visibleState,
                        modifier = Modifier.align(sheetAlignment(side)),
                        enter = sheetEnter(side),
                        exit = sheetExit(side)
                    ) {
                        Column(
                            modifier = modifier
                                .semantics { paneTitle = paneName }
                                .then(panelSize)
                                .background(styles.background)
                                .innerEdgeBorder(side, styles.border)
                                // Swallow taps so they don't reach the scrim behind the panel.
                                .clickable(interactionSource = noRipple, indication = null) {}
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(sheetInsetSides(side)))
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ProvideTextStyle(
                                        MaterialTheme.komoTypography.titleLarge.copy(color = styles.foreground)
                                    ) { title() }
                                    ProvideTextStyle(
                                        MaterialTheme.komoTypography.body.copy(color = styles.mutedForeground)
                                    ) { description() }
                                }
                                if (showCloseButton) {
                                    IconButton(onClick = onDismissRequest, size = ButtonSize.IconSm) {
                                        Icon(
                                            imageVector = KomoIcons.Close,
                                            contentDescription = MaterialTheme.komoStrings.close,
                                            tint = styles.mutedForeground
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = isSide)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                content = content
                            )

                            footer?.let {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                    content = it
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun sheetAlignment(side: SheetSide): Alignment = when (side) {
    SheetSide.Top -> Alignment.TopCenter
    SheetSide.Right -> Alignment.CenterEnd
    SheetSide.Bottom -> Alignment.BottomCenter
    SheetSide.Left -> Alignment.CenterStart
}

private fun sheetEnter(side: SheetSide): EnterTransition = when (side) {
    SheetSide.Top -> slideInVertically { -it }
    SheetSide.Bottom -> slideInVertically { it }
    SheetSide.Left -> slideInHorizontally { -it }
    SheetSide.Right -> slideInHorizontally { it }
}

private fun sheetExit(side: SheetSide): ExitTransition = when (side) {
    SheetSide.Top -> slideOutVertically { -it }
    SheetSide.Bottom -> slideOutVertically { it }
    SheetSide.Left -> slideOutHorizontally { -it }
    SheetSide.Right -> slideOutHorizontally { it }
}

// Panel extends under the system bars; only its content is padded off the edges it touches.
private fun sheetInsetSides(side: SheetSide): WindowInsetsSides = when (side) {
    SheetSide.Top -> WindowInsetsSides.Top + WindowInsetsSides.Horizontal
    SheetSide.Bottom -> WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
    SheetSide.Left -> WindowInsetsSides.Vertical + WindowInsetsSides.Start
    SheetSide.Right -> WindowInsetsSides.Vertical + WindowInsetsSides.End
}

/** 1dp border on the edge facing the screen content (the opposite of the edge it slides from). */
private fun Modifier.innerEdgeBorder(side: SheetSide, color: Color): Modifier =
    drawBehind {
        val stroke = 1.dp.toPx()
        val half = stroke / 2f
        when (side) {
            SheetSide.Top -> drawLine(color, Offset(0f, size.height - half), Offset(size.width, size.height - half), stroke)
            SheetSide.Bottom -> drawLine(color, Offset(0f, half), Offset(size.width, half), stroke)
            SheetSide.Left -> drawLine(color, Offset(size.width - half, 0f), Offset(size.width - half, size.height), stroke)
            SheetSide.Right -> drawLine(color, Offset(half, 0f), Offset(half, size.height), stroke)
        }
    }
