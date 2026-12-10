package com.example.alertavecinal.domain.repository

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {
    fun observeNearbyIncidents(
        centerLat: Double,
        centerLng: Double,
        radiusKm: Float
    ): Flow<List<IncidentReport>>

    suspend fun getIncidentById(incidentId: String): IncidentReport?

    suspend fun createReport(
        report: IncidentReport,
        imageBytes: ByteArray?
    ): Result<Unit>

    suspend fun toggleVote(
        incidentId: String,
        userId: String
    ): Result<Unit>

    suspend fun updateStatus(
        incidentId: String,
        newStatus: IncidentStatus
    ): Result<Unit>

    suspend fun syncPendingReports(): Result<Unit>
}