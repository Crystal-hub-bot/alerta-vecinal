package com.example.alertavecinal.presentation.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PreferencesViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<PreferencesUiState> = combine(
        preferencesRepository.userPreferences,
        authRepository.currentUserId
    ) { prefs, userId ->
        PreferencesUiState(
            searchRadiusKm = prefs.searchRadiusKm,
            visibleCategories = prefs.visibleCategories,
            darkTheme = prefs.darkTheme,
            currentUserId = userId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PreferencesUiState(
            currentUserId = authRepository.getCurrentUserIdOrNull()
        )
    )

    fun onRadiusChange(radiusKm: Float) {
        viewModelScope.launch {
            preferencesRepository.updateRadiusKm(radiusKm)
        }
    }

    fun onToggleCategory(category: IncidentCategory) {
        val current = uiState.value.visibleCategories
        val updated = if (current.contains(category)) {
            if (current.size > 1) current - category else current
        } else {
            current + category
        }
        viewModelScope.launch {
            preferencesRepository.updateVisibleCategories(updated)
        }
    }

    fun onDarkThemeChange(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateDarkTheme(enabled)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}