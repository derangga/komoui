---
name: komoui
description: KomoUI, shadcn/ui-style components for Compose Multiplatform. Use when Compose code imports `com.komoui`, when a build depends on `io.github.derangga:komoui` or the older `shadcn-ui-kmp`, or when the user asks to add KomoUI.
---

# KomoUI

shadcn/ui-style components for Compose Multiplatform, built on Material 3.

## Install

```kotlin
dependencies {
    implementation("io.github.derangga:komoui:<version>")
}
```

Put it in `commonMain` for a multiplatform module, or in the app module for an Android-only app. The latest version is on the [release tags](https://github.com/derangga/komoui/tags). Requirements, extra dependencies and moving off `shadcn-ui-kmp` are in [setup.md](references/setup.md).

## Quick start

Wrap your content in `KomoTheme`, once, at the root:

```kotlin
import com.komoui.themes.KomoTheme

setContent {
    KomoTheme {
        // your screens
    }
}
```

Then use any component. Names have no prefix:

```kotlin
import com.komoui.components.Button
import com.komoui.components.Input

@Composable
fun NameForm() {
    var name by remember { mutableStateOf("") }

    Input(value = name, onValueChange = { name = it }, placeholder = "Enter your name")
    Button(onClick = { }) {
        Text("Submit")
    }
}
```

Material 3 has composables with the same names (`Button`, `IconButton`, `Badge`, `Card`, `Checkbox`, `Switch`, `Slider`, `AlertDialog`, `DropdownMenu`, `DropdownMenuItem`), so import these from `com.komoui.components`. `Text` and `Icon` come from Material 3.

## Theme tokens

Style your own UI with the same tokens the components use:

```kotlin
import com.komoui.themes.styles

Text(text = "Account", color = MaterialTheme.styles.foreground)
Text(text = "Make changes to your account here.", color = MaterialTheme.styles.mutedForeground)
```

`MaterialTheme.radius`, `MaterialTheme.komoTypography` and `MaterialTheme.isDark` are in the same package. To change colors, radius or text styles, see [theming.md](references/theming.md).

## Component index

Components marked "New" are not in 0.4.1 or older.

| Need (shadcn name) | KomoUI composables | Examples | Note |
|---|---|---|---|
| Accordion | `Accordion` | [display.md](references/display.md) | Takes a list of `AccordionItemData`. |
| Alert | `Alert` | [display.md](references/display.md) | |
| Alert Dialog | `AlertDialog`, `AlertDialogTitle`, `AlertDialogDescription`, `AlertDialogAction`, `AlertDialogCancel` | [overlays.md](references/overlays.md) | Driven by `open`. |
| Aspect Ratio | `AspectRatio` | [display.md](references/display.md) | New. |
| Avatar | `Avatar` | [display.md](references/display.md) | |
| Badge | `Badge` | [display.md](references/display.md) | |
| Breadcrumb | `Breadcrumb` | [display.md](references/display.md) | New. |
| Button | `Button`, `IconButton` | [forms.md](references/forms.md) | |
| Button Group | `ButtonGroup` | [forms.md](references/forms.md) | New. |
| Calendar | `Calendar` | [dates.md](references/dates.md) | |
| Card | `Card`, `CardHeader`, `CardTitle`, `CardDescription`, `CardContent`, `CardFooter` | [display.md](references/display.md) | |
| Carousel | `Carousel` | [display.md](references/display.md) | |
| Chart | `BarChart`, `LineChart`, `AreaChart`, `PieChart`, `RadialChart`, `ChartLegend` | [charts.md](references/charts.md) | Pie, radial and legend are new. |
| Checkbox | `Checkbox`, `TriStateCheckbox` | [forms.md](references/forms.md) | `TriStateCheckbox` needs 0.6.0. |
| Collapsible | `Collapsible` | [display.md](references/display.md) | |
| Combobox | `ComboBox` | [forms.md](references/forms.md) | Capital `B`. Any option type through `label`, except in 0.5.0 or older, which take `String` only. For multiple choice, use `MultiSelect(searchable = true)`. |
| Command | `Command`, `CommandDialog` | [overlays.md](references/overlays.md) | Not in 0.5.0 or older. |
| Data Table | `DataTable`, `DefaultPagination` | [display.md](references/display.md) | |
| Date Picker | `DatePicker`, `DateRangePicker` | [dates.md](references/dates.md) | |
| Dialog | `Dialog`, `DialogTitle`, `DialogDescription`, `DialogAction`, `DialogCancel` | [overlays.md](references/overlays.md) | Driven by `open`. |
| Drawer | `Drawer`, `DrawerTitle`, `DrawerDescription`, `DrawerAction`, `DrawerCancel` | [overlays.md](references/overlays.md) | Bottom sheet. |
| Dropdown Menu | `DropdownMenu`, `DropdownMenuItem`, `DropdownMenuSeparator`, `DropdownMenuLabel`, `DropdownMenuCheckboxItem`, `DropdownMenuRadioItem`, `DropdownMenuShortcut`, `DropdownMenuSub` | [overlays.md](references/overlays.md) | All but the first three need 0.6.0. |
| Empty | `Empty`, `EmptyHeader`, `EmptyMedia`, `EmptyTitle`, `EmptyDescription`, `EmptyContent` | [display.md](references/display.md) | |
| Field, Form row | `Field` | [forms.md](references/forms.md) | New. There is no `Form` component. |
| Hover Card | `HoverCard` | [overlays.md](references/overlays.md) | New. |
| Input | `Input` | [forms.md](references/forms.md) | |
| Input Group | `InputGroup`, `InputGroupText`, `InputGroupButton` | [forms.md](references/forms.md) | New. |
| Input OTP | `InputOTP` | [forms.md](references/forms.md) | |
| Kbd | `Kbd`, `KbdGroup` | [display.md](references/display.md) | New. |
| Label | `Label` | [forms.md](references/forms.md) | New. |
| Multi Select | `MultiSelect` | [forms.md](references/forms.md) | Needs 0.6.0. |
| Pagination | `Pagination` | [display.md](references/display.md) | New. Pages are 1-based. |
| Popover | `Popover` | [overlays.md](references/overlays.md) | |
| Progress | `Progress` | [display.md](references/display.md) | `progress` is 0 to 1. |
| Radio Group | `RadioGroup`, `RadioButtonWithLabel` | [forms.md](references/forms.md) | |
| Scroll Area | `ScrollArea` | [display.md](references/display.md) | New. |
| Select | `Select` | [forms.md](references/forms.md) | |
| Separator | `Separator` | [display.md](references/display.md) | New. |
| Sheet | `Sheet` | [overlays.md](references/overlays.md) | New. |
| Sidebar | `SidebarProvider`, `Sidebar`, `SidebarInset`, `SidebarTrigger`, `SidebarRail`, `SidebarHeader`, `SidebarContent`, `SidebarFooter`, `SidebarSeparator`, `SidebarInput`, `SidebarGroup`, `SidebarGroupLabel`, `SidebarGroupAction`, `SidebarGroupContent`, `SidebarMenu`, `SidebarMenuItem`, `SidebarMenuButton`, `SidebarMenuAction`, `SidebarMenuBadge`, `SidebarMenuSkeleton`, `SidebarMenuSub`, `SidebarMenuSubItem`, `SidebarMenuSubButton` | [sidebar.md](references/sidebar.md) | |
| Skeleton | `Skeleton` | [display.md](references/display.md) | |
| Slider | `Slider`, `RangeSlider` | [forms.md](references/forms.md) | `RangeSlider` has two thumbs and is not in 0.5.0 or older. |
| Spinner | `Spinner` | [display.md](references/display.md) | |
| Switch | `Switch` | [forms.md](references/forms.md) | |
| Table | `Table`, `TableHeader`, `TableBody`, `TableFooter`, `TableRow`, `TableHead`, `TableCell`, `TableCaption` | [display.md](references/display.md) | |
| Tabs | `Tabs`, `TabsList`, `TabsTrigger`, `TabsContent` | [display.md](references/display.md) | |
| Textarea | `Textarea` | [forms.md](references/forms.md) | New. |
| Time Picker | `TimePicker` | [dates.md](references/dates.md) | New. |
| Toast, Sonner | `SonnerHost`, `rememberSonnerHostState`, `Sonner`, `ObserveAsEvent` | [sonner.md](references/sonner.md) | |
| Toggle | `Toggle` | [forms.md](references/forms.md) | New. |
| Toggle Group | `ToggleGroup`, `ToggleGroupItem` | [forms.md](references/forms.md) | New. |
| Tooltip | `Tooltip` | [overlays.md](references/overlays.md) | New. |

For anything outside this table, use plain Compose with the theme tokens.

For a parameter the examples do not show, read the component's KDoc in your IDE or in the [source on GitHub](https://github.com/derangga/komoui/tree/master/komoui/src/commonMain/kotlin/com/komoui/components), switched to your version's tag.
