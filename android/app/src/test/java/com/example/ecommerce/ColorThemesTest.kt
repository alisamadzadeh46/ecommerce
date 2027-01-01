package com.example.ecommerce

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ecommerce.data.model.ColorTheme
import com.example.ecommerce.ui.theme.AppColors
import com.example.ecommerce.ui.theme.colors
import org.junit.Assert.assertEquals
import org.junit.Test

private const val TEXT_CONTRAST = 4.5f

/** Every color theme, also a new one, must be readable. */
class ColorThemesTest {

    @Test
    fun `texts are readable in every theme`() {
        val weak = ColorTheme.entries.flatMap { theme ->
            listOf(false, true).flatMap { dark -> theme.colors(dark).weakPairs().map { "$theme dark=$dark: $it" } }
        }
        assertEquals(emptyList<String>(), weak)
    }

    private fun AppColors.weakPairs(): List<String> =
        mapOf(
            "text on background" to (onSurface to background),
            "text on surface" to (onSurface to surface),
            "text on surface variant" to (onSurface to surfaceVariant),
            "second text on background" to (onSurfaceVariant to background),
            "second text on surface" to (onSurfaceVariant to surface),
            "second text on surface variant" to (onSurfaceVariant to surfaceVariant),
            "link on background" to (primary to background),
            "link on surface" to (primary to surface),
            "button" to (onPrimary to primary),
            "soft button" to (onPrimaryContainer to primaryContainer),
            "deal" to (onDeal to deal),
            "price drop" to (onDealContainer to dealContainer),
            "saving on surface" to (onDealContainer to surface),
            "banner" to (onBanner to banner),
            "message" to (onInverse to inverse),
            "error on surface" to (error to surface),
            "error on background" to (error to background),
            "error button" to (error to errorContainer),
            "photo" to (onPhoto to photo),
        )
            .mapValues { (_, colors) -> contrast(colors.first, colors.second) }
            .filterValues { it < TEXT_CONTRAST }
            .map { (name, contrast) -> "$name $contrast" }

    private fun contrast(first: Color, second: Color): Float {
        val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
