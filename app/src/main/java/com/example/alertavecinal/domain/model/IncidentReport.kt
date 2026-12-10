package com.example.alertavecinal.domain.model

data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val status: IncidentStatus,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String?,
    val localImagePath: String?,
    val authorId: String,
    val votesCount: Int,
    val votedByUserIds: List<String>,
    val createdAtMillis: Long,
    val isSynced: Boolean
)