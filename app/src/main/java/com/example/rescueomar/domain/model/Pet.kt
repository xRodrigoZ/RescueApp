package com.example.rescueomar.domain.model

data class Pet(
    val id: String = "",
    val remoteId: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val age: String = "",
    val gender: String = "",
    val size: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val location: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isFavorite: Boolean = false,
    val isAdopted: Boolean = false
)