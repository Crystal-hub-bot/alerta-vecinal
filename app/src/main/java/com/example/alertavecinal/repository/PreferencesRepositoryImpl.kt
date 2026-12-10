package com.example.alertavecinal.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    private object Keys {
        val SEARCH_RADIUS_KM = floatPreferencesKey("search_radius_km")
        val VISIBLE_CATEGORIES = stringSetPreferencesKey("visible_categories")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    override val userPreferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        val radiusKm = prefs[Keys.SEARCH_RADIUS_KM] ?: 3.0f
        val darkTheme = prefs[Keys.DARK_THEME] ?: false
        val savedCategories = prefs[Keys.VISIBLE_CATEGORIES]
        val categories = if (savedCategories == null) {
            IncidentCategory.entries.toSet()
        } else {
            savedCategories.mapNotNull { name ->
                runCatching { IncidentCategory.valueOf(name) }.getOrNull()
            }.toSet()
        }

        UserPreferences(
            searchRadiusKm = radiusKm,
            visibleCategories = categories,
            darkTheme = darkTheme
        )
    }

    override suspend fun updateRadiusKm(radiusKm: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.SEARCH_RADIUS_KM] = radiusKm
        }
    }

    override suspend fun updateVisibleCategories(categories: Set<IncidentCategory>) {
        dataStore.edit { prefs ->
            prefs[Keys.VISIBLE_CATEGORIES] = categories.map { it.name }.toSet()
        }
    }

    override suspend fun updateDarkTheme(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }
}