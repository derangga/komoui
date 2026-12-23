# Chart components

Hand-rolled Compose Multiplatform chart primitives in `commonMain` (Android + iOS). No external charting lib. All shared logic lives in `ChartCommon.kt` next to this file; `MPAndroidChart` was used as a design reference only.

Public charts: `BarChart` (grouped or stacked, vertical or horizontal), `LineChart`, `AreaChart`, `PieChart` (pie and donut) and `RadialChart`, plus the public `ChartLegend`. The Cartesian vertical charts are thin wrappers over the internal `ChartScaffold`; horizontal bars use `HorizontalBarPlot`; pie and radial use `PolarChartCommon.kt`. Demo lives at `composeApp/src/commonMain/kotlin/com/komoui/demo/pages/components/ChartPage.kt`. Pure helpers are unit-tested in `komoui/src/commonTest/kotlin/com/komoui/components/charts/`.

## Pitfalls — read first

These cost real debug time. Don't repeat them.

### 1. A draw node collapses to 0 height unless you give it a FIXED height

`Canvas` / `Spacer` only takes a non-zero size when `Constraints.hasFixedHeight` (i.e. `minHeight == maxHeight`). `defaultMinSize(minHeight = X.dp)` only lifts the minimum — `maxHeight` stays whatever the parent gave it (often `Infinity` inside a scrolling Column), so the node measures to **0** and everything collapses against `plotRect.bottom = 0`.

**Rule:** `ChartScaffold` puts the plot in a `Row(Modifier.height(chartHeight))` and every layer is `Spacer(Modifier.fillMaxSize())`. Keep a `chartHeight: Dp` parameter on every chart; never rely on `defaultMinSize` alone.

### 2. `MaterialTheme.*` only works at the @Composable level, not inside `DrawScope`

Draw and cache lambdas are not `@Composable`. Read theme values into local `val`s first and capture them:

```kotlin
val dotInnerColor = MaterialTheme.styles.popover
val overlay = remember(dotPx, dotInnerColor) { scrubDotsOverlay(dotPx, dotInnerColor) }
```

### 3. Text on the plot needs `TextMeasurer`, and is measured in the cache phase only

Axis and value labels are drawn with `drawText(textLayoutResult = ...)`. Call `textMeasurer.measure(...)` inside a `drawWithCache` block or a `remember`, never in a per-frame draw lambda. Don't position a `Text` composable at data-derived pixel coordinates — it won't align with the grid.

### 4. Gestures: never claim a pointer before you know what the gesture is

`Modifier.chartGestures` shares the pointer stream with `horizontalScroll` and with any vertically scrolling parent. It consumes nothing until the gesture is decided:

- **Tap** (up within long-press timeout and slop): selects the column; tapping the selected column clears it.
- **Horizontal drag past slop**: scrubs, but only when the chart isn't actually scrolling (`scrolls` is true when `horizontalScroll` is attached, and `HorizontalBarPlot` also passes it to leave vertical drags to the parent). A vertical drag is left to the parent.
- **Long press, then drag**: scrubs in either mode. While scrolling, a plain drag before the long press is left to `horizontalScroll`.

Claiming on down (the old `chartScrub`) starved `horizontalScroll`, which is why tooltips used to be disabled in scrollable mode. Don't bring that back.

### 5. Key `remember` on content-equal data

`ChartSeries` / `ChartPoint` are `@Immutable data class`es, so a freshly allocated but equal `series` list doesn't change `remember(series)` keys and doesn't restart the data morph. Keep them data classes. The same goes for lambdas you pass into `ChartScaffold` (`prepareOverlay`, formatters): `remember` them, or use a named `object` like `DefaultYLabelFormatter`. An unstable lambda changes every recomposition and rebuilds the draw caches.

### 6. `BoxWithConstraints` (scrollable only) viewport math is in `Dp`, not `Int`

