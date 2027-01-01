package com.example.ecommerce.ui.theme

import androidx.compose.foundation.background
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** All colors of one look of the app, with the names of the design. */
@Immutable
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val line: Color,
    val outline: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    /** Only for low prices: discounts, price drops and the number in the cart. */
    val deal: Color,
    val onDeal: Color,
    val dealContainer: Color,
    val onDealContainer: Color,
    val banner: Color,
    val onBanner: Color,
    val star: Color,
    val inverse: Color,
    val onInverse: Color,
    val inversePrimary: Color,
    val error: Color,
    val errorContainer: Color,
    /** Behind the photos of products. */
    val photo: Color,
    val onPhoto: Color,
)

/** Fills every role of Material, so no default purple is left. */
internal fun AppColors.toColorScheme(dark: Boolean): ColorScheme =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = deal,
        onTertiary = onDeal,
        tertiaryContainer = dealContainer,
        onTertiaryContainer = onDealContainer,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = primary,
        inverseSurface = inverse,
        inverseOnSurface = onInverse,
        error = error,
        onError = surface,
        errorContainer = errorContainer,
        onErrorContainer = error,
        outline = outline,
        outlineVariant = line,
        surfaceBright = surface,
        surfaceDim = background,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surfaceVariant,
    )
