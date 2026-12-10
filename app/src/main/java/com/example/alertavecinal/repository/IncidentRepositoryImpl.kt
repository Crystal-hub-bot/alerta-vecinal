package com.example.alertavecinal.data.repository

import android.location.Location
import com.example.alertavecinal.data.local.IncidentDao
import com.example.alertavecinal.data.mapper.toDomain
import com.example.alertavecinal.data.mapper.toEntity
import com.example.alertavecinal.data.remote.FirestoreIncidentDataSource
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IncidentRepositoryImpl(
    private val incidentDao: IncidentDao,
    private val remoteDataSource: FirestoreIncidentDataSource,
    private val storage: FirebaseStorage
) : IncidentRepository {

    override fun observeNearbyIncidents(
        centerLat: Double,
        centerLng: Double,
        radiusKm: Float
    ): Flow<List<IncidentReport>> {
        val maxDistanceMeters = radiusKm * 1000f
        return incidentDao.observeAllIncidents().map { entities ->
            entities.map { it.toDomain() }.filter { report ->
                val results = FloatArray(1)
                Location.distanceBetween(
                    centerLat,
                    centerLng,
                    report.latitude,
                    report.longitude,
                    results
                )
                results[0] <= maxDistanceMeters
            }
        }
    }

    override suspend fun getIncidentById(incidentId: String): IncidentReport? =
        incidentDao.getIncidentById(incidentId)?.toDomain()

    override suspend fun createReport(
        report: IncidentReport,
        imageBytes: ByteArray?
    ): Result<Unit> {
        // 1. Guarda primero en Room como pendiente de sincronizar para que funcione offline
        val localPending = report.copy(isSynced = false)
        incidentDao.upsertIncident(localPending.toEntity())

        // 2. Intenta subir imagen (si hay bytes) y guardar en Firestore
        return runCatching {
            var uploadedUrl = report.imageUrl
            if (imageBytes != null && imageBytes.isNotEmpty()) {
                val ref = storage.reference.child("incidents/${report.id}/photo.jpg")
                ref.putBytes(imageBytes).await()
                uploadedUrl = ref.downloadUrl.await().toString()
            }

            val syncedReport = localPending.copy(
                imageUrl = uploadedUrl,
                isSynced = true
            )
            remoteDataSource.upsertIncident(syncedReport).getOrThrow()
            incidentDao.upsertIncident(syncedReport.toEntity())
            Unit
        }
    }

    override suspend fun toggleVote(
        incidentId: String,
        userId: String
    ): Result<Unit> = runCatching {
        val current = incidentDao.getIncidentById(incidentId)?.toDomain()
            ?: error("Incidente no encontrado: $incidentId")

        val updatedVoters = if (current.votedByUserIds.contains(userId)) {
            current.votedByUserIds - userId
        } else {
            current.votedByUserIds + userId
        }

        val updated = current.copy(
            votedByUserIds = updatedVoters,
            votesCount = updatedVoters.size,
            isSynced = false
        )
        incidentDao.upsertIncident(updated.toEntity())

        remoteDataSource.upsertIncident(updated).getOrThrow()
        val synced = updated.copy(isSynced = true)
        incidentDao.upsertIncident(synced.toEntity())
        Unit
    }

    override suspend fun updateStatus(
        incidentId: String,
        newStatus: IncidentStatus
    ): Result<Unit> = runCatching {
        val current = incidentDao.getIncidentById(incidentId)?.toDomain()
            ?: error("Incidente no encontrado: $incidentId")

        val updated = current.copy(status = newStatus, isSynced = false)
        incidentDao.upsertIncident(updated.toEntity())

        remoteDataSource.upsertIncident(updated).getOrThrow()
        incidentDao.upsertIncident(updated.copy(isSynced = true).toEntity())
        Unit
    }

    override suspend fun syncPendingReports(): Result<Unit> = runCatching {
        val pending = incidentDao.getUnsyncedIncidents().map { it.toDomain() }
        for (item in pending) {
            remoteDataSource.upsertIncident(item.copy(isSynced = true)).getOrThrow()
            incidentDao.markAsSynced(item.id, item.imageUrl)
        }

        val remoteResult = remoteDataSource.getAllIncidents().getOrThrow()
        incidentDao.upsertIncidents(remoteResult.map { it.toEntity() })
        Unit
    }
}