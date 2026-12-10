package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository
) {
    operator fun invoke(
        centerLat: Double,
        centerLng: Double,
        radiusKm: Float,
        visibleCategories: Set<IncidentCategory>
    ): Flow<List<IncidentReport>> {
        return incidentRepository
            .observeNearbyIncidents(centerLat, centerLng, radiusKm)
            .map { reports ->
                reports.filter { it.category in visibleCategories }
            }
    }
}