# KomoUI migration guide

This guide covers three upgrades:

- [0.5.0 to 0.6.0](#050-to-060)
- [0.4.1 to 0.5.0](#041-to-050)
- [`shadcn-ui-kmp` 0.2.x to KomoUI 0.3.0](#migrating-from-shadcn-ui-kmp-to-komoui). If you still use `shadcn-ui-kmp`, follow this one first.

## 0.5.0 to 0.6.0

Your source compiles without changes, unless you pass the icons of a date picker, the `cell` of a `DataTableColumn` or the `pagination` of a `DataTable` by position inside the parentheses. Name those arguments. Libraries that call `Select`, `ComboBox`, `Calendar`, `DatePicker`, `DateRangePicker`, `DataTable` or `KomoStrings` must be recompiled against 0.6.0, because these gained parameters.

**New components**

`RangeSlider`, `Command` and `CommandDialog`.

**Theme**

- Plain Material 3 components now follow your KomoUI colors. Before, `KomoTheme` gave them the stock Material colors unless you passed your own. To keep the old look:

  ```kotlin
  KomoTheme(
      materialLightColors = lightColorScheme(),
      materialDarkColors = darkColorScheme(),
  ) {
      // screens
  }
  ```

- For the same reason, sidebar tooltips, plain Material snackbars, and text selection handles and highlights now use your theme's colors.
- `komoRadius(12.dp)` builds every corner size from one value. Your own `KomoRadius` objects keep working.

**Forms**

- The control inside a `Field` now takes the field's error, disabled state and label. You no longer need to repeat `isError` and `enabled` on it. A control that you left out of the error or disabled state on purpose now changes with the field.
- Screen readers announce the field's own error message instead of "Invalid input". `Select`, `ComboBox`, `MultiSelect` and the date and time pickers now announce errors too.

**Lists and menus**

- `Select` and `ComboBox` highlight one option at a time: the selected one when the list opens, or else the first one you can pick. Arrow keys, typing and the mouse move the highlight. A selected option that is not highlighted shows only its check mark.
- `ComboBox` now opens with the same short animation as `Select`.
- `ComboBox` takes options of any type through `label`, and can search on a server through `onQueryChange` and `loading`.
- `DropdownMenuItem` is also highlighted on hover and keyboard focus.
- Cmd+B or Ctrl+B toggles the sidebar while something inside `SidebarProvider` has focus.

**Text**

More built-in text now comes from `KomoStrings`, such as "Loading" and the default placeholders. If you translate KomoUI, add the new keys. Until then they stay in English. Chart descriptions for screen readers are not translatable yet.

**Checkbox and DataTable**

- A `Checkbox` with `onCheckedChange = null` is display only. It no longer takes the tap or reserves a 48 dp touch target, so a clickable parent row works.
- The `DataTable` header checkbox shows a dash when only some rows on the page are selected. Clicking it then selects the whole page.
- `DataTable` can show data that a server sorts and pages: set `totalItems` and `loading`. See the KDoc of `DataTable` for an example.
- A `DataTableColumn` with a `weight` shares the free width of the table, and `hiddenColumnIds` hides columns.
- `DataTable` sorts again for every new `items` list. If you derive the list, for example by filtering, wrap it in `remember`.

**First day of week**

`Calendar`, `DatePicker` and `DateRangePicker` take `firstDayOfWeek`, for example `DayOfWeek.MONDAY`. The default is still Sunday.

**Range calendar**

- A range `Calendar` and `DateRangePicker` show two months side by side when they have at least 536 dp of width. The two-month header has plain titles and no month or year selectors. To keep a `Calendar` at one month, pass `Modifier.widthIn(max = 300.dp)`.
- The month and year text defaults to the theme's `foreground` color. It was black in dark mode when no `Surface` set a content color.
- The range is drawn with rounded start and end days, and its band is rounded where a week wraps.
- A range `Calendar` now crashes inside a parent that asks for intrinsic sizes, such as `Modifier.height(IntrinsicSize.Min)` or the content of `DropdownMenu`. Use `Popover` or a fixed size instead.

**Charts**

Scrollable charts limit their content to 262,000 px, because wider content could crash.

## 0.4.1 to 0.5.0

```diff
- implementation("io.github.derangga:komoui:0.4.1")
+ implementation("io.github.derangga:komoui:0.5.0")
```

### Toolchain requirements

| | 0.4.1 was built with | 0.5.0 needs |
|---|---|---|
| Kotlin | 2.2.20 | 2.4 or newer (built with 2.4.21) |
| Compose Multiplatform | 1.10.2 | 1.13.0 or newer |
| Android Gradle Plugin | 8.11.2 | 9.1.0 or newer |
| Android `compileSdk` | 36 | 37.1 or newer |
| kotlinx-datetime | 0.7.1 | 0.8.0 or newer |

The Android Gradle Plugin minimum comes from `androidx.compose.foundation` 1.13.0, which requires it in its AAR metadata. Moving from 8.x is a major upgrade, so plan for new Gradle and plugin versions too. `minSdk` stays at 24.

Set `compileSdk` 37.1 like this:

```kotlin
android {
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
}
```

### Removed `iosX64` target

KomoUI no longer publishes `iosX64`, the iOS simulator target for Intel Macs. Remove it from your targets:

```diff
  kotlin {
-     iosX64()
      iosArm64()
      iosSimulatorArm64()
  }
```

### Dependencies

KomoUI now exposes kotlinx-datetime as part of its API. You no longer need to declare it to use `Calendar` or `DatePicker`. If you keep your own declaration, use 0.8.0 or newer.

KomoUI no longer depends on `components-resources` or `ui-tooling-preview`. In 0.4.1, your iOS code could use them through KomoUI. If your shared or iOS code uses Compose resources or `@Preview` without declaring these libraries, add the ones you use:

```kotlin
commonMain.dependencies {
    implementation("org.jetbrains.compose.components:components-resources:1.13.0")
    implementation("org.jetbrains.compose.ui:ui-tooling-preview:1.13.0")
}
```

KomoUI no longer depends on `material-icons-extended`, which your iOS code could use through KomoUI in 0.4.1. If your shared or iOS code uses Material icons without declaring it, add `org.jetbrains.compose.material:material-icons-extended:1.7.3`.

### DataTable

**`pageSize` is now a controlled value.** Its type changed from `Int = 10` to `Int? = null`, and there is a new `initialPageSize: Int = 10`. A call such as `pageSize = 20` still compiles and still shows 20 rows per page. But the size is fixed by you: if you add the new `pageSizeOptions` selector, or call `setPageSize` in a custom pagination slot, the table keeps showing 20 rows until you update `pageSize`.

If 20 is only the starting size, use `initialPageSize`:

```diff
  DataTable(
      columns = columns,
      items = items,
      rowKey = { it.id },
-     pageSize = 20,
+     initialPageSize = 20,
+     pageSizeOptions = listOf(10, 20, 50),
  )
```

If you want to hold the size yourself, update it in `onPageSizeChange`:

```kotlin
var pageSize by remember { mutableStateOf(20) }

DataTable(
    columns = columns,
    items = items,
    rowKey = { it.id },
    pageSize = pageSize,
    onPageSizeChange = { pageSize = it },
    pageSizeOptions = listOf(10, 20, 50),
)
```

**A reload keeps the page.** This applies when you do not pass `pageIndex`.

- When `items` empties and fills again in one step (100 rows, then 0, then 100), the table stays on its page. 0.4.1 went back to the first page.
- When the rows come back in steps (100, 0, 20, 100), the table moves to the last page that the first non-empty batch has, if yours is past it, and stays there. In this example, at 10 rows per page, that is the second page (index 1).
- When the rows shrink and then grow again, the table stays on the page it was moved to, as in 0.4.1.
- The new `initialPageIndex` is held while rows are still loading. The table shows the last page it has until enough rows arrive, unless the user navigates or the page size changes while rows are shown.

**The footer looks different.**

- The default pagination is now numbered pages, centered. Before, it was Previous and Next buttons at the end.
- `DefaultPagination` has a new `alignment` parameter, which defaults to `Alignment.CenterHorizontally`.
- The "Page X of Y" text is gone, also when you use a custom `pagination` slot.

To move the pager to the end and add the page text on its own line above it (this does not put the text back in the summary row):

```kotlin
pagination = {
    Text(
        text = MaterialTheme.komoStrings.pageIndicator(page + 1, pageCount),
        color = MaterialTheme.styles.mutedForeground,
        style = MaterialTheme.typography.bodySmall
    )
    DefaultPagination(Alignment.End)
}
```

**Other source changes.**

- New parameters sit between the old ones. If you pass `DataTable` arguments by position, switch to named arguments.
- `PaginationScope` has new members: `pageSize`, `pageSizeOptions` and `setPageSize`. If you implement this interface yourself, add them.

### Text fields

`Input`, `InputGroup` and `InputOTP` are now built on Compose's state-based text fields. Their `value` and `onValueChange` parameters, and those of `Textarea`, `SidebarInput` and `ComboBox`, work as before.

**Source change.** `Input` and `InputGroup` no longer take `visualTransformation`. In its place is `outputTransformation: OutputTransformation? = null`, which edits the displayed text without changing `value`. Rewrite your `VisualTransformation` as an `OutputTransformation`. You no longer write an offset mapping:

```diff
  Input(
      value = phone,
      onValueChange = { phone = it },
-     visualTransformation = VisualTransformation { text ->
-         TransformedText(AnnotatedString("+62 " + text.text), PrefixOffsetMapping(4)) // your OffsetMapping
-     },
+     outputTransformation = OutputTransformation { insert(0, "+62 ") },
  )
```

For passwords, use the new `textObfuscationMode` parameter, which is the last one:

```diff
  Input(
      value = password,
      onValueChange = { password = it },
-     visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
+     textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
  )
```

Import `TextObfuscationMode` from `androidx.compose.foundation.text.input`. When `textObfuscationMode` is not null, the field is a Compose `BasicSecureTextField`:

- It is always a single line. `singleLine`, `maxLines` and `minLines` are ignored.
- `outputTransformation` is ignored.
- Its text cannot be copied or cut, also while it is visible.
- It uses a password keyboard without auto-correct, unless your `keyboardOptions` say otherwise.
- To show and hide the password, switch between modes as above. Switching to or from `null` replaces the field, which loses focus.

**Keyboard actions.** `keyboardActions` still takes `KeyboardActions`. The callback is now chosen from `keyboardOptions.imeAction`, not from the action the keyboard sends:

- With no `imeAction`, `onDone` runs when a soft keyboard sends an action, such as Done on a single-line field or on an Android number keyboard. A new line in a multi-line field does not run it.
- Hardware Enter on a single-line field with no `imeAction` runs no callback, as in 0.4.1.
- If a keyboard sends a different action than the one you asked for, the callback for the one you asked for runs. With no `imeAction`, that is `onDone`.

### Drawer

The default `sheetState` of `Drawer` is now `rememberBottomSheetState(initialValue = SheetValue.Hidden)`, because Material 3 deprecated `rememberModalBottomSheetState`. A short drawer now has a partially expanded state too, and `sheetState.show()` goes to it. To allow only the expanded state:

```kotlin
Drawer(
    // ...
    sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    ),
)
```

This needs `@OptIn(ExperimentalMaterial3Api::class)`.

### Localized strings

`KomoStrings` has three new strings: `currentPage`, `more` and `rowsPerPage`. Translate them if you override the defaults. `currentPage` and `more` come right after `next`. If you construct `KomoStrings` with positional arguments, the code can still compile but put later strings in the wrong fields, so switch to named arguments.

`DataTable` no longer shows `pageIndicator` as text. The default pagination uses it as the screen reader state of the current page.

### Tabs

The content of `Tabs` now slides when the selected tab changes. This affects your `content` lambda:

- Render from the `tabIndex` argument, not from your own selected-tab state. The old and new tab are both on screen during the slide.
- State you `remember` inside `content` is not kept across tab changes. Move it above `Tabs` if you need to keep it.
- Several top-level composables in `content` now draw on top of each other. Wrap them in a `Column`.

```diff
  Tabs(selectedTabIndex = selected, onTabSelected = { selected = it }, tabs = tabs) { tabIndex ->
-     TabTitle(selected)
-     TabBody(selected)
+     Column {
+         TabTitle(tabIndex)
+         TabBody(tabIndex)
+     }
  }
```

`Tabs` and `TabsList` also no longer support intrinsic measurement. Do not place them in a parent sized with `IntrinsicSize`.

### Sonner toasts

- Toasts shown by `SonnerHost` can now be swiped away, including ones with an indefinite duration. `SonnerProvider.showMessage` and `showError` have no option to turn this off. For a toast that cannot be swiped, show it on your host state with `dismissible = false`: `hostState.showSonner(SonnerEvent(message = "Uploading", dismissible = false))`. If you build a `SonnerVisualsImpl` yourself, set `dismissible = false` there.
- `Success` toasts are now solid green with white content.
- `Loading` toasts now show a spinner.
- `SonnerEvent` has a new optional `dismissOn: Job?`. Existing code needs no change.

### Charts

**Source change.** `LineChart` and `AreaChart` have a new `showPoints` parameter before `animate`. If you pass arguments by position, switch to named arguments. Otherwise a value meant for `animate` can end up in `showPoints`.

**Behavior changes.**

- The y-axis now uses round steps (1, 2 or 5 times a power of ten). The axis range and number of ticks can differ from before, and `yTickCount` is only a target. A `yDomain` you set is still used exactly.
- When x-axis labels are too wide to fit, charts now draw only some of them and keep them inside the plot. 0.4.1 drew every label. To show more, shorten them with `xLabelFormatter`, or use `scrollable = true` with a larger `minColumnWidth`.
- With the default `yLabelFormatter`, tooltips and bar value labels now show full values (`1234`) instead of short ones (`1.2K`). A custom formatter applies to the axis, tooltips and value labels.
- Tapping a column now keeps its tooltip open until you tap it again.
- Tooltips now work in scrollable charts. Long-press and drag to move across columns. To keep tooltips off, pass `showTooltip = false`.
- When data changes, values now animate from old to new instead of replaying the intro. Pass `animate = false` to turn animation off.
- Smooth lines use a different curve that never goes past your data points.
- Bars are rounded only at the end away from zero, and other columns are dimmed while one is selected.
- The screen reader description now gives the minimum, maximum and latest value of each series. Update UI tests that match the old text.

### Other behavior changes

- The focus ring now shows only for keyboard focus. This applies to `komoClickable`, `komoToggleable`, `komoSelectable`, and the field borders of `ComboBox`, `Select`, `DatePicker` and `DateRangePicker`.
- In a multi-line `Input`, the placeholder now sits on the first line.

### New in 0.5.0

0.5.0 also adds desktop (JVM) and web (wasmJs) targets and new components. You do not need to change existing code for them.

# Migrating from `shadcn-ui-kmp` to KomoUI

KomoUI (`io.github.derangga:komoui`) is the rebranded continuation of `shadcn-ui-kmp`. The old artifact `io.github.derangga:shadcn-ui-kmp:0.2.2` is **end-of-life** and will receive no further releases. This part is the migration checklist for moving an existing project from `0.2.x` to KomoUI `0.3.0`.

## Why the rename?

"shadcn" is the personal brand of the original creator of shadcn/ui. To avoid potential brand confusion and respect the upstream author's preferences, the library has been rebranded to KomoUI ("Kotlin Modern UI"). The MIT license, technical scope, and design language are unchanged.

## Coordinate change

```diff
- implementation("io.github.derangga:shadcn-ui-kmp:0.2.2")
+ implementation("io.github.derangga:komoui:0.3.0")
```

## Package renames

| Old | New |
|---|---|
| `com.shadcn.ui.components.*` | `com.komoui.components.*` |
| `com.shadcn.ui.components.sidebar.*` | `com.komoui.components.sidebar.*` |
| `com.shadcn.ui.components.sooner.*` | `com.komoui.components.sooner.*` |
| `com.shadcn.ui.components.charts.*` | `com.komoui.components.charts.*` |
| `com.shadcn.ui.themes.*` | `com.komoui.themes.*` |
| `com.shadcn.ui.utils.*` | `com.komoui.utils.*` |
| `com.shadcn.ui.kmp.*` | `com.komoui.kmp.*` |

A bulk find-and-replace on `com.shadcn.ui` → `com.komoui` covers all imports. From KomoUI 0.4.0 the toast package is `com.komoui.components.sonner`, so rename `sooner` to `sonner` when you move to 0.4.0 or newer.

## API renames

| Old identifier | New identifier |
|---|---|
| `ShadcnTheme { … }` | `KomoTheme { … }` |
| `ShadcnStyles` | `KomoStyles` |
| `ShadcnRadius` | `KomoRadius` |
| `ShadcnTheme(shadcnLightColors = …, shadcnDarkColors = …, shadcnRadius = …)` | `KomoTheme(komoLightColors = …, komoDarkColors = …, komoRadius = …)` |

`MaterialTheme.styles`, `MaterialTheme.radius`, and `MaterialTheme.isDark` extension properties keep their names — only the underlying types renamed.

Component composables (`Button`, `Card`, `Dialog`, `Calendar`, …) remain unprefixed and keep the same signatures.

## Before / after — Gradle

```diff
  dependencies {
-     implementation("io.github.derangga:shadcn-ui-kmp:0.2.2")
+     implementation("io.github.derangga:komoui:0.3.0")
  }
```

## Before / after — application code

```diff
- import com.shadcn.ui.components.Button
- import com.shadcn.ui.themes.ShadcnTheme
+ import com.komoui.components.Button
+ import com.komoui.themes.KomoTheme

  setContent {
-     ShadcnTheme {
+     KomoTheme {
          Button(onClick = { /* … */ }) { Text("Submit") }
      }
  }
```

## Repository

The GitHub repository has been renamed `derangga/shadcn-ui-kmp` → `derangga/komoui`. The old URL redirects automatically via GitHub.

## Questions?

Open an issue on [github.com/derangga/komoui](https://github.com/derangga/komoui/issues).