Inside `BoxWithConstraints`, `maxWidth` is already a `Dp` (NOT `constraints.maxWidth`, which is `Int` pixels):

```kotlin
val viewportDp = maxWidth                       // Dp
val rawContentDp = minColumnWidth * columnCount // Dp
```

A non-scrollable chart uses no subcomposition. `scrollContentWidth` caps the content at `MaxScrollContentPx`, because `Constraints` throws beyond about 262,000 px.

### 7. Y domain and ticks come from `niceAxis`, nothing else

`niceAxis(min, max, tickCount, override, includeZero)` picks a nice 1/2/5 × 10ⁿ step first, then snaps the domain outward to step multiples. Bars pass `forceZeroBaseline = true`; line/area honour `ChartAxisOptions.includeZero` (default `true`; `false` auto-fits the data). Don't hand-roll min/max or equal-split ticks.

### 8. Formatters: ticks are compact, data values are exact

With the default `yLabelFormatter`, tick labels use `formatTick` (step-aware, "1.2K"), while the tooltip, bar value labels and screen-reader summary use `ChartAxisOptions.valueFormatter` → `formatValue` ("1234"). A caller-supplied `yLabelFormatter` is used for all of them.

### 9. Keep per-frame state out of composition and out of the series layer

- Only the scrub overlay layer and the tooltip composable read `scrub.index`. The series layer must never read it, or every scrub frame re-records all bars / paths.
- Animated values and `scrollState.value` are read in draw or layout lambdas (`onDrawBehind`, `Modifier.layout`), not in composition.

### 10. commonTest can't touch `Path`, `TextMeasurer` or the Compose runtime

Android host tests run against a stubbed `Path`. Keep geometry/format logic in pure `internal` functions (`niceAxis`, `xLabelLayout`, `tooltipX`, `barCornerRadii`, `monotoneControlPoints`, `chartSemanticsLabel`, ...) and test those.

## Architecture in 60 seconds

```
ChartCommon.kt
  ├─ model:        ChartPoint, ChartSeries (Bar/Line/Area* are typealiases), ChartAxisOptions
  ├─ axis math:    niceStep, niceAxis, formatTick, formatValue, defaultYFormatter
  ├─ x labels:     xLabelLayout, xLabelStride, clampLabelLeft
  ├─ gestures:     columnAt, Modifier.chartGestures, ChartScrubState
  ├─ cache phase:  prepareAxesAndGrid, prepareYAxis, prepareScrubIndicator, drawScrubDots / scrubDotsOverlay
  ├─ data morph:   seriesValues, lerpValues, SeriesTransition (one FloatArray per series)
  ├─ tooltip:      tooltipX, Modifier.chartTooltipPlacement, ChartTooltip
  ├─ a11y:         chartSemanticsLabel
  └─ ChartScaffold, chartLabelStyle

ChartLegend.kt
  ├─ public:       ChartLegend, ChartLegendItem, ChartLegendPosition
  └─ internal:     ChartLegendLayout, ChartWithLegend, rememberVisibleSeries (hidden-series state + filter)
BarLayout.kt        stack offsets, stacked domain, bar specs, horizontal geometry (pure, tested)
HorizontalBarChart.kt   HorizontalBarPlot, the horizontal layout and draw path
PolarChartCommon.kt     shared pie / radial helpers: angles, selection, tooltip placement, PolarChartLayout

ChartScaffold layout:

  Column(modifier.semantics { contentDescription = chartSemanticsLabel(...) }) {
    Row(.fillMaxWidth().height(chartHeight)) {
      Spacer(yAxisWidth) + drawWithCache(prepareYAxis)        // pinned y-axis
      scrollable ? BoxWithConstraints + horizontalScroll(scrollState) if needsScroll : (no wrapper) {
          Box(content width, chartGestures) {
            Spacer + graphicsLayer + drawWithCache(prepareAxesAndGrid)   // static: grid + x labels
            Spacer + graphicsLayer + drawWithCache(preparePlot)          // series: reads intro progress + morph only
            Spacer + graphicsLayer + drawWithCache(indicator + prepareOverlay)  // overlay: interpolates only while selected
            ScaffoldTooltip(Modifier.chartTooltipPlacement(...))         // reads scrub.index; clamped, animated
          }
      }
    }
  }
```

