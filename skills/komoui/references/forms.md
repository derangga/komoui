# Buttons and form controls

All controls are controlled: hold the value in your state and pass it back.

## Button

```kotlin
import com.komoui.components.Button
import com.komoui.components.ButtonSize
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

@Composable
fun ButtonExample() {
    Button(onClick = { }) { Text("Save") }
    Button(onClick = { }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text("Cancel") }
    Button(onClick = { }, loading = true, fullWidth = true) { Text("Saving") }
    IconButton(onClick = { }) { Icon(Icons.Default.Close, contentDescription = "Close") }
}
```

Variants: `Default`, `Destructive`, `Outline`, `Secondary`, `Ghost`, `Link`.

## Button Group

```kotlin
import com.komoui.components.ButtonGroup

@Composable
fun ButtonGroupExample() {
    ButtonGroup {
        item { Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Day") } }
        item { Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Week") } }
    }
}
```

## Input, Textarea, Label, Field

```kotlin
import com.komoui.components.Field
import com.komoui.components.Input
import com.komoui.components.Label
import com.komoui.components.Textarea

@Composable
fun InputExample() {
    var email by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    val invalid = email.isNotEmpty() && "@" !in email

    Field(label = "Email", error = if (invalid) "Enter a valid email" else null, required = true) {
        Input(value = email, onValueChange = { email = it }, placeholder = "you@example.com")
    }
    Label(text = "Bio")
    Textarea(value = bio, onValueChange = { bio = it }, placeholder = "About you")
}
```

From 0.6.0, the control inside takes the field's error, disabled state and label. On 0.5.0 or older, set `isError` and `enabled` on the control too.

For a password, set `textObfuscationMode`. The field is then a single line and its text cannot be copied or cut. To change only how other text looks, pass an `outputTransformation`; it is ignored on a password field. `InputGroup` takes both parameters too.

```kotlin
import androidx.compose.foundation.text.input.TextObfuscationMode
import com.komoui.components.Input
import com.komoui.components.Switch

@Composable
fun PasswordExample() {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    Input(
        value = password,
        onValueChange = { password = it },
        placeholder = "Password",
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
        trailingIcon = { Switch(checked = visible, onCheckedChange = { visible = it }) },
    )
}
```

## Input Group

```kotlin
import com.komoui.components.InputGroup
import com.komoui.components.InputGroupButton
import com.komoui.components.InputGroupText

@Composable
fun InputGroupExample() {
    var site by remember { mutableStateOf("") }

    InputGroup(
        value = site,
        onValueChange = { site = it },
        leading = { InputGroupText("https://") },
        trailing = {
            InputGroupButton(onClick = { site = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear")
            }
        },
    )
}
```

## Input OTP

```kotlin
import com.komoui.components.InputOTP

@Composable
fun OtpExample() {
    var code by remember { mutableStateOf("") }

    InputOTP(value = code, onValueChange = { code = it }, length = 6, separatorIndices = setOf(2))
}
```

## Checkbox, Switch, Slider

```kotlin
import com.komoui.components.Checkbox
import com.komoui.components.Slider
import com.komoui.components.Switch

@Composable
fun SelectionExample() {
    var accepted by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    var volume by remember { mutableStateOf(0.5f) }

    Checkbox(checked = accepted, onCheckedChange = { accepted = it })
    Switch(checked = enabled, onCheckedChange = { enabled = it })
    Slider(value = volume, onValueChange = { volume = it }, valueRange = 0f..1f)
}
```

`RangeSlider` (not in 0.5.0 or older) selects a range with two thumbs: `RangeSlider(value = price, onValueChange = { price = it }, valueRange = 0f..500f)`, where `price` is a `ClosedFloatingPointRange<Float>` such as `50f..200f`.

`TriStateCheckbox` (0.6.0) takes a `ToggleableState` and draws a dash when it is `Indeterminate`. You decide the next state in `onClick`.

## Radio Group

```kotlin
import com.komoui.components.RadioButtonWithLabel
import com.komoui.components.RadioGroup

@Composable
fun RadioExample() {
    var plan by remember { mutableStateOf("free") }

    RadioGroup(selectedValue = plan, onValueChange = { plan = it }) {
        RadioButtonWithLabel(value = "free", label = "Free")
        RadioButtonWithLabel(value = "pro", label = "Pro")
    }
}
```

## Select and Combobox

```kotlin
import com.komoui.components.ComboBox
import com.komoui.components.Select

@Composable
fun SelectExample() {
    var fruit by remember { mutableStateOf<String?>(null) }
    var year by remember { mutableStateOf<Int?>(null) }

    Select(options = listOf("Apple", "Banana"), selectedOption = fruit, onOptionSelected = { fruit = it })
    Select(
        options = listOf(2025, 2026),
        selectedOption = year,
        onOptionSelected = { year = it },
        label = { "Year $it" },
    )
    ComboBox(options = listOf("Apple", "Banana"), selectedOption = fruit, onOptionSelected = { fruit = it })
}
```

From 0.6.0, `ComboBox` also takes any option type through `label`. To search on a server, set `onQueryChange` and `loading`. The options are then shown as given, with no local filtering, and debouncing is your job:

```kotlin
import com.komoui.components.ComboBox
import kotlinx.coroutines.delay

@Composable
fun UserSearch(searchUsers: suspend (String) -> List<User>) {
    var query by remember { mutableStateOf("") }
    var users by remember { mutableStateOf(emptyList<User>()) }
    var loading by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(query) {
        loading = true
        delay(300)
        users = searchUsers(query)
        loading = false
    }
    ComboBox(
        options = users,
        selectedOption = selected,
        onOptionSelected = { selected = it },
        label = { it.name },
        onQueryChange = { query = it },
        loading = loading,
    )
}
```

From 0.6.0, `Select` and `ComboBox` also take `optionEnabled` and `optionGroup`, and `MultiSelect` picks several options:

```kotlin
import com.komoui.components.MultiSelect

@Composable
fun MultiSelectExample() {
    var fruits by remember { mutableStateOf(setOf<String>()) }

    MultiSelect(
        options = listOf("Apple", "Banana", "Carrot"),
        selectedOptions = fruits,
        onSelectionChange = { fruits = it },
        label = { it },
        searchable = true,
        optionEnabled = { it != "Banana" },
        optionGroup = { if (it == "Carrot") "Vegetables" else "Fruits" },
    )
}
```

## Toggle and Toggle Group

```kotlin
import com.komoui.components.Toggle
import com.komoui.components.ToggleGroup
import com.komoui.components.ToggleGroupItem
import com.komoui.components.ToggleGroupType

@Composable
fun ToggleExample() {
    var bold by remember { mutableStateOf(false) }
    var marks by remember { mutableStateOf(setOf("italic")) }

    Toggle(pressed = bold, onPressedChange = { bold = it }) { Text("B") }
    ToggleGroup(type = ToggleGroupType.Multiple, values = marks, onValuesChange = { marks = it }) {
        ToggleGroupItem(value = "italic") { Text("I") }
        ToggleGroupItem(value = "underline") { Text("U") }
    }
}
```
