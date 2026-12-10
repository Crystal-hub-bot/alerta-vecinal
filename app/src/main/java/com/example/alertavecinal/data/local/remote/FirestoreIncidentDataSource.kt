package com.example.alertavecinal.data.remote

import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreIncidentDataSource(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("incidents")

    suspend fun upsertIncident(report: IncidentReport): Result<Unit> = runCatching {
        val data = mapOf(
            "id" to report.id,
            "title" to report.title,
            "description" to report.description,
            "category" to report.category.name,
            "status" to report.status.name,
            "latitude" to report.latitude,
            "longitude" to report.longitude,
            "imageUrl" to report.imageUrl,
            "authorId" to report.authorId,
            "votesCount" to report.votesCount,
            "votedByUserIds" to report.votedByUserIds,
            "createdAtMillis" to report.createdAtMillis
        )
        collection.document(report.id).set(data).await()
    }

    suspend fun getAllIncidents(): Result<List<IncidentReport>> = runCatching {
        val snapshot = collection
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            val id = doc.getString("id") ?: doc.id
            val title = doc.getString("title") ?: return@mapNotNull null
            val description = doc.getString("description") ?: ""
            val categoryName = doc.getString("category") ?: IncidentCategory.entries.first().name
            val statusName = doc.getString("status") ?: IncidentStatus.PENDIENTE.name

            val category = runCatching { IncidentCategory.valueOf(categoryName) }
                .getOrDefault(IncidentCategory.entries.first())
            val status = runCatching { IncidentStatus.valueOf(statusName) }
                .getOrDefault(IncidentStatus.PENDIENTE)

            val votedList = (doc.get("votedByUserIds") as? List<*>)
                ?.mapNotNull { it as? String }
                ?: emptyList()

            IncidentReport(
                id = id,
                title = title,
                description = description,
                category = category,
                status = status,
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                imageUrl = doc.getString("imageUrl"),
                localImagePath = null,
                authorId = doc.getString("authorId") ?: "",
                votesCount = (doc.getLong("votesCount") ?: votedList.size.toLong()).toInt(),
                votedByUserIds = votedList,
                createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
                isSynced = true
            )
        }
    }
}