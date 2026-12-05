package com.example.focusapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_prefs")

object FocusPrefsKeys {
    val IS_FOCUS_ACTIVE = booleanPreferencesKey("is_focus_active")
    val SESSION_END_TIMESTAMP = longPreferencesKey("session_end_timestamp")
    val SESSION_DURATION_MS = longPreferencesKey("session_duration_ms")
    val WHITELISTED_APPS = stringPreferencesKey("whitelisted_apps")
    val SESSION_START_TIMESTAMP = longPreferencesKey("session_start_timestamp")
    val RELAPSE_COUNT = intPreferencesKey("relapse_count")
}

data class FocusPrefs(
    val isFocusActive: Boolean = false,
    val sessionEndTimestamp: Long = 0L,
    val sessionStartTimestamp: Long = 0L,
    val sessionDurationMs: Long = 0L,
    val whitelistedApps: Set<String> = emptySet(),
    val relapseCount: Int = 0
)

class FocusDataStore(private val context: Context) {

    val focusPrefs: Flow<FocusPrefs> = context.dataStore.data.map { prefs ->
        val whitelistedJson = prefs[FocusPrefsKeys.WHITELISTED_APPS] ?: "[]"
        val whitelisted = try {
            Json.decodeFromString<List<String>>(whitelistedJson).toSet()
        } catch (e: Exception) {
            emptySet()
        }
        FocusPrefs(
            isFocusActive = prefs[FocusPrefsKeys.IS_FOCUS_ACTIVE] ?: false,
            sessionEndTimestamp = prefs[FocusPrefsKeys.SESSION_END_TIMESTAMP] ?: 0L,
            sessionStartTimestamp = prefs[FocusPrefsKeys.SESSION_START_TIMESTAMP] ?: 0L,
            sessionDurationMs = prefs[FocusPrefsKeys.SESSION_DURATION_MS] ?: 0L,
            whitelistedApps = whitelisted,
            relapseCount = prefs[FocusPrefsKeys.RELAPSE_COUNT] ?: 0
        )
    }

    suspend fun startFocusSession(durationMs: Long, whitelistedApps: Set<String>) {
        val now = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            prefs[FocusPrefsKeys.IS_FOCUS_ACTIVE] = true
            prefs[FocusPrefsKeys.SESSION_START_TIMESTAMP] = now
            prefs[FocusPrefsKeys.SESSION_END_TIMESTAMP] = now + durationMs
            prefs[FocusPrefsKeys.SESSION_DURATION_MS] = durationMs
            prefs[FocusPrefsKeys.WHITELISTED_APPS] = Json.encodeToString(whitelistedApps.toList())
            prefs[FocusPrefsKeys.RELAPSE_COUNT] = 0
        }
    }

    suspend fun endFocusSession() {
        context.dataStore.edit { prefs ->
            prefs[FocusPrefsKeys.IS_FOCUS_ACTIVE] = false
            prefs[FocusPrefsKeys.SESSION_END_TIMESTAMP] = 0L
            prefs[FocusPrefsKeys.SESSION_START_TIMESTAMP] = 0L
            prefs[FocusPrefsKeys.RELAPSE_COUNT] = 0
        }
    }

    suspend fun incrementRelapseCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[FocusPrefsKeys.RELAPSE_COUNT] ?: 0
            prefs[FocusPrefsKeys.RELAPSE_COUNT] = current + 1
        }
    }

    suspend fun updateWhitelistedApps(whitelistedApps: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[FocusPrefsKeys.WHITELISTED_APPS] = Json.encodeToString(whitelistedApps.toList())
        }
    }
}
