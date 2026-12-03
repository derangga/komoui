package com.komoui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius

/** Direction in which a [ButtonGroup] lays out its items. */
enum class ButtonGroupOrientation {
    /** Items sit side by side; only the first and last keep their start and end corners. */
    Horizontal,

    /** Items are stacked; only the first and last keep their top and bottom corners. */
    Vertical
}

/** Scope of [ButtonGroup]'s content. Declare each member with [item]. */
class ButtonGroupScope internal constructor() {
    internal val items = mutableListOf<@Composable () -> Unit>()

    /** Adds one member, typically a [Button] or [IconButton], which takes its joined shape from its position. */
    fun item(content: @Composable () -> Unit) {
        items += content
    }
}

/** Shape a [Button] or [IconButton] uses by default while inside a [ButtonGroup] item; `null` outside one. */
internal val LocalButtonGroupShape = compositionLocalOf<Shape?> { null }

private val ButtonGroupBorderWidth = 1.dp

/**
 * Pure shape-position logic: the first item keeps its start (or top) corners, the last keeps its
 * end (or bottom) corners, middle items are square and a single item keeps every corner.
 */
internal fun buttonGroupItemShape(
    index: Int,
    count: Int,
    orientation: ButtonGroupOrientation,
    radius: Dp
): Shape {
    val first = index == 0
    val last = index == count - 1
    val none = 0.dp
    return when (orientation) {
        ButtonGroupOrientation.Horizontal -> RoundedCornerShape(
            topStart = if (first) radius else none,
            topEnd = if (last) radius else none,
            bottomEnd = if (last) radius else none,
            bottomStart = if (first) radius else none
        )
        ButtonGroupOrientation.Vertical -> RoundedCornerShape(
            topStart = if (first) radius else none,
            topEnd = if (first) radius else none,
            bottomEnd = if (last) radius else none,
            bottomStart = if (last) radius else none
        )
    }
}

/**
 * Joins buttons edge to edge like shadcn/ui's Button Group. Each [ButtonGroupScope.item] gets a
 * corner shape from its position, and adjacent items overlap by the border width so outline
 * buttons share a single 1dp line.
 *
 * Inside a group a button skips its 48dp minimum touch target so items touch visually; an
 * explicit `shape` on a button still wins. An item should contain just the button: the joined
 * shape is reset for anything composed inside the button's own content, but an overlay composed
 * as a sibling within the same item still sees it.
 *
 * @param modifier The modifier to be applied to the group container.
 * @param orientation Whether items are laid out in a row or a column.
 * @param content Declares the items via [ButtonGroupScope.item].
 */
@Composable
fun ButtonGroup(
    modifier: Modifier = Modifier,
    orientation: ButtonGroupOrientation = ButtonGroupOrientation.Horizontal,
    content: ButtonGroupScope.() -> Unit
) {
    val items = ButtonGroupScope().apply(content).items
    val radius = MaterialTheme.radius.md
    val overlap = Arrangement.spacedBy(-ButtonGroupBorderWidth)
    val rendered: @Composable () -> Unit = {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalButtonGroupShape provides buttonGroupItemShape(index, items.size, orientation, radius)
            ) { item() }
        }
    }
    when (orientation) {
        ButtonGroupOrientation.Horizontal -> Row(modifier, horizontalArrangement = overlap) { rendered() }
        ButtonGroupOrientation.Vertical -> Column(modifier, verticalArrangement = overlap) { rendered() }
    }
}
