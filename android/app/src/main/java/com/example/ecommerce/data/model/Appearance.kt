package com.example.ecommerce.data.model

enum class ColorTheme { NAVY, BLUE, PLUM }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** How the user wants the app to look. */
data class Appearance(val colorTheme: ColorTheme = ColorTheme.NAVY, val mode: ThemeMode = ThemeMode.SYSTEM)
