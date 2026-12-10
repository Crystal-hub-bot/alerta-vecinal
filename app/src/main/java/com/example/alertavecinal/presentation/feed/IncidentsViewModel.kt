package com.example.alertavecinal.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ToggleVoteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class IncidentsViewModel(
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val toggleVoteUseCase: ToggleVoteUseCase,
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _centerLocation = MutableStateFlow(17.0654 to -96.7236)

    private val _uiState = MutableStateFlow(IncidentsUiState())
    val uiState: StateFlow<IncidentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _centerLocation,
                preferencesRepository.userPreferences
            ) { location, prefs ->
                Triple(location, prefs.searchRadiusKm, prefs.visibleCategories)
            }.flatMapLatest { (location, radiusKm, categories) ->
                getNearbyIncidentsUseCase(
                    centerLat = location.first,
                    centerLng = location.second,
                    radiusKm = radiusKm,
                    visibleCategories = categories
                )
            }.collect { list ->
                _uiState.update {
                    it.copy(
                        incidents = list,
                        isLoading = false
                    )
                }
            }
        }

        viewModelScope.launch {
            authRepository.currentUserId.collect { uid ->
                _uiState.update { it.copy(currentUserId = uid) }
            }
        }

        syncReports()
    }

    fun onToggleVote(incidentId: String) {
        val userId = authRepository.getCurrentUserIdOrNull().orEmpty()
        viewModelScope.launch {
            toggleVoteUseCase(incidentId = incidentId, userId = userId)
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "No se pudo registrar el voto")
                    }
                }
        }
    }

    fun syncReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, errorMessage = null) }
            incidentRepository.syncPendingReports()
                .onSuccess {
                    _uiState.update { it.copy(isSyncing = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            errorMessage = err.message ?: "Error al sincronizar reportes"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}