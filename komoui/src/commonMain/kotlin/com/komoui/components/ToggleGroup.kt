package com.komoui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.komoui.themes.radius
import com.komoui.themes.styles

/** How many items of a [ToggleGroup] can be pressed at once. */
enum class ToggleGroupType {
    /** At most one item; tapping the pressed item clears the selection. */
    Single,

    /** Any number of items; tapping an item toggles it. */
    Multiple
}

/**
 * Scope exposed to a [ToggleGroup]'s content. Carries the group's selection, type, variant,
 * size and enabled state so child [ToggleGroupItem]s stay in sync without re-passing them.
 */
class ToggleGroupScope internal constructor(
    internal val type: ToggleGroupType,
    internal val values: Set<String>,
    internal val variant: ToggleVariant,
    internal val size: ToggleSize,
    internal val enabled: Boolean,
    internal val onToggle: (String) -> Unit
)

/**
 * A row of joined [Toggle]s with single or multiple selection, like shadcn/ui's Toggle Group.
 *
 * Selection is the set of pressed item values. It is controlled when [values] is non-null
 * (only [values] drives it; update it from [onValuesChange]), otherwise uncontrolled and seeded
 * by [initialValues].
 *
 * @param type [ToggleGroupType.Single] or [ToggleGroupType.Multiple].
 * @param values Controlled selection. Leave `null` for uncontrolled mode.
 * @param initialValues Starting selection in uncontrolled mode.
 * @param onValuesChange Called with the requested new selection when an item is tapped.
 * @param modifier The modifier to be applied to the group container.
 * @param variant The [ToggleVariant] shared by every item.
 * @param size The [ToggleSize] shared by every item.
 * @param enabled When `false` every item is disabled.
 * @param content The items, typically [ToggleGroupItem]s, composed within [ToggleGroupScope].
 */
@Composable
fun ToggleGroup(
    type: ToggleGroupType,
    values: Set<String>? = null,
    initialValues: Set<String> = emptySet(),
    onValuesChange: ((Set<String>) -> Unit)? = null,
    modifier: Modifier = Modifier,
    variant: ToggleVariant = ToggleVariant.Default,
    size: ToggleSize = ToggleSize.Default,
    enabled: Boolean = true,
    content: @Composable ToggleGroupScope.() -> Unit
) {
    var internalValues by remember(initialValues) { mutableStateOf(initialValues) }
    val selected = values ?: internalValues
    val scope = ToggleGroupScope(type, selected, variant, size, enabled) { value ->
        val next = when {
            value in selected -> selected - value
            type == ToggleGroupType.Single -> setOf(value)
            else -> selected + value
        }
        if (values == null) internalValues = next
        onValuesChange?.invoke(next)
    }

    val shape = RoundedCornerShape(MaterialTheme.radius.md)
    val outline = variant == ToggleVariant.Outline
    Row(
        modifier = modifier
            .then(if (type == ToggleGroupType.Single) Modifier.selectableGroup() else Modifier)
            .clip(shape)
            // One outer border, drawn over the items' own borders at the rounded corners.
            .then(if (outline) Modifier.border(1.dp, MaterialTheme.styles.input, shape) else Modifier),
        // Outline items each carry a 1.dp border; overlapping them by 1.dp leaves one divider.
        horizontalArrangement = Arrangement.spacedBy(if (outline) (-1).dp else 0.dp)
    ) {
        scope.content()
    }
}

/**
 * One toggle of a [ToggleGroup]. Must be composed within the group's content, from which it reads
 * the selection, variant, size and enabled state.
 *
 * @param value The value this item adds to the group's selection when pressed.
 * @param modifier The modifier to be applied to the item.
 * @param enabled Disables this item; also disabled when the group is.
 * @param content The label or icon of the item.
 */
@Composable
fun ToggleGroupScope.ToggleGroupItem(
    value: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    ToggleButton(
        pressed = value in values,
        onPressedChange = { onToggle(value) },
        modifier = modifier,
        variant = variant,
        size = size,
        shape = RectangleShape,
        enabled = this.enabled && enabled,
        role = if (type == ToggleGroupType.Single) Role.RadioButton else Role.Checkbox,
        reserveTouchTarget = false,
        content = { content() }
    )
}
