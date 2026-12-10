package com.example.alertavecinal.presentation.feed

import com.example.alertavecinal.domain.model.IncidentReport

data class IncidentsUiState(
    val incidents: List<IncidentReport> = emptyList(),
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val currentUserId: String? = null,
    val errorMessage: String? = null
)