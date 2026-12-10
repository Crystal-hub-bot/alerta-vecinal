package com.example.alertavecinal.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentStatus

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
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