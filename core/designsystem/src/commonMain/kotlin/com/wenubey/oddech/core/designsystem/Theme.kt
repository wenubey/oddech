package com.wenubey.oddech.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

// Calm sky-blue brand; the air-quality scale brings its own colours (AirQualityColors).
private val LightColors = lightColorScheme(
    primary = Color(0xFF0369A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFB),
    onPrimaryContainer = Color(0xFF032F4A),
    secondary = Color(0xFF4B6476),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8F2),
    onSecondaryContainer = Color(0xFF0E1D2A),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    background = Color(0xFFF5FAFE),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF5FAFE),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE1EAF1),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEEF5FA),
    surfaceContainer = Color(0xFFE8F1F8),
    surfaceContainerHigh = Color(0xFFE2ECF4),
    surfaceContainerHighest = Color(0xFFDCE6EF),
    outline = Color(0xFF7A8794),
    outlineVariant = Color(0xFFC6D2DC),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF0B4A6F),
    onPrimaryContainer = Color(0xFFD6EEFB),
    secondary = Color(0xFFB4CADB),
    onSecondary = Color(0xFF1F3342),
    secondaryContainer = Color(0xFF354A59),
    onSecondaryContainer = Color(0xFFDCE8F2),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3F2A00),
    background = Color(0xFF0B1219),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF0B1219),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF334150),
    onSurfaceVariant = Color(0xFFB7C3CE),
    surfaceContainerLowest = Color(0xFF070C11),
    surfaceContainerLow = Color(0xFF121A22),
    surfaceContainer = Color(0xFF161F28),
    surfaceContainerHigh = Color(0xFF202A34),
    surfaceContainerHighest = Color(0xFF2B3540),
    outline = Color(0xFF8592A0),
    outlineVariant = Color(0xFF334150),
    error = Color(0xFFF2B8B5),
)

private val base = Typography()

/** Platform system fonts (Roboto, SF, Segoe…), slightly bolder headings for a data-dense app. */
private val OddechTypography = Typography(
    displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Bold),
    displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Bold),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun OddechTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = OddechTypography,
        content = content,
    )
}

/** Tabular figures keep changing numbers from shifting sideways. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
