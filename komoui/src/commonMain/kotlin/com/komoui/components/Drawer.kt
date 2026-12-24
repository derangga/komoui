package com.komoui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.komoui.themes.radius
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * A Jetpack Compose Drawer (Bottom Sheet) component for KomoUI.
 * Displays a modal bottom sheet with a title, description, and customizable footer.
 *
 * Closing (whether via [onDismissRequest] or by setting [open] to false) plays the
 * sheet's exit animation before the content is removed from composition.
 *
 * @param onDismissRequest Callback invoked when the user tries to dismiss the drawer (e.g., by swiping down or tapping outside).
 * @param open Boolean state controlling the visibility of the drawer.
 * @param title The composable content for the drawer's title.
 * @param description The composable content for the drawer's description.
 * @param modifier The modifier to be applied to the drawer's content area.
 * @param sheetState The [SheetState] controlling the bottom sheet.
 * @param showCloseButton Whether to render an explicit close (X) button in the header.
 * @param shouldDismissOnBackPress Whether a back press dismisses the drawer.
 * @param footer The composable content for the drawer's footer (e.g., action buttons).
 * @param content The main content of the drawer, placed between the description and the footer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Drawer(
    open: Boolean,
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    description: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
    showCloseButton: Boolean = false,
    shouldDismissOnBackPress: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val styles = MaterialTheme.styles

    // Keep the sheet composed until its hide animation finishes, so closing
    // (programmatic or otherwise) plays the exit animation instead of vanishing.
    var visible by remember { mutableStateOf(open) }
    // True from the start of a hide until the sheet is removed. A reopen in between must call
    // show() itself: ModalBottomSheet only shows itself when it enters composition.
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (open) {
            visible = true
            if (closing) {
                closing = false
                sheetState.show()
            }
        } else if (visible) {
            closing = true
            sheetState.hideUntilDone()
            visible = false
            closing = false
        }
    }

    if (visible) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = styles.background,
            contentColor = styles.foreground,
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            dragHandle = {
                // Custom drag handle with a minimal aesthetic, which is often a simple line
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val strokeWidthPx = 1.dp.toPx()
                            val halfStroke = strokeWidthPx / 2f
                            val cornerRadiusPx = 12.dp.toPx()

                            // Draw the straight top line segment
                            drawLine(
                                color = styles.border,
                                start = Offset(cornerRadiusPx, halfStroke),
                                end = Offset(size.width - cornerRadiusPx, halfStroke),
                                strokeWidth = strokeWidthPx
                            )

                            // Draw the top-left arc segment of the border
                            drawArc(
                                color = styles.border,
                                startAngle = 180f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(0f, 0f),
                                size = Size(cornerRadiusPx * 2, cornerRadiusPx * 2),
                                style = Stroke(width = strokeWidthPx + 2)
                            )

                            // Draw the top-right arc segment of the border
                            drawArc(
                                color = styles.border,
                                startAngle = 270f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(size.width - cornerRadiusPx * 2, 0f),
                                size = Size(cornerRadiusPx * 2, cornerRadiusPx * 2),
                                style = Stroke(width = strokeWidthPx + 2)
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(
                                styles.mutedForeground,
                                RoundedCornerShape(MaterialTheme.radius.full)
                            )
                    )
                }
            },
            properties = ModalBottomSheetProperties(shouldDismissOnBackPress),
        ) {
            CompositionLocalProvider(LocalFieldState provides null) {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    // Header (Title and Description)
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            ProvideTextStyle(
                                value = MaterialTheme.komoTypography.titleLarge.copy(
                                    color = styles.foreground
                                )
                            ) {
                                title()
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            ProvideTextStyle(
                                value = MaterialTheme.komoTypography.body.copy(
                                    color = styles.mutedForeground
                                )
                            ) {
                                description()
                            }
                        }

                        if (showCloseButton) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-12).dp),
                            ) {
                                IconButton(
                                    onClick = onDismissRequest,
                                    size = ButtonSize.IconSm,
                                ) {
                                    Icon(
                                        imageVector = KomoIcons.Close,
                                        contentDescription = MaterialTheme.komoStrings.close,
                                        tint = styles.mutedForeground
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Main Content Slot
                    Column(modifier = Modifier.fillMaxWidth(), content = content)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Footer (Actions)
                    footer?.let {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End, // justify-end
                            verticalAlignment = Alignment.CenterVertically,
                            content = it
                        )
                    }
                }
            }
        }
    }
}

/**
 * A drag, or the sheet's own enter animation, can interrupt [SheetState.hide]; retry until the
 * hide completes or the calling coroutine itself is cancelled.
 */
@OptIn(ExperimentalMaterial3Api::class)
private suspend fun SheetState.hideUntilDone() {
    while (true) {
        try {
            hide()
            return
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            withFrameNanos {}
        }
    }
}

/**
 * Composable for the title of a Drawer.
 * This should be used within the `title` slot of [Drawer].
 */
@Composable
fun DrawerTitle(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        content()
    }
}

/**
 * Composable for the description of a Drawer.
 * This should be used within the `description` slot of [Drawer].
 */
@Composable
fun DrawerDescription(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        content()
    }
}

/**
 * Composable for an action button within a Drawer's `footer` slot.
 * Typically used for the primary action (e.g., "Save changes").
 * Uses [Button] with `ButtonVariant.Default`.
 */
@Composable
fun DrawerAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Button(onClick = onClick, modifier = modifier, variant = ButtonVariant.Default) {
        content()
    }
}

/**
 * Composable for a cancel button within a Drawer's `footer` slot.
 * Typically used for a secondary action (e.g., "Cancel").
 * Uses [Button] with `ButtonVariant.Outline`.
 */
@Composable
fun DrawerCancel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Button(onClick = onClick, modifier = modifier, variant = ButtonVariant.Outline) {
        content()
    }
}
