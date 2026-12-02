package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.charts.AreaChart
import com.komoui.components.charts.AreaPoint
import com.komoui.components.charts.AreaSeries
import com.komoui.components.charts.BarChart
import com.komoui.components.charts.BarOrientation
import com.komoui.components.charts.BarPoint
import com.komoui.components.charts.BarSeries
import com.komoui.components.charts.ChartAxisOptions
import com.komoui.components.charts.ChartLegendPosition
import com.komoui.components.charts.LineChart
import com.komoui.components.charts.LinePoint
import com.komoui.components.charts.LineSeries
import com.komoui.themes.styles
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import kotlinx.coroutines.flow.first

private val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")

/** Three series over [months] for the stacked / horizontal / legend demos. */
@Composable
private fun channelSeries(): List<BarSeries> = listOf(
    BarSeries(
        key = "desktop",
        label = "Desktop",
        color = MaterialTheme.styles.chart1,
        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f)).map { (m, v) -> BarPoint(m, v) },
    ),
    BarSeries(
        key = "mobile",
        label = "Mobile",
        color = MaterialTheme.styles.chart2,
        points = months.zip(listOf(80f, 200f, 120f, 190f, 130f, 140f)).map { (m, v) -> BarPoint(m, v) },
    ),
    BarSeries(
        key = "tablet",
        label = "Tablet",
        color = MaterialTheme.styles.chart3,
        points = months.zip(listOf(40f, 60f, 90f, 50f, 70f, 55f)).map { (m, v) -> BarPoint(m, v) },
    ),
)

