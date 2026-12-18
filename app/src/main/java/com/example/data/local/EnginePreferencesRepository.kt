package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.engineDataStore: DataStore<Preferences> by preferencesDataStore(name = "cloudphone_engine_prefs")

data class EngineSettings(
    val selectedPhoneId: String = "node-us-west-01",
    val darkTheme: Boolean = true,
    val autoKeepAlive: Boolean = true,
    val clipboardBridge: Boolean = true,
    val hapticKeys: Boolean = true,
    val targetFps: Int = 60
)

class EnginePreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_PHONE_ID = stringPreferencesKey("selected_phone_id")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AUTO_KEEP_ALIVE = booleanPreferencesKey("auto_keep_alive")
        val CLIPBOARD_BRIDGE = booleanPreferencesKey("clipboard_bridge")
        val HAPTIC_KEYS = booleanPreferencesKey("haptic_keys")
        val TARGET_FPS = intPreferencesKey("target_fps")
    }

    val settingsFlow: Flow<EngineSettings> = context.engineDataStore.data.map { prefs ->
        EngineSettings(
            selectedPhoneId = prefs[Keys.SELECTED_PHONE_ID] ?: "node-us-west-01",
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            autoKeepAlive = prefs[Keys.AUTO_KEEP_ALIVE] ?: true,
            clipboardBridge = prefs[Keys.CLIPBOARD_BRIDGE] ?: true,
            hapticKeys = prefs[Keys.HAPTIC_KEYS] ?: true,
            targetFps = prefs[Keys.TARGET_FPS] ?: 60
        )
    }

    suspend fun setSelectedPhoneId(phoneId: String) {
        context.engineDataStore.edit { it[Keys.SELECTED_PHONE_ID] = phoneId }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.engineDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAutoKeepAlive(enabled: Boolean) {
        context.engineDataStore.edit { it[Keys.AUTO_KEEP_ALIVE] = enabled }
    }

    suspend fun setClipboardBridge(enabled: Boolean) {
        context.engineDataStore.edit { it[Keys.CLIPBOARD_BRIDGE] = enabled }
    }

    suspend fun setHapticKeys(enabled: Boolean) {
        context.engineDataStore.edit { it[Keys.HAPTIC_KEYS] = enabled }
    }

    suspend fun setTargetFps(fps: Int) {
        context.engineDataStore.edit { it[Keys.TARGET_FPS] = fps }
    }
}
