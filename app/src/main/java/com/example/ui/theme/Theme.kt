package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkChessColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = MidnightNavyDeep,
    primaryContainer = Color(0xFF3D3114),
    onPrimaryContainer = RoyalGoldBright,
    secondary = Color(0xFF7FA3D1),
    onSecondary = MidnightNavyDeep,
    secondaryContainer = MidnightNavyElevated,
    onSecondaryContainer = Color(0xFFD8E6F8),
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    background = MidnightNavyDeep,
    onBackground = Color(0xFFF6F0E4),
    surface = MidnightNavy,
    onSurface = Color(0xFFF6F0E4),
    surfaceVariant = MidnightNavySurface,
    onSurfaceVariant = Color(0xFFC2C9D6),
    outline = Color(0xFF3E4E6E),
    error = CrimsonCheck,
    onError = Color.White
)

private val LightChessColorScheme = lightColorScheme(
    primary = Color(0xFF9C761B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E8BE),
    onPrimaryContainer = Color(0xFF362600),
    secondary = MidnightNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE4F2),
    onSecondaryContainer = MidnightNavy,
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = MidnightNavyDeep,
    surface = Color.White,
    onSurface = MidnightNavyDeep,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD3C5AA),
    error = CrimsonCheck,
    onError = Color.White
)

private val ChessShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

enum class AppThemeMode { SYSTEM, DARK, LIGHT }

@Composable
fun GameOfChessTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkChessColorScheme else LightChessColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ChessShapes,
        content = content
    )
}
