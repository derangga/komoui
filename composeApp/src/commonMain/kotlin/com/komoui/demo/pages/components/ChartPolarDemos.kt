package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.charts.ChartLegendPosition
import com.komoui.components.charts.PieChart
import com.komoui.components.charts.PieSlice
import com.komoui.components.charts.RadialChart
import com.komoui.components.charts.RadialItem
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.themes.styles

@Composable
private fun browserSlices(): List<PieSlice> = listOf(
    PieSlice("chrome", "Chrome", 275f, MaterialTheme.styles.chart1),
    PieSlice("safari", "Safari", 200f, MaterialTheme.styles.chart2),
    PieSlice("firefox", "Firefox", 187f, MaterialTheme.styles.chart3),
    PieSlice("edge", "Edge", 173f, MaterialTheme.styles.chart4),
    PieSlice("other", "Other", 90f, MaterialTheme.styles.chart5),
)

@Composable
private fun CenterTotal(total: String, caption: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(total, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold))
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.styles.mutedForeground)
    }
}

/** Pie and donut chart sections of the chart demo page, numbered from 15. */
@Composable
internal fun PieChartDemos() {
    ContentPageWithTitle("15. Pie chart") {
        PieChart(
            modifier = Modifier.fillMaxWidth(),
            data = browserSlices(),
            chartHeight = 240.dp,
        )
    }

    ContentPageWithTitle("15b. Donut chart with center total") {
        val data = browserSlices()
        PieChart(
            modifier = Modifier.fillMaxWidth(),
            data = data,
            innerRadiusFraction = 0.62f,
            chartHeight = 240.dp,
            centerContent = { CenterTotal(data.sumOf { it.value.toDouble() }.toInt().toString(), "Visitors") },
        )
    }

    ContentPageWithTitle("15c. Donut chart with toggleable legend") {
        PieChart(
            modifier = Modifier.fillMaxWidth(),
            data = browserSlices(),
            innerRadiusFraction = 0.55f,
            showLegend = true,
            legendToggleable = true,
            legendPosition = ChartLegendPosition.Bottom,
            chartHeight = 220.dp,
        )
    }
}

/** Radial chart sections of the chart demo page, numbered after the pie sections. */
@Composable
internal fun RadialChartDemos() {
    ContentPageWithTitle("16. Radial chart with several rings") {
        RadialChart(
            modifier = Modifier.fillMaxWidth(),
            data = listOf(
                RadialItem("chrome", "Chrome", 275f, MaterialTheme.styles.chart1),
                RadialItem("safari", "Safari", 200f, MaterialTheme.styles.chart2),
                RadialItem("firefox", "Firefox", 187f, MaterialTheme.styles.chart3),
                RadialItem("edge", "Edge", 173f, MaterialTheme.styles.chart4),
            ),
            showLegend = true,
            legendToggleable = true,
            chartHeight = 260.dp,
        )
    }

    ContentPageWithTitle("16b. Radial progress") {
        RadialChart(
            data = listOf(RadialItem("progress", "Storage used", 72f, MaterialTheme.styles.chart1)),
            maxValue = 100f,
            chartHeight = 180.dp,
            ringThickness = 14.dp,
            centerContent = { CenterTotal("72%", "Storage used") },
        )
    }
}
