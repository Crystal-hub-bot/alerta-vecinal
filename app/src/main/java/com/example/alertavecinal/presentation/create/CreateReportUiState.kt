package com.example.alertavecinal.presentation.create

import com.example.alertavecinal.domain.model.IncidentCategory

data class CreateReportUiState(
    val title: String = "",
    val description: String = "",
    val category: IncidentCategory = IncidentCategory.entries.first(),
    val latitude: Double = 17.0654,
    val longitude: Double = -96.7236,
    val imageBytes: ByteArray? = null,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CreateReportUiState

        if (title != other.title) return false
        if (description != other.description) return false
        if (category != other.category) return false
        if (latitude != other.latitude) return false
        if (longitude != other.longitude) return false
        if (imageBytes != null) {
            if (other.imageBytes == null) return false
            if (!imageBytes.contentEquals(other.imageBytes)) return false
        } else if (other.imageBytes != null) return false
        if (isSubmitting != other.isSubmitting) return false
        if (isSuccess != other.isSuccess) return false
        if (errorMessage != other.errorMessage) return false

        return true
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + latitude.hashCode()
        result = 31 * result + longitude.hashCode()
        result = 31 * result + (imageBytes?.contentHashCode() ?: 0)
        result = 31 * result + isSubmitting.hashCode()
        result = 31 * result + isSuccess.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        return result
    }
}