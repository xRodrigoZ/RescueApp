package com.example.rescueomar.data.mapper

import com.example.rescueomar.data.remote.entity.AdoptionRemoteEntity
import com.example.rescueomar.domain.model.AdoptionRequest

fun AdoptionRemoteEntity.toDomain(): AdoptionRequest = AdoptionRequest(
    id = id,
    petId = petId,
    petName = petName,
    userId = userId,
    userEmail = userEmail,
    notes = notes,
    createdAtMillis = createdAtMillis,
    status = status
)

fun AdoptionRequest.toRemoteEntity(): AdoptionRemoteEntity = AdoptionRemoteEntity(
    id = id,
    petId = petId,
    petName = petName,
    userId = userId,
    userEmail = userEmail,
    notes = notes,
    createdAtMillis = createdAtMillis,
    status = status
)