Each chart supplies `preparePlot: CacheDrawScope.(ChartPlotGeometry) -> DrawScope.(progress: Float) -> Unit`: build paths/rects/brushes from the geometry once, return a lambda that only issues draw calls. `prepareOverlay` is optional (bars: dim the other columns; line/area: scrub dots).

## Recipe — adding a new Cartesian chart

Worked example: `ScatterChart`. Polar charts (`PieChart`, `RadialChart`) don't fit `ChartScaffold`; they are standalone and share `PolarChartCommon.kt`. They read their size only while drawing, laying out and handling taps; don't put it in state, or the chart composes twice.

1. **Reuse the model.** Use `ChartSeries` / `ChartPoint`; add `typealias ScatterSeries = ChartSeries` if you want a chart-specific name.
2. **Create `ScatterChart.kt`** in `components/charts/`. Copy `LineChart.kt` as the template; keep the standard public parameters (`modifier`, `axisOptions`, `showTooltip`, `showLegend`, `animate`, `chartHeight`, `scrollable`, `minColumnWidth`, `legendPosition`, `legendToggleable`, and `scrollState` last). Call `rememberVisibleSeries` and wrap the chart in `ChartWithLegend`, as `LineChart.kt` does; `ChartScaffold` no longer draws the legend.
3. **Read theme colors and px sizes at composable scope**, and `remember` any overlay lambda (pitfalls 2 and 5).
4. **Call `ChartScaffold`** with `topInset` (e.g. `lineChartTopInset(strokeWidth)` so the max point isn't clipped), `forceZeroBaseline`, an optional `prepareOverlay`, and a `preparePlot` that positions points with `geo.positions(geo.values[i])` / `geo.yFor(...)` (y values come from `geo.values`, never `geo.series[i].points`, or the data morph is silently lost; `geo.series` is for colors) and draws them in the returned lambda (`drawCircle` per point). Respect `progress` for the intro animation.
5. **Put the math in pure functions** and add tests in `commonTest` (pitfall 10).
6. **Wire the demo:** add a `ContentPageWithTitle("N. Scatter chart") { ScatterChart(...) }` section to `ChartPage.kt`, with colors from `MaterialTheme.styles.chart1..chart5`.
7. **Verify on both targets:**
   ```bash
   ./gradlew :komoui:allTests
   ./gradlew :composeApp:compileDebugKotlinAndroid
   ./gradlew :komoui:compileKotlinIosSimulatorArm64    # slow first run
   ```

## Files at a glance

- `ChartCommon.kt` — model, axis math, gestures, cache-phase helpers, tooltip, `ChartScaffold`
- `ChartLegend.kt` — public legend, `ChartWithLegend`, hidden-series state
- `BarLayout.kt` / `HorizontalBarChart.kt` — stacked and horizontal bar support
- `PieChart.kt` / `RadialChart.kt` / `PolarChartCommon.kt` — polar charts
- `BarChart.kt` / `LineChart.kt` / `AreaChart.kt` — public charts (`buildLinePath`, `monotoneControlPoints`, `decimateMinMax` live in `LineChart.kt`)
- `komoui/src/commonTest/kotlin/com/komoui/components/charts/` — unit tests for the pure helpers
- `composeApp/src/commonMain/kotlin/com/komoui/demo/pages/components/ChartPage.kt` — demo
- `composeApp/src/commonMain/kotlin/com/komoui/demo/{Route.kt,HomeContent.kt,navigation/MainNavigation.kt}` — demo route wiring (Chart route already exists; only add new demo sections)
