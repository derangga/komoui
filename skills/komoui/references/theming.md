# Theming

`KomoTheme` takes the tokens as parameters.

Color tokens: `background`, `card`, `popover`, `primary`, `secondary`, `muted`, `accent`, `destructive` and `sidebar` each with a `Foreground` pair (`foreground` pairs with `background`), plus `sidebarPrimary` and `sidebarAccent` with theirs, `border`, `input`, `ring`, `sidebarBorder`, `sidebarRing`, `snackbar` and `chart1` to `chart5`.

## Colors

`KomoStyles` is an interface. Delegate to the built-in object and override only what the brand changes. Override light and dark separately.

```kotlin
import androidx.compose.ui.graphics.Color
import com.komoui.themes.DarkStyles
import com.komoui.themes.KomoStyles
import com.komoui.themes.KomoTheme
import com.komoui.themes.LightStyles

object BrandLight : KomoStyles by LightStyles {
    override val primary = Color(0xFF2563EB)
    override val primaryForeground = Color.White
    override val ring = Color(0xFF2563EB)
}

object BrandDark : KomoStyles by DarkStyles {
    override val primary = Color(0xFF60A5FA)
    override val primaryForeground = Color.Black
    override val ring = Color(0xFF60A5FA)
}

@Composable
fun App() {
    KomoTheme(komoLightColors = BrandLight, komoDarkColors = BrandDark) {
        // screens
    }
}
```

Each background token has a matching `Foreground` token. Change them as a pair.

From 0.6.0, plain Material 3 components follow these colors too, so `MaterialTheme.colorScheme.error` is your `destructive`. Pass `materialLightColors` and `materialDarkColors` to set the Material colors yourself.

## Dark mode

`isDarkTheme` follows the system by default. Pass your own state to add a toggle.

## Radius

From 0.6.0, `komoRadius` builds every size from one base value. The default base is `8.dp`:

```kotlin
import androidx.compose.ui.unit.dp
import com.komoui.themes.KomoTheme
import com.komoui.themes.komoRadius

KomoTheme(komoRadius = komoRadius(12.dp)) {
    // screens
}
```

On 0.5.0 or older, or to set each size yourself, implement `KomoRadius` and override every size: `radius`, `sm`, `md`, `lg`, `xl`, `xxl`, `xl3` and `full`. Delegating to `Radius` and overriding only `radius` leaves the other sizes unchanged.

## Text, strings and shadows

- `komoTypography` holds the text styles KomoUI components use. Change one with `KomoTypography().copy(...)`. The `typography` parameter is the separate Material 3 `Typography`.
- `strings` takes a `KomoStrings` for built-in labels and accessibility text. Use `KomoStrings().copy(...)` to translate them.
- Shadows come from the styles object, for example `MaterialTheme.styles.shadowMd()`. Apply them with `Modifier.drawShadows(radius, shadows)`.

## Per-component colors

Many components take a `colors` parameter with a matching `...Defaults.colors()`. Single-line fields share `KomoFieldDefaults.colors()`. Use `.copy(...)` on the default.
