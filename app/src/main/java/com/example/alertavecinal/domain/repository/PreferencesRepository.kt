package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun updateRadiusKm(radiusKm: Float)
    suspend fun updateVisibleCategories(categories: Set<IncidentCategory>)
    suspend fun updateDarkTheme(enabled: Boolean)
}