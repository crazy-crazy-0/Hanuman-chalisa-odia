package com.hanumanchalisa.odia.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chalisaDataStore: DataStore<Preferences> by preferencesDataStore(name = "chalisa")

/** Small, synchronous-to-read preference store: font size, meaning visibility, path count. */
class ChalisaPrefs(private val context: Context) {

    val fontScale: Flow<Float> =
        context.chalisaDataStore.data.map { it[KEY_FONT_SCALE] ?: DEFAULT_FONT_SCALE }

    val showMeaning: Flow<Boolean> =
        context.chalisaDataStore.data.map { it[KEY_SHOW_MEANING] ?: true }

    val jaapCount: Flow<Int> =
        context.chalisaDataStore.data.map { it[KEY_JAAP_COUNT] ?: 0 }

    suspend fun setFontScale(value: Float) {
        context.chalisaDataStore.edit {
            it[KEY_FONT_SCALE] = value.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        }
    }

    suspend fun setShowMeaning(value: Boolean) {
        context.chalisaDataStore.edit { it[KEY_SHOW_MEANING] = value }
    }

    suspend fun incrementJaap() {
        context.chalisaDataStore.edit { prefs ->
            prefs[KEY_JAAP_COUNT] = (prefs[KEY_JAAP_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetJaap() {
        context.chalisaDataStore.edit { it[KEY_JAAP_COUNT] = 0 }
    }

    companion object {
        const val DEFAULT_FONT_SCALE = 1.0f
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.9f
        const val FONT_STEP = 0.15f

        private val KEY_FONT_SCALE = floatPreferencesKey("font_scale")
        private val KEY_SHOW_MEANING = booleanPreferencesKey("show_meaning")
        private val KEY_JAAP_COUNT = intPreferencesKey("jaap_count")
    }
}
