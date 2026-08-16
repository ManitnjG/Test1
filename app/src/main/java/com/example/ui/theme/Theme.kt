package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppThemeMode

private val MidnightTerminalColorScheme = darkColorScheme(
    primary = BullishGreen,
    onPrimary = Color.Black,
    primaryContainer = BullishGreenDark,
    onPrimaryContainer = Color.White,
    secondary = AccentCyan,
    onSecondary = Color.Black,
    secondaryContainer = TradeDarkSurfaceVariant,
    onSecondaryContainer = AccentCyan,
    tertiary = AccentGold,
    onTertiary = Color.Black,
    background = TradeDarkBackground,
    onBackground = TextPrimary,
    surface = TradeDarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = TradeDarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = TradeDarkBorder,
    error = BearishRed,
    onError = Color.White
)

private val OledMatrixColorScheme = darkColorScheme(
    primary = Color(0xFF00FF66),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF006622),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF00E5FF),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF141414),
    onSecondaryContainer = Color(0xFF00FF66),
    tertiary = Color(0xFFFFD700),
    onTertiary = Color.Black,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF9FAFB),
    surface = Color(0xFF0A0A0A),
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = Color(0xFF171717),
    onSurfaceVariant = Color(0xFFA3A3A3),
    outline = Color(0xFF262626),
    error = Color(0xFFFF3366),
    onError = Color.White
)

private val BloombergAmberColorScheme = darkColorScheme(
    primary = Color(0xFFFFB000),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF7A5200),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF00D2FF),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF21262D),
    onSecondaryContainer = Color(0xFFFFB000),
    tertiary = Color(0xFF58A6FF),
    onTertiary = Color.Black,
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF161B22),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF21262D),
    onSurfaceVariant = Color(0xFF8B949E),
    outline = Color(0xFF30363D),
    error = Color(0xFFFF4B4B),
    onError = Color.White
)

private val CyberpunkNeonColorScheme = darkColorScheme(
    primary = Color(0xFF00F0FF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF005860),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFF007F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF231842),
    onSecondaryContainer = Color(0xFF00F0FF),
    tertiary = Color(0xFF7000FF),
    onTertiary = Color.White,
    background = Color(0xFF0B0819),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF15102A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF231842),
    onSurfaceVariant = Color(0xFFA5B4FC),
    outline = Color(0xFF3B2A68),
    error = Color(0xFFFF0055),
    onError = Color.White
)

private val EmeraldTraderColorScheme = darkColorScheme(
    primary = Color(0xFF10B981),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF34D399),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0A2E23),
    onSecondaryContainer = Color(0xFF10B981),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color.Black,
    background = Color(0xFF04130E),
    onBackground = Color(0xFFECFDF5),
    surface = Color(0xFF0A221A),
    onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF12382B),
    onSurfaceVariant = Color(0xFF6EE7B7),
    outline = Color(0xFF1E5643),
    error = Color(0xFFEF4444),
    onError = Color.White
)

private val CleanLightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

fun getThemeColorScheme(themeMode: AppThemeMode): ColorScheme {
    return when (themeMode) {
        AppThemeMode.MIDNIGHT_TERMINAL -> MidnightTerminalColorScheme
        AppThemeMode.OLED_MATRIX -> OledMatrixColorScheme
        AppThemeMode.BLOOMBERG_AMBER -> BloombergAmberColorScheme
        AppThemeMode.CYBERPUNK_NEON -> CyberpunkNeonColorScheme
        AppThemeMode.EMERALD_TRADER -> EmeraldTraderColorScheme
        AppThemeMode.CLEAN_LIGHT -> CleanLightColorScheme
    }
}

@Composable
fun BharatTradeTheme(
    themeMode: AppThemeMode = AppThemeMode.MIDNIGHT_TERMINAL,
    content: @Composable () -> Unit
) {
    val colorScheme = getThemeColorScheme(themeMode)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
