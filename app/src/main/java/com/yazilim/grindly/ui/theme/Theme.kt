package com.yazilim.grindly.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val MidnightObsidianColorScheme = darkColorScheme(
    primary = ObsidianPrimary,
    onPrimary = ObsidianOnPrimary,
    primaryContainer = ObsidianPrimaryContainer,
    onPrimaryContainer = ObsidianTextPrimary,
    secondary = ObsidianGold,
    onSecondary = ObsidianBackground,
    secondaryContainer = ObsidianGoldContainer,
    onSecondaryContainer = ObsidianGoldSoft,
    tertiary = ObsidianXp,
    onTertiary = ObsidianBackground,
    tertiaryContainer = ObsidianXpTrack,
    onTertiaryContainer = ObsidianXp,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ObsidianElevated,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = ObsidianHp,
    onError = ObsidianBackground,
    errorContainer = ObsidianHpTrack,
    onErrorContainer = ObsidianHp
)

object GrindlyTheme {
    val colors: GrindlyExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGrindlyColors.current
}

@Composable
fun GrindlyTheme(
    extendedColors: GrindlyExtendedColors = GrindlyExtendedColors(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGrindlyColors provides extendedColors) {
        MaterialTheme(
            colorScheme = MidnightObsidianColorScheme,
            typography = GrindlyTypography,
            shapes = MaterialGrindlyShapes,
            content = content
        )
    }
}
