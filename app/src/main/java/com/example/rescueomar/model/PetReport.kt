package com.example.rescueomar.model

data class PetReport(
    val id: Int,
    val userEmail: String,
    val species: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String?,
    val date: String,
    val status: String
)