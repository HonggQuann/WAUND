package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.example.settings.ResolvedClockPalette

@Composable
fun LunarClockTheme(
    palette: ResolvedClockPalette,
    content: @Composable () -> Unit,
) {
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.background,
        secondary = palette.lunar,
        onSecondary = palette.background,
        background = palette.background,
        onBackground = palette.onSurface,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.onSurfaceMuted,
        outline = palette.onSurfaceMuted.copy(alpha = 0.35f),
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
