package com.komoui.themes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MaterialColorsTest {

    private val light = LightStyles.toMaterialColors(isDark = false)
    private val dark = DarkStyles.toMaterialColors(isDark = true)

    @Test
    fun lightRolesFollowLightStyles() = assertFollows(LightStyles, light)

    @Test
    fun darkRolesFollowDarkStyles() = assertFollows(DarkStyles, dark)

    @Test
    fun scrimKeepsItsMaterialValue() {
        assertEquals(lightColorScheme().scrim, light.scrim)
        assertEquals(darkColorScheme().scrim, dark.scrim)
    }

    @Test
    fun noRoleKeepsTheStockPurple() {
        val purples = listOf(lightColorScheme().primary, darkColorScheme().primary)
        (light.roles() + dark.roles()).forEach { assertFalse(it in purples, "$it is stock purple") }
    }

    @Test
    fun errorContainerTextIsReadable() {
        listOf(light, dark).forEach {
            val a = it.errorContainer.luminance() + 0.05f
            val b = it.onErrorContainer.luminance() + 0.05f
            assertTrue(maxOf(a, b) / minOf(a, b) >= 4.5f)
        }
    }

    private fun assertFollows(styles: KomoStyles, scheme: ColorScheme) {
        assertEquals(styles.primary, scheme.primary)
        assertEquals(styles.primaryForeground, scheme.onPrimary)
        assertEquals(styles.secondary, scheme.secondary)
        assertEquals(styles.secondaryForeground, scheme.onSecondary)
        assertEquals(styles.accent, scheme.tertiary)
        assertEquals(styles.accentForeground, scheme.onTertiary)
        assertEquals(styles.background, scheme.background)
        assertEquals(styles.foreground, scheme.onSurface)
        assertEquals(styles.muted, scheme.surfaceVariant)
        assertEquals(styles.mutedForeground, scheme.onSurfaceVariant)
        assertEquals(styles.card, scheme.surfaceContainer)
        assertEquals(styles.popover, scheme.surfaceContainerHigh)
        assertEquals(styles.destructive, scheme.error)
        assertEquals(styles.destructiveForeground, scheme.onError)
        assertEquals(styles.mutedForeground, scheme.outline)
        assertEquals(styles.border, scheme.outlineVariant)
    }

    private fun ColorScheme.roles(): List<Color> = listOf(
        primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary,
        secondary, onSecondary, secondaryContainer, onSecondaryContainer,
        tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
        background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant,
        surfaceTint, inverseSurface, inverseOnSurface,
        error, onError, errorContainer, onErrorContainer, outline, outlineVariant,
        surfaceBright, surfaceDim, surfaceContainer, surfaceContainerHigh,
        surfaceContainerHighest, surfaceContainerLow, surfaceContainerLowest,
        primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant,
        secondaryFixed, secondaryFixedDim, onSecondaryFixed, onSecondaryFixedVariant,
        tertiaryFixed, tertiaryFixedDim, onTertiaryFixed, onTertiaryFixedVariant,
    )
}
