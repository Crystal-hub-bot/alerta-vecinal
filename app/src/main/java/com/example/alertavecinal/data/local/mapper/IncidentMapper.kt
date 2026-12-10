package com.example.alertavecinal.data.mapper

import com.example.alertavecinal.data.local.IncidentEntity
import com.example.alertavecinal.domain.model.IncidentReport

fun IncidentEntity.toDomain(): IncidentReport = IncidentReport(
    id = id,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    authorId = authorId,
    votesCount = votesCount,
    votedByUserIds = votedByUserIds,
    createdAtMillis = createdAtMillis,
    isSynced = isSynced
)

fun IncidentReport.toEntity(): IncidentEntity = IncidentEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    authorId = authorId,
    votesCount = votesCount,
    votedByUserIds = votedByUserIds,
    createdAtMillis = createdAtMillis,
    isSynced = isSynced
)