@Composable
fun ChartPage() {
    Layout {
        Text(
            "Chart",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        )

        Text(
            text = "Bar (grouped, stacked, horizontal), line, and area charts with axis labels, animation, a legend, and a tap or press-and-drag tooltip.",
            style = MaterialTheme.typography.titleMedium,
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Bar chart — multiple series") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    BarSeries(
                        key = "desktop",
                        label = "Desktop",
                        color = MaterialTheme.styles.chart1,
                        points = listOf(
                            BarPoint("Jan", 186f),
                            BarPoint("Feb", 305f),
                            BarPoint("Mar", 237f),
                            BarPoint("Apr", 273f),
                            BarPoint("May", 209f),
                            BarPoint("Jun", 214f),
                        ),
                    ),
                    BarSeries(
                        key = "mobile",
                        label = "Mobile",
                        color = MaterialTheme.styles.chart2,
                        points = listOf(
                            BarPoint("Jan", 80f),
                            BarPoint("Feb", 200f),
                            BarPoint("Mar", 120f),
                            BarPoint("Apr", 190f),
                            BarPoint("May", 130f),
                            BarPoint("Jun", 140f),
                        ),
                    ),
                ),
                showLegend = true,
            )
        }

        ContentPageWithTitle("2. Bar chart with value labels") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    BarSeries(
                        key = "visitors",
                        label = "Visitors",
                        color = MaterialTheme.styles.chart3,
                        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f))
                            .map { (m, v) -> BarPoint(m, v) },
                    ),
                ),
                showValueLabels = true,
            )
        }

        ContentPageWithTitle("2b. Bar chart — negative values (rounded at the far end, active column highlighted)") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    BarSeries(
                        key = "net",
                        label = "Net",
                        color = MaterialTheme.styles.chart2,
                        points = months.zip(listOf(120f, -80f, 60f, -150f, 90f, -30f))
                            .map { (m, v) -> BarPoint(m, v) },
                    ),
                ),
            )
        }

        ContentPageWithTitle("3. Line chart — single series, smooth, with point markers") {
            LineChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                showPoints = true,
                series = listOf(
                    LineSeries(
                        key = "visitors",
                        label = "Visitors",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f))
                            .map { (m, v) -> LinePoint(m, v) },
                    ),
                ),
            )
        }

        ContentPageWithTitle("4. Line chart — multiple series") {
            LineChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    LineSeries(
                        key = "desktop",
                        label = "Desktop",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f))
                            .map { (m, v) -> LinePoint(m, v) },
                    ),
                    LineSeries(
                        key = "mobile",
                        label = "Mobile",
                        color = MaterialTheme.styles.chart2,
                        points = months.zip(listOf(80f, 200f, 120f, 190f, 130f, 140f))
                            .map { (m, v) -> LinePoint(m, v) },
                    ),
                ),
                showLegend = true,
            )
        }

        ContentPageWithTitle("5. Line chart — auto-fit y axis (no zero baseline)") {
            LineChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                axisOptions = ChartAxisOptions(includeZero = false),
                series = listOf(
                    LineSeries(
                        key = "price",
                        label = "Price",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(982f, 1004f, 996f, 1018f, 1009f, 1020f))
                            .map { (m, v) -> LinePoint(m, v) },
                    ),
                ),
            )
        }

        ContentPageWithTitle("6. Area chart with gradient and point markers") {
            AreaChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                showPoints = true,
                series = listOf(
                    AreaSeries(
                        key = "visitors",
                        label = "Visitors",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f))
                            .map { (m, v) -> AreaPoint(m, v) },
                    ),
                ),
            )
        }

        ContentPageWithTitle("7. Bar chart — scrollable (24 weeks)") {
            val weeks = (1..24).map { "W$it" }
            val visits = listOf(
                120f, 145f, 132f, 168f, 192f, 174f, 205f, 188f,
                221f, 240f, 215f, 198f, 230f, 262f, 248f, 271f,
                290f, 275f, 302f, 318f, 295f, 311f, 340f, 358f,
            )
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                series = listOf(
                    BarSeries(
                        key = "visits",
                        label = "Visits",
                        color = MaterialTheme.styles.chart2,
                        points = weeks.zip(visits).map { (w, v) -> BarPoint(w, v) },
                    ),
                ),
                chartHeight = 240.dp,
                scrollable = true,
            )
        }

        ContentPageWithTitle("8. Line chart — scrollable, multi-series (24 weeks), starts at latest") {
            val weeks = (1..24).map { "W$it" }
            val a = listOf(
                120f, 145f, 132f, 168f, 192f, 174f, 205f, 188f,
                221f, 240f, 215f, 198f, 230f, 262f, 248f, 271f,
                290f, 275f, 302f, 318f, 295f, 311f, 340f, 358f,
            )
            val b = listOf(
                60f, 78f, 71f, 90f, 105f, 92f, 118f, 110f,
                132f, 145f, 128f, 119f, 140f, 158f, 149f, 165f,
                178f, 168f, 188f, 196f, 182f, 190f, 210f, 220f,
            )
            val scrollState = rememberScrollState()
            // maxValue is Int.MAX_VALUE until the first layout; wait for the real one, once per show.
            LaunchedEffect(scrollState) {
                scrollState.scrollTo(
                    snapshotFlow { scrollState.maxValue }.first { it in 1 until Int.MAX_VALUE },
                )
            }
            LineChart(
                modifier = Modifier.fillMaxWidth(),
                series = listOf(
                    LineSeries(
                        key = "desktop",
                        label = "Desktop",
                        color = MaterialTheme.styles.chart1,
                        points = weeks.zip(a).map { (w, v) -> LinePoint(w, v) },
                    ),
                    LineSeries(
                        key = "mobile",
                        label = "Mobile",
                        color = MaterialTheme.styles.chart2,
                        points = weeks.zip(b).map { (w, v) -> LinePoint(w, v) },
                    ),
                ),
                chartHeight = 240.dp,
                scrollable = true,
                showLegend = true,
                scrollState = scrollState,
            )
        }

        ContentPageWithTitle("9. Area chart — multiple series") {
            AreaChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    AreaSeries(
                        key = "desktop",
                        label = "Desktop",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(186f, 305f, 237f, 273f, 209f, 214f))
                            .map { (m, v) -> AreaPoint(m, v) },
                    ),
                    AreaSeries(
                        key = "mobile",
                        label = "Mobile",
                        color = MaterialTheme.styles.chart2,
                        points = months.zip(listOf(80f, 200f, 120f, 190f, 130f, 140f))
                            .map { (m, v) -> AreaPoint(m, v) },
                    ),
                ),
                showLegend = true,
            )
        }

        ContentPageWithTitle("10. Bar chart — stacked (value label shows the total)") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = channelSeries(),
                stacked = true,
                showValueLabels = true,
                showLegend = true,
            )
        }

        ContentPageWithTitle("10b. Bar chart — stacked with negative values (stack up and down from zero)") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = listOf(
                    BarSeries(
                        key = "income",
                        label = "Income",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(120f, 90f, 150f, 110f, 130f, 160f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                    BarSeries(
                        key = "refunds",
                        label = "Refunds",
                        color = MaterialTheme.styles.chart4,
                        points = months.zip(listOf(-20f, -35f, -10f, -40f, -15f, -25f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                    BarSeries(
                        key = "costs",
                        label = "Costs",
                        color = MaterialTheme.styles.chart5,
                        points = months.zip(listOf(-30f, -20f, -45f, -25f, -35f, -30f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                ),
                stacked = true,
                showLegend = true,
            )
        }

        ContentPageWithTitle("11. Bar chart — horizontal, grouped, with value labels") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 300.dp,
                series = channelSeries().take(2),
                orientation = BarOrientation.Horizontal,
                showValueLabels = true,
                showLegend = true,
            )
        }

        ContentPageWithTitle("12. Bar chart — horizontal, stacked, negative values") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 260.dp,
                series = listOf(
                    BarSeries(
                        key = "online",
                        label = "Online",
                        color = MaterialTheme.styles.chart1,
                        points = months.zip(listOf(120f, 90f, 150f, 110f, 130f, 160f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                    BarSeries(
                        key = "store",
                        label = "Store",
                        color = MaterialTheme.styles.chart2,
                        points = months.zip(listOf(60f, 80f, 40f, 70f, 50f, 90f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                    BarSeries(
                        key = "returns",
                        label = "Returns",
                        color = MaterialTheme.styles.chart5,
                        points = months.zip(listOf(-30f, -20f, -45f, -25f, -35f, -30f)).map { (m, v) -> BarPoint(m, v) },
                    ),
                ),
                orientation = BarOrientation.Horizontal,
                stacked = true,
                showLegend = true,
                legendPosition = ChartLegendPosition.Top,
            )
        }

        ContentPageWithTitle("13. Legend — click to hide a series, positioned at the end") {
            BarChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = channelSeries(),
                showLegend = true,
                legendPosition = ChartLegendPosition.End,
                legendToggleable = true,
            )
        }

        ContentPageWithTitle("14. Legend — toggleable on a line chart, positioned at the top") {
            LineChart(
                modifier = Modifier.fillMaxWidth(),
                chartHeight = 240.dp,
                series = channelSeries().map { s -> LineSeries(s.key, s.label, s.color, s.points) },
                showLegend = true,
                legendPosition = ChartLegendPosition.Top,
                legendToggleable = true,
            )
        }

        PieChartDemos()
        RadialChartDemos()
    }
}
