package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.rescueomar.model.Pet

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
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
)

fun PetEntity.toModel(): Pet = Pet(
    id = id,
    name = name,
    species = species,
    breed = breed,
    age = age,
    size = size,
    description = description,
    imageUri = imageUri,
    latitude = latitude,
    longitude = longitude,
    available = available,
    isFavorite = isFavorite
)

fun Pet.toEntity(): PetEntity = PetEntity(
    id = id,
    name = name,
    species = species,
    breed = breed,
    age = age,
    size = size,
    description = description,
    imageUri = imageUri,
    latitude = latitude,
    longitude = longitude,
    available = available,
    isFavorite = isFavorite
)