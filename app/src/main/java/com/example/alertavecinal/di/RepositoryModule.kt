package com.example.alertavecinal.di

import com.example.alertavecinal.data.repository.AuthRepositoryImpl
import com.example.alertavecinal.data.repository.IncidentRepositoryImpl
import com.example.alertavecinal.data.repository.PreferencesRepositoryImpl
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ToggleVoteUseCase
import org.koin.dsl.module

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(get()) }
    single<IncidentRepository> { IncidentRepositoryImpl(get(), get(), get()) }

    factory { CreateReportUseCase(get()) }
    factory { GetNearbyIncidentsUseCase(get()) }
    factory { ToggleVoteUseCase(get()) }
}