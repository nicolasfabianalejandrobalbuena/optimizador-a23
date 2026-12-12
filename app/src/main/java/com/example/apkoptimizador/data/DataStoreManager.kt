package com.example.apkoptimizador.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val AUTO_MODE_ENABLED: Preferences.Key<Boolean> = booleanPreferencesKey("auto_mode_enabled")
val RAM_THRESHOLD_PERCENT: Preferences.Key<Int> = intPreferencesKey("ram_threshold_percent")
val TEMP_THRESHOLD_CELSIUS: Preferences.Key<Int> = intPreferencesKey("temp_threshold_celsius")
val BATTERY_LOW_PERCENT: Preferences.Key<Int> = intPreferencesKey("battery_low_percent")
val LARGE_FILE_THRESHOLD_MB: Preferences.Key<Long> = longPreferencesKey("large_file_threshold_mb")
val LAST_OPTIMIZATION_TIMESTAMP: Preferences.Key<Long> = longPreferencesKey("last_optimization_timestamp")
val LARGE_FILES_JSON: Preferences.Key<String> = stringPreferencesKey("large_files_json")
val GAME_MODE_ENABLED: Preferences.Key<Boolean> = booleanPreferencesKey("game_mode_enabled")

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_optimizer_prefs")

fun Context.defaults() {
    CoroutineScope(Dispatchers.IO).launch {
        dataStore.edit { preferences ->
            preferences[AUTO_MODE_ENABLED] = true
            preferences[RAM_THRESHOLD_PERCENT] = 15
            preferences[TEMP_THRESHOLD_CELSIUS] = 40
            preferences[BATTERY_LOW_PERCENT] = 20
            preferences[LARGE_FILE_THRESHOLD_MB] = 100
            preferences[LAST_OPTIMIZATION_TIMESTAMP] = System.currentTimeMillis()
            preferences[GAME_MODE_ENABLED] = false
        }
    }
}

suspend fun <T> Context.read(key: Preferences.Key<T>): T? =
    dataStore.data.map { prefs -> prefs[key] }.first()

suspend fun Context.write(key: Preferences.Key<Boolean>, value: Boolean) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: Preferences.Key<Int>, value: Int) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: Preferences.Key<Long>, value: Long) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: Preferences.Key<String>, value: String) =
    dataStore.edit { it[key] = value }