package com.komoui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.komoui.themes.komoStrings
import com.komoui.themes.komoTypography
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.utils.KomoIcons
import com.komoui.utils.rememberAnchoredPopupPositionProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TypeAheadResetMillis = 500L

/**
 * The popup list behind [Select], [ComboBox] and [MultiSelect].
 *
 * One option is highlighted at a time, by arrow key, typing or mouse. The highlight is an index, not
 * focus: focus stays on the popup, or on its search field, so typing never leaves the field.
 *
 * @param filter Narrows the options to a search query. Null hides the search field, and typing then
 *   jumps to an option instead.
 * @param multiple Exposes the rows as checkboxes rather than single picks.
 * @param onQueryChange Receives each new search text, and "" when the popup closes with a search left in it.
 * @param loading Shows a spinner while there are no options, and announces the loading state.
 */
@Composable
internal fun <T> OptionPopup(
    options: List<T>,
    label: (T) -> String,
    isSelected: (T) -> Boolean,
    onPick: (T) -> Unit,
    onDismiss: () -> Unit,
    width: Dp,
    optionEnabled: (T) -> Boolean,
    optionGroup: (T) -> String?,
    filter: ((List<T>, String) -> List<T>)? = null,
    maxHeight: Dp = 200.dp,
    multiple: Boolean = false,
    onQueryChange: ((String) -> Unit)? = null,
    loading: Boolean = false,
) {
    Popup(
        popupPositionProvider = rememberAnchoredPopupPositionProvider(),
        properties = PopupProperties(focusable = true), // Focusable to receive keys and outside clicks
        onDismissRequest = onDismiss
    ) {
        CompositionLocalProvider(LocalFieldState provides null) {
            // Drive visibility from false -> true after composition so the enter transition plays.
            val transitionState = remember { MutableTransitionState(false) }
            transitionState.targetState = true
            AnimatedVisibility(
                visibleState = transitionState,
                // From 1 px, not 0: an Android popup that is laid out with no height loses its focus.
                enter = fadeIn(animationSpec = tween(150)) +
                    expandVertically(animationSpec = tween(150), initialHeight = { 1 })
            ) {
                Box(modifier = Modifier.shadow(1.dp, RoundedCornerShape(MaterialTheme.radius.lg))) {
                    // In here, not outside, so the search field is attached when it asks for focus.
                    OptionList(
                        options = options,
                        label = label,
                        isSelected = isSelected,
                        onPick = onPick,
                        optionEnabled = optionEnabled,
                        optionGroup = optionGroup,
                        modifier = Modifier.width(width).optionPanel(),
                        filter = filter,
                        maxHeight = maxHeight,
                        multiple = multiple,
                        onQueryChange = onQueryChange,
                        loading = loading,
                    )
                }
            }
        }
    }
}

/** The bordered surface that an [OptionList] sits on. */
@Composable
internal fun Modifier.optionPanel(): Modifier {
    val styles = MaterialTheme.styles
    val shape = RoundedCornerShape(MaterialTheme.radius.lg)
    return clip(shape)
        .background(styles.popover)
        .border(1.dp, styles.border, shape)
        .padding(8.dp)
}

/**
 * The search field and rows of [OptionPopup], also used by [Command].
 *
 * @param autoFocus Takes focus when it appears.
 * @param optionIcon A decorative icon at the start of a row.
 * @param optionShortcut Text at the end of a row.
 * See [OptionPopup] for the other parameters.
 */
