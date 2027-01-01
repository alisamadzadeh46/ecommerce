package com.example.ecommerce.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class Tokens(val access: String, val refresh: String)

/** Keeps the tokens of the signed in user. */
class SessionStore(private val dataStore: DataStore<Preferences>) {

    private val tokens: Flow<Tokens?> = dataStore.data.map { preferences ->
        val access = preferences[ACCESS]
        val refresh = preferences[REFRESH]
        if (access != null && refresh != null) Tokens(access, refresh) else null
    }

    val isLoggedIn: Flow<Boolean> = tokens.map { it != null }.distinctUntilChanged()

    suspend fun current(): Tokens? = tokens.first()

    suspend fun save(tokens: Tokens) {
        dataStore.edit {
            it[ACCESS] = tokens.access
            it[REFRESH] = tokens.refresh
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val ACCESS = stringPreferencesKey("access")
        val REFRESH = stringPreferencesKey("refresh")
    }
}
