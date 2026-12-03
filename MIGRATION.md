# KomoUI migration guide

This guide covers two upgrades:

- [0.4.1 to 0.5.0](#041-to-050)
- [`shadcn-ui-kmp` 0.2.x to KomoUI 0.3.0](#migrating-from-shadcn-ui-kmp-to-komoui). If you still use `shadcn-ui-kmp`, follow this one first.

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
