package com.example.rescueomar.model

enum class ReportAnimalType(val label: String) {
    DOG("Perro"),
    CAT("Gato"),
    OTHER("Otro")
}

object ReportStatus {
    const val PUBLISHED = "Reportado"
}