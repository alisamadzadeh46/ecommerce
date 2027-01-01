package com.example.ecommerce.ui.theme

import android.content.res.Resources
import android.graphics.Typeface
import android.graphics.fonts.Font as PlatformFont
import android.graphics.fonts.FontFamily as PlatformFontFamily
import android.os.Build
import androidx.annotation.FontRes
import androidx.annotation.RequiresApi
import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.ecommerce.R

/**
 * The text styles of the design. Persian letters are taller, so Persian has more space between the lines.
 *
 * The name of a product is written from right to left or from left to right after its own language,
 * but it always stays on the side where the lines of the app begin.
 */
internal fun typographyOf(resources: Resources, isPersian: Boolean, isRtl: Boolean): Typography {
    val fonts = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold, FontWeight.ExtraBold)
        .associateWith { if (isPersian) variableFont(R.font.vazirmatn, it) else englishFont(resources, it) }

    fun style(
        size: Double,
        latinLine: Int,
        persianLine: Int,
        weight: FontWeight,
        latinSpacing: Double = 0.0,
    ) = TextStyle(
        fontFamily = fonts.getValue(weight),
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (if (isPersian) persianLine else latinLine).sp,
        // Space between the letters would tear the joined Persian letters apart
        letterSpacing = (if (isPersian) 0.0 else latinSpacing).em,
        textDirection = TextDirection.Content,
        textAlign = if (isRtl) TextAlign.Right else TextAlign.Left,
    )

    val display = style(28.0, 36, 44, FontWeight.ExtraBold, latinSpacing = -0.015)
    val headline = style(22.0, 30, 36, FontWeight.Bold, latinSpacing = -0.015)
    val title = style(18.0, 26, 30, FontWeight.Bold, latinSpacing = -0.015)
    val price = style(18.0, 24, 28, FontWeight.ExtraBold, latinSpacing = -0.015)
    val item = style(15.0, 21, 25, FontWeight.Medium)
    val body = style(14.0, 21, 25, FontWeight.Normal)
    val label = style(12.5, 17, 20, FontWeight.Medium)
    val button = style(16.0, 22, 26, FontWeight.Bold)
    return Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = display,
        headlineLarge = display,
        headlineMedium = headline,
        headlineSmall = headline,
        titleLarge = title,
        titleMedium = price,
        titleSmall = item,
        bodyLarge = item,
        bodyMedium = body,
        bodySmall = label,
        labelLarge = button,
        labelMedium = label,
        labelSmall = label,
    )
}

/** Onest, with Vazirmatn for the letters that Onest does not have, also in the same line. */
private fun englishFont(resources: Resources, weight: FontWeight): FontFamily =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        FontFamily(mixedTypeface(resources, weight.weight))
    } else {
        // Older versions can not combine fonts and use the font of the phone for Persian names
        variableFont(R.font.onest, weight)
    }

@RequiresApi(Build.VERSION_CODES.Q)
private fun mixedTypeface(resources: Resources, weight: Int): Typeface {
    fun family(@FontRes font: Int) = PlatformFontFamily.Builder(
        PlatformFont.Builder(resources, font)
            .setWeight(weight)
            .setFontVariationSettings("'wght' $weight")
            .build(),
    ).build()
    return Typeface.CustomFallbackBuilder(family(R.font.onest))
        .addCustomFallback(family(R.font.vazirmatn))
        .setSystemFallback("sans-serif")
        .build()
}

@OptIn(ExperimentalTextApi::class)
private fun variableFont(@FontRes font: Int, weight: FontWeight) = FontFamily(
    Font(font, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))),
)