@Composable
internal fun <T> OptionList(
    options: List<T>,
    label: (T) -> String,
    isSelected: (T) -> Boolean,
    onPick: (T) -> Unit,
    optionEnabled: (T) -> Boolean,
    optionGroup: (T) -> String?,
    modifier: Modifier = Modifier,
    filter: ((List<T>, String) -> List<T>)? = null,
    maxHeight: Dp = 200.dp,
    multiple: Boolean = false,
    onQueryChange: ((String) -> Unit)? = null,
    loading: Boolean = false,
    autoFocus: Boolean = true,
    searchPlaceholder: String = MaterialTheme.komoStrings.searchPlaceholder,
    optionIcon: (T) -> ImageVector? = { null },
    optionShortcut: (T) -> String? = { null },
) {
    val styles = MaterialTheme.styles
    var query by remember { mutableStateOf("") }
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    // Disposal covers every way of closing: a pick, a dismiss and a tap on the trigger.
    DisposableEffect(Unit) {
        onDispose { if (query.isNotEmpty()) latestOnQueryChange?.invoke("") }
    }
    val rows by remember(options, filter, optionGroup) {
        derivedStateOf { groupOptions(filter?.invoke(options, query) ?: options, optionGroup) }
    }
    val shown = remember(rows) { rows.flatMap { if (it is OptionRow.Item) listOf(it.option) else emptyList() } }
    val enabledAt: (Int) -> Boolean = { optionEnabled(shown[it]) }

    var highlighted by remember { mutableIntStateOf(shown.indexOfFirst(isSelected).coerceAtLeast(0)) }
    val current = resolveHighlight(highlighted, shown.size, enabledAt)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = rowOf(rows, current))
    val scope = rememberCoroutineScope()
    val moveTo: (Int) -> Unit = { index ->
        highlighted = index
        scope.launch { listState.bringIntoView(rowOf(rows, index)) }
    }

    // Text typed to jump to an option, dropped after a pause.
    var typed by remember { mutableStateOf("") }
    LaunchedEffect(typed) {
        if (typed.isNotEmpty()) {
            delay(TypeAheadResetMillis)
            typed = ""
        }
    }

    // Picks happen on key up, and only after a key down seen here. The key up would otherwise
    // reach the trigger, and an Enter that confirms IME text has no key down.
    var pressedKey by remember { mutableStateOf<Key?>(null) }
    val onKey: (KeyEvent) -> Boolean = handler@{ event ->
        // Read at event time, since several keys can arrive before a recomposition.
        val from = resolveHighlight(highlighted, shown.size, enabledAt)
        val key = event.key
        val isPickKey = key == Key.Enter || key == Key.NumPadEnter ||
            (key == Key.Spacebar && filter == null && typed.isEmpty())
        if (event.type == KeyEventType.KeyUp) {
            if (pressedKey != key) return@handler false
            pressedKey = null
            if (from >= 0) onPick(shown[from])
            return@handler true
        }
        if (event.type != KeyEventType.KeyDown || from < 0) return@handler false
        when {
            key == Key.DirectionDown -> moveTo(nextEnabledIndex(from, 1, shown.size, enabledAt))
            key == Key.DirectionUp -> moveTo(nextEnabledIndex(from, -1, shown.size, enabledAt))
            isPickKey -> pressedKey = key
            filter != null -> return@handler false
            key == Key.MoveHome -> moveTo(resolveHighlight(0, shown.size, enabledAt))
            key == Key.MoveEnd -> moveTo(resolveHighlight(shown.lastIndex, shown.size, enabledAt))
            else -> {
                val char = event.typedChar() ?: return@handler false
                typed += char
                val match = typeAheadIndex(shown.map(label), typed, from, enabledAt)
                if (match >= 0) moveTo(match)
            }
        }
        true
    }

    val focusRequester = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { focusRequester.requestFocus() }
    val loadingDescription = MaterialTheme.komoStrings.loading
    Column(
        modifier = Modifier
            .then(
                if (loading) {
                    Modifier.semantics {
                        contentDescription = loadingDescription
                        liveRegion = LiveRegionMode.Polite
                    }
                } else Modifier
            )
            .onPreviewKeyEvent(onKey)
            // No semantics, unlike focusable(), so screen readers go straight to the options.
            .then(if (filter == null) Modifier.focusRequester(focusRequester).focusTarget() else Modifier)
            .then(modifier)
    ) {
        if (filter != null) {
            Input(
                value = query,
                onValueChange = {
                    if (it != query) onQueryChange?.invoke(it)
                    query = it
                    highlighted = 0
                    listState.requestScrollToItem(0)
                },
                variant = InputVariant.Underlined,
                placeholder = searchPlaceholder,
                // Decorative: the placeholder already names the field.
                leadingIcon = { Icon(KomoIcons.Search, contentDescription = null) },
                singleLine = true,
                focusRequester = focusRequester,
            )
        }
        if (filter != null && shown.isEmpty() && loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Spinner(size = 24.dp)
            }
        } else if (filter != null && shown.isEmpty()) {
            Text(
                text = MaterialTheme.komoStrings.noResultsFound,
                color = styles.mutedForeground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
            ) {
                items(rows) { row ->
                    when (row) {
                        is OptionRow.Header -> Text(
                            text = row.title,
                            color = styles.mutedForeground,
                            style = MaterialTheme.komoTypography.label,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .semantics { heading() }
                        )
                        is OptionRow.Item -> OptionRowContent(
                            text = label(row.option),
                            selected = isSelected(row.option),
                            highlighted = row.index == current,
                            enabled = optionEnabled(row.option),
                            multiple = multiple,
                            icon = optionIcon(row.option),
                            shortcut = optionShortcut(row.option),
                            onHover = { highlighted = row.index },
                            onClick = { onPick(row.option) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRowContent(
    text: String,
    selected: Boolean,
    highlighted: Boolean,
    enabled: Boolean,
    multiple: Boolean,
    icon: ImageVector?,
    shortcut: String?,
    onHover: () -> Unit,
    onClick: () -> Unit,
) {
    val styles = MaterialTheme.styles
    val latestOnHover by rememberUpdatedState(onHover)
    val contentColor = if (highlighted) styles.accentForeground else styles.popoverForeground

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MaterialTheme.radius.sm))
            .background(if (highlighted) styles.accent else Color.Transparent)
            .then(
                if (enabled) {
                    // Movement only: a list scrolling under a resting mouse must not move the highlight.
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Move &&
                                    event.changes.any { it.type == PointerType.Mouse }
                                ) {
                                    latestOnHover()
                                }
                            }
                        }
                    }
                } else {
                    Modifier.alpha(0.5f)
                }
            )
            .focusProperties { canFocus = false }
            .then(
                if (multiple) {
                    Modifier.toggleable(
                        value = selected,
                        enabled = enabled,
                        role = Role.Checkbox,
                        onValueChange = { onClick() }
                    )
                } else {
                    Modifier.clickable(enabled = enabled, onClick = onClick)
                }
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = styles.mutedForeground,
                modifier = Modifier.padding(end = 8.dp).size(16.dp)
            )
        }
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.komoTypography.body,
            modifier = Modifier.weight(1f)
        )
        if (shortcut != null) {
            Text(
                text = shortcut,
                color = styles.mutedForeground,
                style = MaterialTheme.komoTypography.label,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        if (selected) {
            Icon(
                imageVector = KomoIcons.Check,
                // A checkbox row already announces its state.
                contentDescription = if (multiple) null else MaterialTheme.komoStrings.selected,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Opens a closed [Select], [ComboBox] or [MultiSelect] with the up and down arrow keys. */
internal fun Modifier.openOnArrowKeys(enabled: Boolean, onOpen: () -> Unit): Modifier =
    onPreviewKeyEvent { event ->
        val opens = enabled && event.type == KeyEventType.KeyDown &&
            (event.key == Key.DirectionDown || event.key == Key.DirectionUp)
        if (opens) onOpen()
        opens
    }

/** The letter, digit or space this key types, or null for shortcuts and other keys. */
private fun KeyEvent.typedChar(): Char? {
    if (isCtrlPressed || isMetaPressed || isAltPressed) return null
    val code = utf16CodePoint
    if (code !in 1..Char.MAX_VALUE.code) return null
    return code.toChar().takeIf { it.isLetterOrDigit() || it == ' ' }
}

/** Scrolls just enough to show row [index] in full. */
private suspend fun LazyListState.bringIntoView(index: Int) {
    val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) scrollToItem(index)
    val row = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val above = row.offset - layoutInfo.viewportStartOffset
    val below = row.offset + row.size - layoutInfo.viewportEndOffset
    when {
        // scrollToItem put the row at the top; coming from above, it belongs at the bottom.
        index > lastVisible -> scrollBy(below.toFloat())
        above < 0 -> scrollBy(above.toFloat())
        below > 0 -> scrollBy(below.toFloat())
    }
}

internal sealed interface OptionRow<out T> {
    data class Header(val title: String) : OptionRow<Nothing>

    /** [index] counts options only, not headers. */
    data class Item<out T>(val option: T, val index: Int) : OptionRow<T>
}

/** Rows in display order: options without a group first, then each group in order of first appearance. */
internal fun <T> groupOptions(options: List<T>, group: (T) -> String?): List<OptionRow<T>> {
    val groups = options.groupBy(group)
    val rows = mutableListOf<OptionRow<T>>()
    var index = 0
    groups[null]?.forEach { rows += OptionRow.Item(it, index++) }
    groups.forEach { (title, members) ->
        if (title != null) {
            rows += OptionRow.Header(title)
            members.forEach { rows += OptionRow.Item(it, index++) }
        }
    }
    return rows
}

/** Row to scroll to for option [index]. The first option maps to row 0, so a header above it shows too. */
internal fun rowOf(rows: List<OptionRow<*>>, index: Int): Int =
    if (index <= 0) 0 else rows.indexOfFirst { it is OptionRow.Item<*> && it.index == index }.coerceAtLeast(0)

/** The enabled option at [index], else the nearest one after it, else before it. -1 when there is none. */
internal fun resolveHighlight(index: Int, count: Int, enabled: (Int) -> Boolean): Int {
    if (count == 0) return -1
    val start = index.coerceIn(0, count - 1)
    return (start until count).firstOrNull(enabled) ?: (start - 1 downTo 0).firstOrNull(enabled) ?: -1
}

/** The next enabled option from [from] in direction [step] (1 or -1), or [from] at the end of the list. */
internal fun nextEnabledIndex(from: Int, step: Int, count: Int, enabled: (Int) -> Boolean): Int =
    generateSequence(from + step) { it + step }
        .takeWhile { it in 0 until count }
        .firstOrNull(enabled) ?: from

/**
 * The enabled option whose label starts with [typed], searching from [from] and wrapping around, or -1.
 * Repeating one letter steps through the options that start with it.
 */
internal fun typeAheadIndex(labels: List<String>, typed: String, from: Int, enabled: (Int) -> Boolean): Int {
    val repeated = typed.all { it.equals(typed[0], ignoreCase = true) }
    val prefix = if (repeated) typed.take(1) else typed
    // A longer prefix may still match the current option; a single letter moves on.
    val start = if (repeated) from + 1 else from
    return labels.indices
        .map { (start + it) % labels.size }
        .firstOrNull { labels[it].startsWith(prefix, ignoreCase = true) && enabled(it) } ?: -1
}

/** Options whose [label] contains [query] (case-insensitive); a blank query keeps every option. */
internal fun <T> filterOptions(options: List<T>, query: String, label: (T) -> String): List<T> =
    if (query.isBlank()) options else options.filter { label(it).contains(query, ignoreCase = true) }
