package com.example.apkoptimizador.data

import android.content.Context
import androidx.datastore.preferences.core.BooleanPreferencesKey
import androidx.datastore.preferences.core.DataStore
import androidx.datastore.preferences.core.IntPreferencesKey
import androidx.datastore.preferences.core.LongPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.StringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val AUTO_MODE_ENABLED: BooleanPreferencesKey = booleanPreferencesKey("auto_mode_enabled")
val RAM_THRESHOLD_PERCENT: IntPreferencesKey = intPreferencesKey("ram_threshold_percent")
val TEMP_THRESHOLD_CELSIUS: IntPreferencesKey = intPreferencesKey("temp_threshold_celsius")
val BATTERY_LOW_PERCENT: IntPreferencesKey = intPreferencesKey("battery_low_percent")
val LARGE_FILE_THRESHOLD_MB: LongPreferencesKey = longPreferencesKey("large_file_threshold_mb")
val LAST_OPTIMIZATION_TIMESTAMP: LongPreferencesKey = longPreferencesKey("last_optimization_timestamp")
val LARGE_FILES_JSON: StringPreferencesKey = stringPreferencesKey("large_files_json")

val Context.dataStore: DataStore<Preferences> by lazy {
    preferencesDataStore(this, "app_optimizer_prefs")
}

fun Context.defaults() {
    dataStore.edit { preferences ->
        preferences[AUTO_MODE_ENABLED] = true
        preferences[RAM_THRESHOLD_PERCENT] = 15
        preferences[TEMP_THRESHOLD_CELSIUS] = 40
        preferences[BATTERY_LOW_PERCENT] = 20
        preferences[LARGE_FILE_THRESHOLD_MB] = 100
        preferences[LAST_OPTIMIZATION_TIMESTAMP] = System.currentTimeMillis()
    }
}

suspend fun <T> Context.read(key: Preferences.Key<T>): T? =
    dataStore.data.map { prefs -> prefs[key] }.first()

suspend fun Context.write(key: BooleanPreferencesKey, value: Boolean) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: IntPreferencesKey, value: Int) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: LongPreferencesKey, value: Long) =
    dataStore.edit { it[key] = value }

suspend fun Context.write(key: StringPreferencesKey, value: String) =
    dataStore.edit { it[key] = value }