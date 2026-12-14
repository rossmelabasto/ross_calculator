package com.rossmel.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.rossmel.calculator.model.ThemeMode

@Composable
fun RossCalculatorTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val rossColors = if (isDark) DarkRossColors else LightRossColors

    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = rossColors.accent,
            onPrimary = rossColors.accentInk,
            secondary = rossColors.second,
            onSecondary = rossColors.fg,
            background = rossColors.bg,
            onBackground = rossColors.fg,
            surface = rossColors.bg2,
            onSurface = rossColors.fg,
            surfaceVariant = rossColors.bg3,
            onSurfaceVariant = rossColors.muted,
            outline = rossColors.line,
            error = rossColors.danger
        )
    } else {
        lightColorScheme(
            primary = rossColors.accent,
            onPrimary = rossColors.accentInk,
            secondary = rossColors.second,
            onSecondary = rossColors.fg,
            background = rossColors.bg,
            onBackground = rossColors.fg,
            surface = rossColors.bg2,
            onSurface = rossColors.fg,
            surfaceVariant = rossColors.bg3,
            onSurfaceVariant = rossColors.muted,
            outline = rossColors.line,
            error = rossColors.danger
        )
    }

    CompositionLocalProvider(LocalRossColors provides rossColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = RossTypography,
            content = content
        )
    }
}
