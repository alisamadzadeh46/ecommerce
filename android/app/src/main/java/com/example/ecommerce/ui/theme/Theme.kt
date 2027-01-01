package com.example.ecommerce.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ecommerce.data.model.Appearance
import com.example.ecommerce.data.model.ThemeMode

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val LocalAppColors = staticCompositionLocalOf<AppColors> { error("EcommerceTheme is missing") }

/** The colors that Material has no name for, such as the color of a discount. */
val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun EcommerceTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val dark = appearance.mode.isDark()
    val colors = appearance.colorTheme.colors(dark)
    val resources = LocalResources.current
    val isPersian = LocalConfiguration.current.locales[0].language == "fa"
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = remember(colors, dark) { colors.toColorScheme(dark) },
            shapes = AppShapes,
            typography = remember(resources, isPersian, isRtl) { typographyOf(resources, isPersian, isRtl) },
            content = content,
        )
    }
}
