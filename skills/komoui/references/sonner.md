# Sonner (toasts)

Everything is in `com.komoui.components.sonner`. Releases before 0.4.0 named the package `sooner`.

## Add one host at the app root

```kotlin
import com.komoui.components.sonner.SonnerHost
import com.komoui.components.sonner.rememberSonnerHostState

@Composable
fun AppScaffold(content: @Composable () -> Unit) {
    val sonner = rememberSonnerHostState()
    Box(Modifier.fillMaxSize()) {
        content()
        SonnerHost(sonner, Modifier.align(Alignment.BottomCenter))
    }
}
```

Keep exactly one `rememberSonnerHostState()` in the app. Each event reaches only one collector, so a second host steals toasts from the first.

## Show a toast

`SonnerProvider` is a global object, so a ViewModel can call it. Its functions suspend.

```kotlin
import com.komoui.components.sonner.SonnerProvider

val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { SonnerProvider.showMessage("Saved") } }) {
    Text("Save")
}
```

`showMessage` and `showError` are the only fixed variants on the provider. For `Success`, `Info`, `Warning` or a custom event, use the host state:

```kotlin
import com.komoui.components.sonner.SonnerEvent
import com.komoui.components.sonner.SonnerVariant
import com.komoui.components.sonner.showSonner

scope.launch { sonner.showSonner(SonnerEvent("Saved", variant = SonnerVariant.Success)) }
```

## Timing

- Toasts show one at a time. The next waits for the current one to time out or be dismissed.
- Provider events are collected while the screen is at least started. Events sent in the background wait in a buffer.

## Loading, then result

`SonnerProvider.promise(loading, success, error, block)` shows a loading toast while `block` runs, then a success or error toast. It returns a `Result`, so handle the failure there. Cancellation is rethrown. Not in 0.4.1.
