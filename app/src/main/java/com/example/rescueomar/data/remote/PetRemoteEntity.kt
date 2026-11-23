package com.example.rescueomar.data.remote.entity

import com.google.firebase.firestore.DocumentId

data class PetRemoteEntity(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val ageMonths: Int = 0,
    val size: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val available: Boolean = true
)