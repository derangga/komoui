package com.komoui.demo.pages.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.DataTable
import com.komoui.components.DataTableColumn
import com.komoui.components.DefaultPagination
import com.komoui.components.DropdownMenu
import com.komoui.components.DropdownMenuCheckboxItem
import com.komoui.components.SortDirection
import com.komoui.components.SortState
import com.komoui.components.sonner.SonnerProvider
import com.komoui.themes.radius
import com.komoui.themes.styles
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Payment(
    val id: String,
    val amount: Double,
    val status: String,
    val email: String
)

private val samplePayments = listOf(
    Payment("m5gr84i9", 316.0, "success", "ken99@example.com"),
    Payment("3u1reuv4", 242.0, "success", "Abe45@example.com"),
    Payment("derv1ws0", 837.0, "processing", "Monserrat44@example.com"),
    Payment("5kma53ae", 874.0, "success", "Silas22@example.com"),
    Payment("bhqecj4p", 721.0, "failed", "carmella@example.com"),
    Payment("p83kdj19", 158.0, "pending", "alex@example.com"),
    Payment("qw83lz2d", 492.0, "processing", "kyle@example.com"),
    Payment("vc02nm44", 1023.0, "success", "taylor@example.com"),
    Payment("hp29xq77", 64.5, "pending", "morgan@example.com"),
    Payment("ze45rt81", 389.9, "failed", "jamie@example.com"),
    Payment("yt13pu62", 1450.0, "success", "robin@example.com"),
    Payment("lk88nm05", 215.75, "processing", "casey@example.com"),
    Payment("op56qw18", 78.25, "success", "drew@example.com"),
    Payment("rs90fj37", 612.4, "failed", "sam@example.com"),
    Payment("uv24gh59", 933.6, "success", "quinn@example.com")
)

private fun formatUsd(amount: Double): String {
    val whole = amount.toLong()
    val cents = ((amount - whole) * 100).toLong()
    val centsStr = if (cents < 10) "0$cents" else cents.toString()
    return "$$whole.$centsStr"
}

@Composable
fun DataTablePage() {
    Layout {
        Text(
            "Data Table",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )
        Text(
            text = "A responsive data table with sorting, row selection, and pagination. " +
                    "On mobile, the table scrolls horizontally to fit all columns.",
            style = MaterialTheme.typography.titleMedium
        )

        ContentPageWithTitle("1. Rows per page") {
            PaymentDataTableDemo()
        }
        ContentPageWithTitle("2. Controlled page index") {
            ControlledPageDemo()
        }
        ContentPageWithTitle("3. Server-side sorting and paging") {
            ServerDataDemo()
        }
        ContentPageWithTitle("4. Flexible and hidden columns") {
            ColumnVisibilityDemo()
        }
    }
}

@Composable
private fun PaymentDataTableDemo() {
    val scope = rememberCoroutineScope()

    DataTable(
        items = samplePayments,
        columns = paymentColumns(),
        rowKey = { it.id },
        modifier = Modifier.fillMaxWidth(),
        enableSelection = true,
        initialPageSize = 5,
        pageSizeOptions = listOf(5, 10, 15),
        onSelectionChange = { picked ->
            val subText = if (picked.size > 1) "items" else "item"
            scope.launch {
                SonnerProvider.showMessage(
                    "Picking ${picked.size} $subText",
                    withDismissAction = true
                )
            }
        }
    )
}

@Composable
private fun ControlledPageDemo() {
    var pageIndex by remember { mutableStateOf(1) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Current page index: $pageIndex",
            style = MaterialTheme.typography.bodyMedium
        )
        DataTable(
            items = samplePayments,
            columns = paymentColumns(),
            rowKey = { it.id },
            modifier = Modifier.fillMaxWidth(),
            pageSize = 5,
            pageIndex = pageIndex,
            onPageIndexChange = { pageIndex = it },
            pagination = { DefaultPagination(alignment = Alignment.End) }
        )
    }
}

@Composable
private fun ColumnVisibilityDemo() {
    var hidden by remember { mutableStateOf(emptySet<String>()) }
    var menuOpen by remember { mutableStateOf(false) }
    // The email column takes the space left over.
    val columns = paymentColumns().map { if (it.id == "email") it.copy(weight = 1f) else it }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            trigger = {
                Button(
                    onClick = { menuOpen = true },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Sm
                ) {
                    Text("Columns")
                }
            }
        ) {
            columns.forEach { column ->
                DropdownMenuCheckboxItem(
                    checked = column.id !in hidden,
                    onCheckedChange = { shown ->
                        hidden = if (shown) hidden - column.id else hidden + column.id
                    }
                ) {
                    Text(column.header)
                }
            }
        }
        DataTable(
            items = samplePayments,
            columns = columns,
            rowKey = { it.id },
            modifier = Modifier.fillMaxWidth(),
            pageSize = 5,
            hiddenColumnIds = hidden
        )
    }
}

/** Stands in for a server that sorts and pages. */
private suspend fun fetchPayments(page: Int, size: Int, sort: SortState): List<Payment> {
    delay(800)
    val ascending = when (sort.columnId) {
        "email" -> samplePayments.sortedBy { it.email.lowercase() }
        "amount" -> samplePayments.sortedBy { it.amount }
        else -> samplePayments
    }
    val sorted = if (sort.direction == SortDirection.DESC) ascending.reversed() else ascending
    return sorted.drop(page * size).take(size)
}

@Composable
private fun ServerDataDemo() {
    var pageIndex by remember { mutableStateOf(0) }
    var sort by remember { mutableStateOf(SortState()) }
    var payments by remember { mutableStateOf(emptyList<Payment>()) }
    var total by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(pageIndex, sort) {
        loading = true
        payments = fetchPayments(pageIndex, 5, sort)
        total = samplePayments.size
        loading = false
    }

    DataTable(
        items = payments,
        columns = paymentColumns(),
        rowKey = { it.id },
        modifier = Modifier.fillMaxWidth(),
        enableSelection = true,
        pageSize = 5,
        pageIndex = pageIndex,
        onPageIndexChange = { pageIndex = it },
        sort = sort,
        onSortChange = {
            sort = it
            pageIndex = 0
        },
        totalItems = total,
        loading = loading
    )
}

@Composable
private fun paymentColumns(): List<DataTableColumn<Payment>> {
    val styles = MaterialTheme.styles
    val radius = MaterialTheme.radius

    return listOf(
        DataTableColumn<Payment>(
            id = "status",
            header = "Status",
            width = 140.dp,
            cell = { payment ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(radius.sm))
                        .background(styles.muted)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = payment.status.replaceFirstChar { it.uppercase() },
                        color = styles.foreground,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        ),
        DataTableColumn<Payment>(
            id = "email",
            header = "Email",
            width = 240.dp,
            sortable = true,
            comparator = compareBy { it.email.lowercase() },
            cell = { payment ->
                Text(
                    text = payment.email,
                    color = styles.foreground,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        ),
        DataTableColumn<Payment>(
            id = "amount",
            header = "Amount",
            width = 120.dp,
            sortable = true,
            comparator = compareBy { it.amount },
            headerContent = {
                Text(
                    text = "Amount",
                    color = styles.mutedForeground,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            cell = { payment ->
                Text(
                    text = formatUsd(payment.amount),
                    color = styles.foreground,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    )
}
