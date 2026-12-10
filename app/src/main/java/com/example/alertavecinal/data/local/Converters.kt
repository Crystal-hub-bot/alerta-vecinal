package com.example.alertavecinal.data.local

import androidx.room.TypeConverter
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentStatus

class Converters {

    @TypeConverter
    fun fromCategory(category: IncidentCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): IncidentCategory =
        runCatching { IncidentCategory.valueOf(value) }
            .getOrDefault(IncidentCategory.entries.first())

    @TypeConverter
    fun fromStatus(status: IncidentStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): IncidentStatus =
        runCatching { IncidentStatus.valueOf(value) }
            .getOrDefault(IncidentStatus.PENDIENTE)

    @TypeConverter
    fun fromStringList(items: List<String>): String =
        items.joinToString(separator = "|")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|")
}