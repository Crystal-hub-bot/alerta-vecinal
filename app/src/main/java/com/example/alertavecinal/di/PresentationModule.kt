package com.example.alertavecinal.di

import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ToggleVoteUseCase
import com.example.alertavecinal.presentation.auth.LoginViewModel
import com.example.alertavecinal.presentation.create.CreateReportViewModel
import com.example.alertavecinal.presentation.feed.IncidentsViewModel
import com.example.alertavecinal.presentation.preferences.PreferencesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    // Casos de uso
    factory { GetNearbyIncidentsUseCase(get()) }
    factory { CreateReportUseCase(get()) }
    factory { ToggleVoteUseCase(get()) }

    // ViewModels
    viewModel { IncidentsViewModel(get(), get(), get(), get(), get()) }
    viewModel { CreateReportViewModel(get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { PreferencesViewModel(get(), get()) }
}