package com.example.alertavecinal.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.alertavecinal.data.local.AlertaVecinalDatabase
import com.example.alertavecinal.data.local.IncidentDao
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "alerta_vecinal_prefs"
)

val databaseModule = module {
    single<DataStore<Preferences>> { androidContext().dataStore }

    single<AlertaVecinalDatabase> {
        Room.databaseBuilder(
            androidContext(),
            AlertaVecinalDatabase::class.java,
            "alerta_vecinal.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single<IncidentDao> { get<AlertaVecinalDatabase>().incidentDao() }
}