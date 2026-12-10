package com.example.alertavecinal.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.example.alertavecinal.domain.repository.PreferencesRepository
import com.example.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.example.alertavecinal.domain.usecase.ToggleVoteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class IncidentsViewModel(
    private val getNearbyIncidentsUseCase: GetNearbyIncidentsUseCase,
    private val toggleVoteUseCase: ToggleVoteUseCase,
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncidentsUiState(isLoading = true))
    val uiState: StateFlow<IncidentsUiState> = _uiState.asStateFlow()

    private val selectedCategoryFilter = MutableStateFlow<IncidentCategory?>(null)
    private val centerCoords = MutableStateFlow(Pair(17.0654, -96.7236))

    init {
        observeIncidents()
    }

    fun updateCenterLocation(centerLat: Double, centerLng: Double) {
        centerCoords.value = Pair(centerLat, centerLng)
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun observeIncidents() {
        viewModelScope.launch {
            combine(
                preferencesRepository.userPreferences,
                selectedCategoryFilter,
                centerCoords
            ) { prefs, categoryFilter, coords ->
                Triple(prefs, categoryFilter, coords)
            }.flatMapLatest { (prefs, categoryFilter, coords) ->
                getNearbyIncidentsUseCase(
                    centerLat = coords.first,
                    centerLng = coords.second,
                    radiusKm = prefs.searchRadiusKm,
                    visibleCategories = prefs.visibleCategories
                ).mapLatestReports { list ->
                    val filtered = if (categoryFilter == null) {
                        list
                    } else {
                        list.filter { it.category == categoryFilter }
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            incidents = filtered,
                            selectedCategory = categoryFilter,
                            searchRadiusKm = prefs.searchRadiusKm,
                            errorMessage = null
                        )
                    }
                }
            }.collect {}
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.mapLatestReports(
        action: suspend (T) -> Unit
    ): kotlinx.coroutines.flow.Flow<Unit> = kotlinx.coroutines.flow.flow {
        collect { value ->
            action(value)
            emit(Unit)
        }
    }

    fun onSelectCategory(category: IncidentCategory?) {
        selectedCategoryFilter.value = category
    }

    fun onVoteClick(incidentId: String) {
        val userId = authRepository.getCurrentUserIdOrNull() ?: "vecino_invitado"
        viewModelScope.launch {
            toggleVoteUseCase(incidentId = incidentId, userId = userId)
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "No se pudo registrar el voto")
                    }
                }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            incidentRepository.syncPendingReports()
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Error al sincronizar"
                        )
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                }
        }
    }
}