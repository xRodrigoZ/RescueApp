package com.example.rescueomar.domain.model

data class PetReport(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val species: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String? = null,
    val imageUri: String? = null,
    val date: String = "",
    val dateFormatted: String = "",
    val createdAtMillis: Long = 0L,
    val status: String = ReportStatus.REPORTED.label
)

enum class ReportStatus(val label: String) {
    REPORTED("Reportado"),
    IN_REVIEW("En revisión"),
    RESCUED("Rescatado"),
    CLOSED("Cerrado");

    companion object {
        fun fromString(value: String): ReportStatus {
            return entries.firstOrNull {
                it.label.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            } ?: REPORTED
        }
    }
}

enum class ReportAnimalType(val label: String) {
    DOG("Perro"),
    CAT("Gato"),
    OTHER("Otro")
}