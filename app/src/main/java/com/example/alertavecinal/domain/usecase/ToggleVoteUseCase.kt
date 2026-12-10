package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.repository.IncidentRepository

class ToggleVoteUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(
        incidentId: String,
        userId: String
    ): Result<Unit> {
        if (userId.isBlank()) {
            return Result.failure(IllegalStateException("Debes iniciar sesión para confirmar un reporte"))
        }
        return incidentRepository.toggleVote(incidentId, userId)
    }
}