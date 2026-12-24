package com.komoui.themes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp

/**
 * Builds a Material 3 [ColorScheme] from these [KomoStyles], so plain Material 3 components
 * follow the KomoUI theme. [KomoTheme] uses it for its default Material colors.
 *
 * Every role comes from these styles except `scrim`, which keeps its Material value.
 *
 * @param isDark Whether these styles are the dark theme. Picks the Material base scheme.
 */
fun KomoStyles.toMaterialColors(isDark: Boolean): ColorScheme {
    val errorContainer = destructive.copy(alpha = 0.1f).compositeOver(background)
    // Pulled toward the foreground: destructive on its own tint is too faint in light mode.
    val onErrorContainer = lerp(destructive, foreground, 0.3f)

    return (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = primaryForeground,
        primaryContainer = secondary,
        onPrimaryContainer = secondaryForeground,
        inversePrimary = primaryForeground,
        secondary = secondary,
        onSecondary = secondaryForeground,
        secondaryContainer = secondary,
        onSecondaryContainer = secondaryForeground,
        tertiary = accent,
        onTertiary = accentForeground,
        tertiaryContainer = accent,
        onTertiaryContainer = accentForeground,
        background = background,
        onBackground = foreground,
        surface = background,
        onSurface = foreground,
        surfaceVariant = muted,
        onSurfaceVariant = mutedForeground,
        surfaceTint = primary,
        inverseSurface = foreground,
        inverseOnSurface = background,
        error = destructive,
        onError = destructiveForeground,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        // Material uses outline for edges that must be visible, such as the unchecked Switch thumb.
        outline = mutedForeground,
        outlineVariant = border,
        surfaceBright = background,
        surfaceDim = background,
        surfaceContainerLowest = card,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = popover,
        surfaceContainerHighest = popover,
        // The "fixed" roles follow their container counterparts.
        primaryFixed = secondary,
        primaryFixedDim = secondary,
        onPrimaryFixed = secondaryForeground,
        onPrimaryFixedVariant = secondaryForeground,
        secondaryFixed = secondary,
        secondaryFixedDim = secondary,
        onSecondaryFixed = secondaryForeground,
        onSecondaryFixedVariant = secondaryForeground,
        tertiaryFixed = accent,
        tertiaryFixedDim = accent,
        onTertiaryFixed = accentForeground,
        onTertiaryFixedVariant = accentForeground,
    )
}
