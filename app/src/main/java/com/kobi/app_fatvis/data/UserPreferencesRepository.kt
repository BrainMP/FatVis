package com.kobi.app_fatvis.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Creamos la instancia de DataStore
private val Context.dataStore by preferencesDataStore(name = "settings")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        // La llave para encontrar nuestro dato
        val IS_PROTECTION_ENABLED = booleanPreferencesKey("is_protection_enabled")
    }

    // LEER: Nos da un flujo constante del estado (si cambia, la UI se entera)
    val isProtectionEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_PROTECTION_ENABLED] ?: false // Falso por defecto
        }

    // ESCRIBIR: Guarda el estado de forma segura
    suspend fun saveProtectionState(isEnabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_PROTECTION_ENABLED] = isEnabled
        }
    }
}