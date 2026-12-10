package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.repository.IncidentRepository

class CreateReportUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(
        report: IncidentReport,
        imageBytes: ByteArray?
    ): Result<Unit> {
        if (report.title.isBlank()) {
            return Result.failure(IllegalArgumentException("El título del reporte es obligatorio"))
        }
        if (report.description.isBlank()) {
            return Result.failure(IllegalArgumentException("La descripción del reporte es obligatoria"))
        }
        return incidentRepository.createReport(report, imageBytes)
    }
}