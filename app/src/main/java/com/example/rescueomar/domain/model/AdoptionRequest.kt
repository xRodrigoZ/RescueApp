package com.example.rescueomar.domain.model

data class AdoptionRequest(
    val id: String = "",
    val petId: String = "",
    val petName: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val notes: String = "",
    val createdAtMillis: Long = 0L,
    val status: String = "Solicitada"
)