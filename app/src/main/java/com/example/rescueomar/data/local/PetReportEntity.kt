package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.rescueomar.domain.model.PetReport

@Entity(tableName = "pet_reports")
data class PetReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remoteId: String = "",
    val userId: String = "",
    val userEmail: String,
    val species: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String?,
    val date: String,
    val createdAtMillis: Long = 0L,
    val status: String
)

fun PetReportEntity.toModel(): PetReport = PetReport(
    id = remoteId.ifBlank { id.toString() },
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUri = imageUri,
    imageUrl = imageUri,
    date = date,
    dateFormatted = date,
    createdAtMillis = createdAtMillis,
    status = status
)

fun PetReport.toEntity(): PetReportEntity = PetReportEntity(
    id = id.toIntOrNull() ?: 0,
    remoteId = id,
    userId = userId,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUri = imageUri ?: imageUrl,
    date = date,
    createdAtMillis = createdAtMillis,
    status = status
)