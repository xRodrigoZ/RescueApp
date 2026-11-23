package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_pet_reports")
data class LocalPetReportEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: String = "",
    val userId: String,
    val userEmail: String,
    val species: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String?,
    val dateFormatted: String,
    val createdAtMillis: Long,
    val status: String
)