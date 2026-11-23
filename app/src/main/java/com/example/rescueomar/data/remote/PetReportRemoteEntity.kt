package com.example.rescueomar.data.remote.entity

import com.google.firebase.firestore.DocumentId

data class PetReportRemoteEntity(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val species: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String? = null,
    val dateFormatted: String = "",
    val createdAtMillis: Long = 0L,
    val status: String = "Reportado"
)