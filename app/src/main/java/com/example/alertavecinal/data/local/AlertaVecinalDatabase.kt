package com.example.alertavecinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [IncidentEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AlertaVecinalDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
}