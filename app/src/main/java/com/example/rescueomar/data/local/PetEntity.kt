package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.rescueomar.domain.model.Pet

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remoteId: String = "",
    val name: String,
    val species: String,
    val breed: String,
    val age: String = "",
    val gender: String = "",
    val size: String,
    val description: String,
    val imageUrl: String? = null,
    val location: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isAdopted: Boolean = false,
    val isFavorite: Boolean = false
)

fun PetEntity.toModel(): Pet = Pet(
    id = remoteId.ifBlank { id.toString() },
    remoteId = remoteId,
    name = name,
    species = species,
    breed = breed,
    age = age,
    gender = gender,
    size = size,
    description = description,
    imageUrl = imageUrl,
    location = location,
    latitude = latitude,
    longitude = longitude,
    isFavorite = isFavorite,
    isAdopted = isAdopted
)

fun Pet.toEntity(): PetEntity = PetEntity(
    id = id.toIntOrNull() ?: 0,
    remoteId = remoteId.ifBlank { id },
    name = name,
    species = species,
    breed = breed,
    age = age,
    gender = gender,
    size = size,
    description = description,
    imageUrl = imageUrl,
    location = location,
    latitude = latitude,
    longitude = longitude,
    isAdopted = isAdopted,
    isFavorite = isFavorite
)