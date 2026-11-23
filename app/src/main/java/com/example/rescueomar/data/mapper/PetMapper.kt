package com.example.rescueomar.data.mapper

import com.example.rescueomar.data.local.LocalPetEntity
import com.example.rescueomar.data.remote.entity.PetRemoteEntity
import com.example.rescueomar.domain.model.Pet

fun PetRemoteEntity.toDomain(favoriteIds: Set<String> = emptySet()): Pet = Pet(
    id = id,
    remoteId = id,
    name = name,
    species = species,
    breed = breed,
    age = ageMonths.toString(),
    size = size,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude,
    isFavorite = id in favoriteIds,
    isAdopted = !available
)

fun Pet.toRemoteEntity(): PetRemoteEntity = PetRemoteEntity(
    id = remoteId.ifBlank { id },
    name = name,
    species = species,
    breed = breed,
    ageMonths = age.toIntOrNull() ?: 0,
    size = size,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude,
    available = !isAdopted
)

fun PetRemoteEntity.toLocalEntity(isFavorite: Boolean = false): LocalPetEntity = LocalPetEntity(
    remoteId = id,
    name = name,
    species = species,
    breed = breed,
    ageMonths = ageMonths,
    size = size,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude,
    available = available,
    isFavorite = isFavorite
)

fun LocalPetEntity.toDomain(): Pet = Pet(
    id = remoteId.ifBlank { localId.toString() },
    remoteId = remoteId,
    name = name,
    species = species,
    breed = breed,
    age = ageMonths.toString(),
    size = size,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude,
    isFavorite = isFavorite,
    isAdopted = !available
)