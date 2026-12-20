package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.MapLayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "slovakia_guide_prefs")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.RU,
    val darkTheme: Boolean = true,
    val mapLayer: MapLayerType = MapLayerType.SATELLITE,
    val recentPlaceIds: List<String> = emptyList()
)

class PreferencesStore(private val context: Context) {
    private val keyLang = stringPreferencesKey("language")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyMapLayer = stringPreferencesKey("map_layer")
    private val keyRecentIds = stringPreferencesKey("recent_place_ids")

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val lang = AppLanguage.fromCode(prefs[keyLang])
        val dark = prefs[keyDarkTheme] ?: true
        val layer = MapLayerType.entries.firstOrNull { it.name == prefs[keyMapLayer] }
            ?: MapLayerType.SATELLITE
        val recents = prefs[keyRecentIds]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        UserPreferences(
            language = lang,
            darkTheme = dark,
            mapLayer = layer,
            recentPlaceIds = recents
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[keyLang] = language.code }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[keyDarkTheme] = dark }
    }

    suspend fun setMapLayer(layer: MapLayerType) {
        context.dataStore.edit { it[keyMapLayer] = layer.name }
    }

    suspend fun recordRecentPlace(placeId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[keyRecentIds]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() && it != placeId }
                ?: emptyList()
            val updated = (listOf(placeId) + current).take(15)
            prefs[keyRecentIds] = updated.joinToString(",")
        }
    }
}
