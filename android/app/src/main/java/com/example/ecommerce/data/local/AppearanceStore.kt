package com.example.ecommerce.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.ecommerce.data.model.Appearance
import com.example.ecommerce.data.model.ColorTheme
import com.example.ecommerce.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Keeps the look of the app. It is not part of the session, so it stays after log out. */
class AppearanceStore(private val dataStore: DataStore<Preferences>) {

    val appearance: Flow<Appearance> = dataStore.data.map { preferences ->
        Appearance(
            colorTheme = ColorTheme.entries.find { it.name == preferences[COLOR_THEME] } ?: ColorTheme.NAVY,
            mode = ThemeMode.entries.find { it.name == preferences[MODE] } ?: ThemeMode.SYSTEM,
        )
    }.distinctUntilChanged()

    suspend fun setColorTheme(colorTheme: ColorTheme) {
        dataStore.edit { it[COLOR_THEME] = colorTheme.name }
    }

    suspend fun setMode(mode: ThemeMode) {
        dataStore.edit { it[MODE] = mode.name }
    }

    private companion object {
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val MODE = stringPreferencesKey("mode")
    }
}
