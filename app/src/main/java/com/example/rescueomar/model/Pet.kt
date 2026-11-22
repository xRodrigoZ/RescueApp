package com.example.rescueomar.model

data class Pet(
    val id: Int,
    val name: String,
    val species: String,
    val breed: String,
    val age: Int,
    val size: String,
    val description: String,
    val imageUri: String?,
    val latitude: Double,
    val longitude: Double,
    val available: Boolean,
    val isFavorite: Boolean = false
) {
    val ageFormatted: String
        get() = when {
            age <= 0 -> "Cachorro / Menos de 1 año"
            age == 1 -> "1 año"
            else -> "$age años"
        }

    val statusFormatted: String
        get() = if (available) "Disponible para adopción" else "Adoptado"
}