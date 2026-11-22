package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.rescueomar.model.PetReport

@Entity(tableName = "pet_reports")
data class PetReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String,
    val species: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String?,
    val date: String,
    val status: String
)

fun PetReportEntity.toModel(): PetReport = PetReport(
    id = id,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUri = imageUri,
    date = date,
    status = status
)

fun PetReport.toEntity(): PetReportEntity = PetReportEntity(
    id = id,
    userEmail = userEmail,
    species = species,
    description = description,
    latitude = latitude,
    longitude = longitude,
    imageUri = imageUri,
    date = date,
    status = status
)