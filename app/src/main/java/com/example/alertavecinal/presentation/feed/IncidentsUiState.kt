package com.example.alertavecinal.presentation.feed

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport

data class IncidentsUiState(
    val isLoading: Boolean = false,
    val incidents: List<IncidentReport> = emptyList(),
    val selectedCategory: IncidentCategory? = null,
    val searchRadiusKm: Float = 3.0f,
    val errorMessage: String? = null
)