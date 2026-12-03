# Charts

Everything is in `com.komoui.components.charts`. `PieChart`, `RadialChart`, `ChartLegend`, stacked and horizontal bars are not in 0.4.1.

## Bar, Line, Area

All three take a `List<ChartSeries>`. Series share the x-categories of the first one.

```kotlin
import com.komoui.components.charts.AreaChart
import com.komoui.components.charts.BarChart
import com.komoui.components.charts.ChartPoint
import com.komoui.components.charts.ChartSeries
import com.komoui.components.charts.LineChart
import com.komoui.themes.styles

@Composable
fun SeriesChartExample() {
    val series = listOf(
        ChartSeries(
            key = "desktop",
            label = "Desktop",
            color = MaterialTheme.styles.chart1,
            points = listOf(ChartPoint("Jan", 186f), ChartPoint("Feb", 305f)),
        ),
    )

    BarChart(series = series, modifier = Modifier.fillMaxWidth(), showLegend = true)
    LineChart(series = series, modifier = Modifier.fillMaxWidth(), smooth = true)
    AreaChart(series = series, modifier = Modifier.fillMaxWidth(), gradientFill = true)
}
```

## Pie, Donut, Radial

```kotlin
import com.komoui.components.charts.PieChart
import com.komoui.components.charts.PieSlice
import com.komoui.components.charts.RadialChart
import com.komoui.components.charts.RadialItem

@Composable
fun PolarChartExample() {
    PieChart(
        data = listOf(
            PieSlice("chrome", "Chrome", 275f, MaterialTheme.styles.chart1),
            PieSlice("safari", "Safari", 200f, MaterialTheme.styles.chart2),
        ),
        innerRadiusFraction = 0.6f,
        showLegend = true,
    )
    RadialChart(
        data = listOf(RadialItem("done", "Done", 72f, MaterialTheme.styles.chart1)),
        maxValue = 100f,
        centerContent = { Text("72%") },
    )
}
```

`innerRadiusFraction` above 0 turns a pie into a donut.

## Tips

- Use `MaterialTheme.styles.chart1` to `chart5` for colors.
- `chartHeight` sets the plot height. A pie or radial chart is a square of that size.
- `remember` a custom `ChartAxisOptions` and its formatter lambdas, so the chart does not redraw its caches on every recomposition.
