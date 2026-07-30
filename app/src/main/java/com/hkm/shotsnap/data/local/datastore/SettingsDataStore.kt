package com.hkm.shotsnap.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shotsnap_settings")

class SettingsDataStore(private val context: Context) {

    private object PreferencesKeys {
        val DEFAULT_SUBJECT = stringPreferencesKey("default_subject")
        val GRID_OVERLAY_ENABLED = booleanPreferencesKey("grid_overlay_enabled")
        val AUTO_ENHANCE_ENABLED = booleanPreferencesKey("auto_enhance_enabled")
    }

    val defaultSubject: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.DEFAULT_SUBJECT] ?: ""
    }

    val gridOverlayEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.GRID_OVERLAY_ENABLED] ?: false
    }

    val autoEnhanceEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.AUTO_ENHANCE_ENABLED] ?: true
    }

    suspend fun setDefaultSubject(subject: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_SUBJECT] = subject
        }
    }

    suspend fun setGridOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_OVERLAY_ENABLED] = enabled
        }
    }

    suspend fun setAutoEnhanceEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_ENHANCE_ENABLED] = enabled
        }
    }
}