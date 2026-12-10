package com.example.alertavecinal.domain.model

data class UserPreferences(
    val searchRadiusKm: Float = 3.0f,
    val visibleCategories: Set<IncidentCategory> = IncidentCategory.entries.toSet(),
    val darkTheme: Boolean = false
)