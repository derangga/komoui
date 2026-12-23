package com.komoui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.komoTypography
import com.komoui.themes.styles
import com.komoui.utils.animatedBackground
import com.komoui.utils.komoSelectable

private const val TAB_ANIMATION_MS = 200

/**
 * Tab bar with content below it. Changing tabs slides the selected indicator to the new
 * trigger and slides the content in from the side of the change.
 *
 * @param selectedTabIndex The index of the currently selected tab.
 * @param onTabSelected Callback invoked when a tab is selected.
 * @param tabs List of tab names.
 * @param modifier The modifier to be applied to the tabs container.
 * @param content Composable content for each tab. Render from the `tabIndex` argument, not from
 * your own selected-tab state: during the slide the outgoing and incoming tabs are composed at
 * the same time, each with its own index.
 */
@Composable
fun Tabs(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>,
    modifier: Modifier = Modifier,
    content: @Composable (tabIndex: Int) -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier = modifier) {
        TabsList(
            selectedTabIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
            tabs = tabs
        )

        AnimatedContent(
            targetState = selectedTabIndex,
            transitionSpec = {
                val forward = (targetState > initialState) != isRtl
                val dir = if (forward) 1 else -1
                val spec = tween<IntOffset>(TAB_ANIMATION_MS)
                (slideInHorizontally(spec) { it * dir } + fadeIn(tween(TAB_ANIMATION_MS)))
                    .togetherWith(
                        slideOutHorizontally(spec) { -it * dir } + fadeOut(tween(TAB_ANIMATION_MS))
                    )
                    .using(SizeTransform(clip = true))
            },
            label = "TabsContent",
        ) { index ->
            content(index)
        }
    }
}

/**
 * Row of equal-width tab triggers with a selected indicator that slides between them.
 *
 * @param selectedTabIndex The index of the currently selected tab.
 * @param onTabSelected Callback invoked when a tab is selected.
 * @param tabs List of tab names.
 * @param modifier The modifier to be applied to the tabs container.
 */
@Composable
fun TabsList(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>,
    modifier: Modifier = Modifier
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    BoxWithConstraints(
        modifier = modifier
            .background(
                color = styles.muted,
                shape = RoundedCornerShape(radius.md)
            )
            .padding(4.dp)
    ) {
        // Triggers use weight(1f), so each one is exactly maxWidth / tabs.size wide.
        val showIndicator = constraints.hasBoundedWidth && selectedTabIndex in tabs.indices
        val tabWidth = if (tabs.isEmpty() || !constraints.hasBoundedWidth) 0.dp else maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedTabIndex.coerceAtLeast(0),
            animationSpec = tween(TAB_ANIMATION_MS),
            label = "indicatorOffset"
        )

        if (showIndicator) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(radius.sm))
                        .background(styles.background)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEachIndexed { index, tab ->
                TabsTriggerImpl(
                    text = tab,
                    isSelected = selectedTabIndex == index,
                    onClick = { onTabSelected(index) },
                    drawSelectedBackground = !showIndicator,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * @param text The text to display.
 * @param isSelected Whether the tab is currently selected.
 * @param onClick Callback invoked when the tab is clicked.
 * @param modifier The modifier to be applied to the tab.
 */
@Composable
fun TabsTrigger(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabsTriggerImpl(
        text = text,
        isSelected = isSelected,
        onClick = onClick,
        drawSelectedBackground = true,
        modifier = modifier
    )
}

@Composable
private fun TabsTriggerImpl(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    drawSelectedBackground: Boolean,
    modifier: Modifier = Modifier
) {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius
    // Inside TabsList the sliding indicator draws the selected background, so the trigger stays clear.
    val backgroundColor = animateColorAsState(
        targetValue = when {
            // Alpha 0 of the selected color, so switching to it does not flash dark mid-way.
            !drawSelectedBackground -> styles.background.copy(alpha = 0f)
            isSelected -> styles.background
            else -> styles.muted
        },
        animationSpec = tween(TAB_ANIMATION_MS),
        label = "backgroundColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected)
            styles.foreground
        else
            styles.mutedForeground,
        animationSpec = tween(TAB_ANIMATION_MS),
        label = "textColor"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius.sm))
            .animatedBackground(RectangleShape) { backgroundColor.value }
            .komoSelectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.Tab,
                shape = RoundedCornerShape(radius.sm),
            )
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = if (isSelected) MaterialTheme.komoTypography.bodyMedium
            else MaterialTheme.komoTypography.body
        )
    }
}

/**
 * KomoUI-style TabsContent component
 */
@Composable
fun TabsContent(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        content()
    }
}
