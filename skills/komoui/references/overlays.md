# Overlays

## Dialog

```kotlin
import com.komoui.components.Button
import com.komoui.components.Dialog
import com.komoui.components.DialogAction
import com.komoui.components.DialogCancel
import com.komoui.components.DialogDescription
import com.komoui.components.DialogTitle

@Composable
fun DialogExample() {
    var open by remember { mutableStateOf(false) }

    Button(onClick = { open = true }) { Text("Edit profile") }
    Dialog(
        open = open,
        onDismissRequest = { open = false },
        header = {
            DialogTitle { Text("Edit profile") }
            DialogDescription { Text("Make changes to your profile.") }
        },
        body = { Text("Form goes here") },
        footer = {
            DialogCancel(onClick = { open = false }) { Text("Cancel") }
            DialogAction(onClick = { open = false }) { Text("Save") }
        },
    )
}
```

## Alert Dialog

It closes only through its actions, unless you pass your own `properties`.

```kotlin
import com.komoui.components.AlertDialog
import com.komoui.components.AlertDialogAction
import com.komoui.components.AlertDialogCancel
import com.komoui.components.AlertDialogDescription
import com.komoui.components.AlertDialogTitle

@Composable
fun AlertDialogExample() {
    var open by remember { mutableStateOf(false) }

    Button(onClick = { open = true }) { Text("Delete") }
    AlertDialog(
        open = open,
        onDismissRequest = { open = false },
        title = { AlertDialogTitle { Text("Are you sure?") } },
        description = { AlertDialogDescription { Text("This cannot be undone.") } },
        actions = {
            AlertDialogCancel(onClick = { open = false }) { Text("Cancel") }
            AlertDialogAction(onClick = { open = false }) { Text("Continue") }
        },
    )
}
```

## Command

Not in 0.5.0 or older.

```kotlin
import com.komoui.components.Button
import com.komoui.components.CommandDialog
import com.komoui.components.CommandItem

@Composable
fun CommandExample() {
    var open by remember { mutableStateOf(false) }

    Button(onClick = { open = true }) { Text("Search") }
    CommandDialog(
        open = open,
        onDismissRequest = { open = false },
        items = listOf(
            CommandItem("Profile", onSelect = { /* open the profile */ }, group = "Settings", shortcut = "⌘P"),
            CommandItem("New file", onSelect = { /* create a file */ }, keywords = listOf("create")),
        ),
    )
}
```

`shortcut` is only text. Bind the key yourself with `Modifier.onPreviewKeyEvent`. `Command` is the same list placed on the page.

## Drawer and Sheet

`Drawer` slides from the bottom. `Sheet` (new) slides from any edge and reuses the drawer's title and description.

```kotlin
import com.komoui.components.Drawer
import com.komoui.components.DrawerAction
import com.komoui.components.DrawerCancel
import com.komoui.components.DrawerDescription
import com.komoui.components.DrawerTitle
import com.komoui.components.Sheet
import com.komoui.components.SheetSide

@Composable
fun DrawerExample() {
    var drawerOpen by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(false) }

    Button(onClick = { drawerOpen = true }) { Text("Open drawer") }
    Drawer(
        open = drawerOpen,
        onDismissRequest = { drawerOpen = false },
        title = { DrawerTitle { Text("Move goal") } },
        description = { DrawerDescription { Text("Set your daily goal.") } },
        footer = {
            DrawerCancel(onClick = { drawerOpen = false }) { Text("Cancel") }
            DrawerAction(onClick = { drawerOpen = false }) { Text("Submit") }
        },
    ) {
        Text("Content")
    }

    Button(onClick = { sheetOpen = true }) { Text("Open sheet") }
    Sheet(
        open = sheetOpen,
        onDismissRequest = { sheetOpen = false },
        title = { DrawerTitle { Text("Settings") } },
        description = { DrawerDescription { Text("Adjust your settings.") } },
        side = SheetSide.Right,
    ) {
        Text("Content")
    }
}
```

## Dropdown Menu and Popover

Both take the trigger as a slot.

```kotlin
import com.komoui.components.DropdownMenu
import com.komoui.components.DropdownMenuItem
import com.komoui.components.DropdownMenuSeparator
import com.komoui.components.Popover

@Composable
fun MenuExample() {
    var menuOpen by remember { mutableStateOf(false) }
    var popoverOpen by remember { mutableStateOf(false) }

    DropdownMenu(
        expanded = menuOpen,
        onDismissRequest = { menuOpen = false },
        trigger = { Button(onClick = { menuOpen = true }) { Text("Menu") } },
    ) {
        DropdownMenuItem(onClick = { menuOpen = false }) { Text("Profile") }
        DropdownMenuSeparator()
        DropdownMenuItem(onClick = { menuOpen = false }) { Text("Log out") }
    }

    Popover(
        open = popoverOpen,
        onDismissRequest = { popoverOpen = false },
        trigger = { Button(onClick = { popoverOpen = true }) { Text("Info") } },
    ) {
        Text("Popover content")
    }
}
```

From 0.6.0, a menu can also hold these parts:

```kotlin
import com.komoui.components.DropdownMenuCheckboxItem
import com.komoui.components.DropdownMenuLabel
import com.komoui.components.DropdownMenuRadioItem
import com.komoui.components.DropdownMenuShortcut
import com.komoui.components.DropdownMenuSub

DropdownMenuLabel("View")
DropdownMenuCheckboxItem(checked = statusBar, onCheckedChange = { statusBar = it }) { Text("Status bar") }
DropdownMenuRadioItem(selected = side == "Left", onClick = { side = "Left" }) { Text("Left") }
DropdownMenuItem(onClick = { menuOpen = false }) {
    Text("Search")
    DropdownMenuShortcut("⌘K") // only shows the text
}
DropdownMenuSub("Share") {
    DropdownMenuItem(onClick = { menuOpen = false }) { Text("Email") }
}
```

## Tooltip and Hover Card

Both are new and wrap their trigger.

```kotlin
import com.komoui.components.HoverCard
import com.komoui.components.Tooltip

@Composable
fun TooltipExample() {
    Tooltip(text = "Add to library") {
        Button(onClick = { }) { Text("Add") }
    }
    HoverCard(card = { Text("Compose Multiplatform components") }) {
        Text("@komoui")
    }
}
```
