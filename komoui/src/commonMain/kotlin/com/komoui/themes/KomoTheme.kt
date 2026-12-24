package com.komoui.themes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalKomoStyles = staticCompositionLocalOf<KomoStyles> { LightStyles }
internal val LocalKomoRadius = staticCompositionLocalOf<KomoRadius> { Radius }
internal val LocalKomoTypography = staticCompositionLocalOf { KomoTypography() }
internal val LocalKomoDarkMode = staticCompositionLocalOf { false }


/**
 * Provides [KomoStyles] and [KomoRadius] through a [CompositionLocalProvider] to be used in KomoUI components.
 * It also applies MaterialTheme with the provided or default Material colors and typography.
 * By default the Material colors are derived from the KomoUI colors (see [toMaterialColors]), so
 * plain Material 3 components follow the theme. To keep the stock Material colors, pass
 * `materialLightColors = lightColorScheme()` and `materialDarkColors = darkColorScheme()`.
 * notes:
 * - Use MaterialTheme.colorScheme for Material Design components.
 * - Use MaterialTheme.styles for KomoUI-specific styling.
 * - Use MaterialTheme.radius for KomoUI-specific styling.
 *
 * @param isDarkTheme Whether the theme should be dark or light. Defaults to the system setting.
 * @param komoLightColors The [KomoStyles] to be used for the light theme. Defaults to [LightStyles].
 * @param komoDarkColors The [KomoStyles] to be used for the dark theme. Defaults to [DarkStyles].
 * @param materialLightColors The Material 3 [ColorScheme] to be used for the light theme. Defaults to [komoLightColors] converted with [toMaterialColors].
 * @param materialDarkColors The Material 3 [ColorScheme] to be used for the dark theme. Defaults to [komoDarkColors] converted with [toMaterialColors].
 * @param komoRadius The [KomoRadius] to be used. Defaults to [Radius].
 * @param komoTypography The [KomoTypography] text tokens to be used. Defaults to [KomoTypography].
 * @param strings The [KomoStrings] (localizable labels/descriptions) to be used. Defaults to English.
 * @param typography The Material 3 [Typography] to be used. Defaults to [DefaultTypography].
 * @param content The composable content to be themed.
 */
@Composable
fun KomoTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    komoLightColors: KomoStyles = LightStyles,
    komoDarkColors: KomoStyles = DarkStyles,
    materialLightColors: ColorScheme = remember(komoLightColors) {
        komoLightColors.toMaterialColors(isDark = false)
    },
    materialDarkColors: ColorScheme = remember(komoDarkColors) {
        komoDarkColors.toMaterialColors(isDark = true)
    },
    komoRadius: KomoRadius = Radius,
    komoTypography: KomoTypography = KomoTypography(),
    strings: KomoStrings = KomoStrings(),
    typography: Typography? = null,
    content: @Composable () -> Unit,
) {
    val colors = if (isDarkTheme) komoDarkColors else komoLightColors
    val materialColorScheme = if (isDarkTheme) materialDarkColors else materialLightColors
    CompositionLocalProvider(
        LocalKomoStyles provides colors,
        LocalKomoRadius provides komoRadius,
        LocalKomoTypography provides komoTypography,
        LocalKomoStrings provides strings,
        LocalKomoDarkMode provides isDarkTheme
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typography ?: DefaultTypography,
            content = content
        )
    }
}

val MaterialTheme.styles: KomoStyles
    @Composable
    @ReadOnlyComposable
    get() = LocalKomoStyles.current

val MaterialTheme.radius: KomoRadius
    @Composable
    @ReadOnlyComposable
    get() = LocalKomoRadius.current

val MaterialTheme.komoTypography: KomoTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalKomoTypography.current

val MaterialTheme.isDark: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalKomoDarkMode.current