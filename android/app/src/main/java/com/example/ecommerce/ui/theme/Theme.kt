package com.example.ecommerce.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp

val StarColor = Color(0xFFFFB300)

private val LightColors = lightColorScheme(
    primary = Color(0xFFD01127),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410007),
    secondary = Color(0xFF6B5B5A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE4E3),
    onSecondaryContainer = Color(0xFF4A2D2D),
    tertiary = Color(0xFF1B6B3A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD3F2DB),
    onTertiaryContainer = Color(0xFF00210D),
    error = Color(0xFFB3261E),
    background = Color.White,
    onBackground = Color(0xFF211A1A),
    surface = Color.White,
    onSurface = Color(0xFF211A1A),
    surfaceVariant = Color(0xFFF3EDEC),
    onSurfaceVariant = Color(0xFF655B5A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF6F5),
    surfaceContainer = Color(0xFFF7F2F1),
    surfaceContainerHigh = Color(0xFFF3EDEC),
    surfaceContainerHighest = Color(0xFFEDE6E5),
    outline = Color(0xFF877A79),
    outlineVariant = Color(0xFFE4DBDA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB3B4),
    onPrimary = Color(0xFF680013),
    primaryContainer = Color(0xFF8F1023),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = Color(0xFFE0BFBE),
    onSecondary = Color(0xFF402A2A),
    secondaryContainer = Color(0xFF4A3535),
    onSecondaryContainer = Color(0xFFFBE4E3),
    tertiary = Color(0xFF8AD8A1),
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = Color(0xFF0E4F29),
    onTertiaryContainer = Color(0xFFD3F2DB),
    background = Color(0xFF161212),
    onBackground = Color(0xFFEDE0DF),
    surface = Color(0xFF161212),
    onSurface = Color(0xFFEDE0DF),
    surfaceVariant = Color(0xFF332C2C),
    onSurfaceVariant = Color(0xFFCFC2C1),
    surfaceContainerLowest = Color(0xFF110D0D),
    surfaceContainerLow = Color(0xFF1D1818),
    surfaceContainer = Color(0xFF231D1D),
    surfaceContainerHigh = Color(0xFF2B2525),
    surfaceContainerHighest = Color(0xFF362F2F),
    outline = Color(0xFF998C8B),
    outlineVariant = Color(0xFF453C3C),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

/** English product names are written from left to right, also when the app is in Persian. */
private fun TextStyle.byContent() = copy(textDirection = TextDirection.Content)

private val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.byContent(),
        displayMedium = displayMedium.byContent(),
        displaySmall = displaySmall.byContent(),
        headlineLarge = headlineLarge.byContent(),
        headlineMedium = headlineMedium.byContent(),
        headlineSmall = headlineSmall.byContent(),
        titleLarge = titleLarge.byContent(),
        titleMedium = titleMedium.byContent(),
        titleSmall = titleSmall.byContent(),
        bodyLarge = bodyLarge.byContent(),
        bodyMedium = bodyMedium.byContent(),
        bodySmall = bodySmall.byContent(),
        labelLarge = labelLarge.byContent(),
        labelMedium = labelMedium.byContent(),
        labelSmall = labelSmall.byContent(),
    )
}

@Composable
fun EcommerceTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
