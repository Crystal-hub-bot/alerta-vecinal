package com.example.alertavecinal.presentation.preferences

import com.example.alertavecinal.domain.model.IncidentCategory

data class PreferencesUiState(
    val searchRadiusKm: Float = 3.0f,
    val visibleCategories: Set<IncidentCategory> = IncidentCategory.entries.toSet(),
    val darkTheme: Boolean = false,
    val currentUserId: String? = null
)