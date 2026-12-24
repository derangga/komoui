# Display, layout and navigation

## Card

```kotlin
import com.komoui.components.Button
import com.komoui.components.Card
import com.komoui.components.CardContent
import com.komoui.components.CardDescription
import com.komoui.components.CardFooter
import com.komoui.components.CardHeader
import com.komoui.components.CardTitle

@Composable
fun CardExample() {
    Card {
        CardHeader {
            CardTitle { Text("Account") }
            CardDescription { Text("Manage your account.") }
        }
        CardContent { Text("Content") }
        CardFooter { Button(onClick = { }) { Text("Save") } }
    }
}
```

## Alert, Badge, Avatar

```kotlin
import com.komoui.components.Alert
import com.komoui.components.AlertVariant
import com.komoui.components.Avatar
import com.komoui.components.Badge
import com.komoui.components.BadgeVariant

@Composable
fun StatusExample() {
    Alert(
        variant = AlertVariant.Destructive,
        title = { Text("Error") },
        description = { Text("Your session expired.") },
    )
    Badge(variant = BadgeVariant.Secondary) { Text("Beta") }
    Avatar(model = "https://github.com/derangga.png", fallbackText = "DR")
}
```

## Accordion and Collapsible

```kotlin
import com.komoui.components.Accordion
import com.komoui.components.AccordionItemData
import com.komoui.components.Collapsible

@Composable
fun DisclosureExample() {
    var open by remember { mutableStateOf(false) }

    Accordion(
        items = listOf(
            AccordionItemData(id = "a", header = { Text("Is it accessible?") }, content = { Text("Yes.") }),
        ),
    )
    Collapsible(open = open, onOpenChange = { open = it }) {
        CollapsibleTrigger { Text("Details") }
        CollapsibleContent { Text("Hidden text") }
    }
}
```

## Tabs

```kotlin
import com.komoui.components.Tabs

@Composable
fun TabsExample() {
    var tab by remember { mutableStateOf(0) }

    Tabs(selectedTabIndex = tab, onTabSelected = { tab = it }, tabs = listOf("Account", "Password")) { index ->
        Text(if (index == 0) "Account settings" else "Password settings")
    }
}
```

Render the content from `index`, because both tabs are composed during the slide.

## Breadcrumb and Pagination

Both are new.

```kotlin
import com.komoui.components.Breadcrumb
import com.komoui.components.BreadcrumbItem
import com.komoui.components.Pagination

@Composable
fun NavigationExample() {
    var page by remember { mutableStateOf(1) }

    Breadcrumb(items = listOf(BreadcrumbItem("Home", onClick = { }), BreadcrumbItem("Settings")))
    Pagination(pageCount = 10, page = page, onPageChange = { page = it })
}
```

## Table

Give header and body cells of a column the same width.

```kotlin
import com.komoui.components.Table
import com.komoui.components.TableBody
import com.komoui.components.TableCell
import com.komoui.components.TableHead
import com.komoui.components.TableHeader
import com.komoui.components.TableRow

@Composable
fun TableExample() {
    Table {
        TableHeader {
            TableRow { TableHead(Modifier.width(160.dp)) { Text("Name") } }
        }
        TableBody {
            TableRow(showBottomBorder = false) { TableCell(Modifier.width(160.dp)) { Text("Ada") } }
        }
    }
}
```

## Data Table

Sorting, selection and pagination are built in.

```kotlin
import com.komoui.components.DataTable
import com.komoui.components.DataTableColumn

data class User(val id: Int, val name: String)

@Composable
fun DataTableExample(users: List<User>) {
    // Remembered, so the comparator stays the same and rows are not sorted again.
    val columns = remember {
        listOf(
            DataTableColumn<User>(
                id = "name",
                header = "Name",
                width = 160.dp,
                sortable = true,
                comparator = compareBy { it.name },
                cell = { Text(it.name) },
            ),
        )
    }
    DataTable(
        items = users,
        columns = columns,
        rowKey = { it.id },
        enableSelection = true,
    )
}
```

From 0.6.0, set `totalItems` when a server sorts and pages. `items` is then the current page only, shown in the order given. Load it again from `onPageIndexChange`, `onPageSizeChange` and `onSortChange`, and pass `loading = true` meanwhile. A sortable column needs no `comparator` in this mode.

From 0.6.0, a `DataTableColumn` with a `weight` above 0 takes a share of the free space, and its `width` is then the minimum. Do not put such a table in a parent that uses `IntrinsicSize`: it crashes. To hide columns, pass their ids in `hiddenColumnIds`. The sort, selection and page stay.

## Carousel

```kotlin
import com.komoui.components.Carousel

@Composable
fun CarouselExample() {
    Carousel(itemCount = 3, showIndicator = true) { position ->
        Card { CardContent { Text("Slide ${position + 1}") } }
    }
}
```

## Progress, Spinner, Skeleton

```kotlin
import com.komoui.components.Progress
import com.komoui.components.Skeleton
import com.komoui.components.Spinner
import com.komoui.components.SpinnerVariant

@Composable
fun LoadingExample() {
    Progress(progress = 0.6f)
    Spinner(variant = SpinnerVariant.Circular, size = 24.dp)
    Skeleton(Modifier.width(200.dp).height(16.dp))
}
```

## Empty

```kotlin
import com.komoui.components.Empty
import com.komoui.components.EmptyContent
import com.komoui.components.EmptyDescription
import com.komoui.components.EmptyHeader
import com.komoui.components.EmptyMedia
import com.komoui.components.EmptyMediaVariant
import com.komoui.components.EmptyTitle

@Composable
fun EmptyExample() {
    Empty {
        EmptyHeader {
            EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(Icons.Default.Info, contentDescription = null) }
            EmptyTitle { Text("No projects") }
            EmptyDescription { Text("Create one to get started.") }
        }
        EmptyContent { Button(onClick = { }) { Text("Create project") } }
    }
}
```

## Separator, Scroll Area, Aspect Ratio, Kbd

All four are new. `ScrollArea` needs a bounded size, or nothing scrolls.

```kotlin
import com.komoui.components.AspectRatio
import com.komoui.components.Kbd
import com.komoui.components.KbdGroup
import com.komoui.components.ScrollArea
import com.komoui.components.Separator

@Composable
fun LayoutExample() {
    Separator()
    ScrollArea(Modifier.height(200.dp)) {
        repeat(30) { Text("Row $it") }
    }
    AspectRatio(ratio = 16f / 9f, modifier = Modifier.fillMaxWidth()) {
        Text("16:9")
    }
    KbdGroup {
        Kbd("Ctrl")
        Kbd("K")
    }
}
```
