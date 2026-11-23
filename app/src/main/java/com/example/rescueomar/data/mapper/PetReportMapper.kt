package com.example.rescueomar.data.mapper

import com.example.rescueomar.data.local.LocalPetReportEntity
import com.example.rescueomar.data.remote.entity.PetReportRemoteEntity
import com.example.rescueomar.domain.model.PetReport

fun PetReportRemoteEntity.toDomain(): PetReport = PetReport(
    id = id,
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    dateFormatted = dateFormatted,
    createdAtMillis = createdAtMillis,
    status = status
)

fun PetReport.toRemoteEntity(): PetReportRemoteEntity = PetReportRemoteEntity(
    id = id,
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    dateFormatted = dateFormatted,
    createdAtMillis = createdAtMillis,
    status = status
)

fun PetReportRemoteEntity.toLocalEntity(): LocalPetReportEntity = LocalPetReportEntity(
    remoteId = id,
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    dateFormatted = dateFormatted,
    createdAtMillis = createdAtMillis,
    status = status
)

fun LocalPetReportEntity.toDomain(): PetReport = PetReport(
    id = remoteId.ifBlank { localId.toString() },
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUrl = imageUrl,
    dateFormatted = dateFormatted,
    createdAtMillis = createdAtMillis,
    status = status
)