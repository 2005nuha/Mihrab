package com.example.mihrab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val MihrabColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Ivory,
    secondary = MutedTeal,
    onSecondary = Midnight,
    tertiary = AntiqueGold,
    onTertiary = Midnight,
    background = Ivory,
    onBackground = Midnight,
    surface = CardCream,
    onSurface = Midnight,
    surfaceVariant = WarmSand,
    onSurfaceVariant = DeepEmerald,
    outline = AntiqueGold,
    outlineVariant = WarmSand
)

@Composable
fun MihrabTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = MihrabColorScheme,
            typography = MihrabTypography,
            content = content
        )
    }
}
