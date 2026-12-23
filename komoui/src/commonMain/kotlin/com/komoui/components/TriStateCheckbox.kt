package com.komoui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState

/**
 * A [Checkbox] with a third, indeterminate state, drawn as a dash. Typically the parent of a group
 * of checkboxes where only some are checked.
 *
 * @param state Whether the checkbox is on, off or indeterminate.
 * @param onClick Called on click. The caller decides the next [state]. When `null` the checkbox is
 *      display only, with no click handling or minimum touch target.
 * @param modifier The modifier to be applied to the checkbox.
 * @param enabled Controls the enabled state of the checkbox.
 * @param colors [CheckboxStyle] used for this checkbox. The indeterminate state uses the checked
 *      colors. See [CheckboxDefaults.colors].
 */
@Composable
fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CheckboxStyle = CheckboxDefaults.colors()
) {
    CheckboxImpl(state, onClick, modifier, enabled, colors)
}
