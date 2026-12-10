package com.example.alertavecinal.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.AuthRepository
import com.example.alertavecinal.domain.usecase.CreateReportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CreateReportViewModel(
    private val createReportUseCase: CreateReportUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onCategoryChange(value: IncidentCategory) {
        _uiState.update { it.copy(category = value) }
    }

    fun onLocationChange(lat: Double, lng: Double) {
        _uiState.update { it.copy(latitude = lat, longitude = lng) }
    }

    fun onImageBytesChange(bytes: ByteArray?) {
        _uiState.update { it.copy(imageBytes = bytes) }
    }

    fun submitReport() {
        val current = _uiState.value
        val authorId = authRepository.getCurrentUserIdOrNull() ?: "vecino_invitado"

        val report = IncidentReport(
            id = UUID.randomUUID().toString(),
            title = current.title.trim(),
            description = current.description.trim(),
            category = current.category,
            status = IncidentStatus.PENDIENTE,
            latitude = current.latitude,
            longitude = current.longitude,
            imageUrl = null,
            localImagePath = null,
            authorId = authorId,
            votesCount = 0,
            votedByUserIds = emptyList(),
            createdAtMillis = System.currentTimeMillis(),
            isSynced = false
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            createReportUseCase(report = report, imageBytes = current.imageBytes)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "No se pudo guardar el reporte"
                        )
                    }
                }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}