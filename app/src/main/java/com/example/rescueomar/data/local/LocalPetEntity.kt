package com.example.rescueomar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_pets")
data class LocalPetEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: String = "",
    val name: String,
    val species: String,
    val breed: String,
    val ageMonths: Int,
    val size: String,
    val description: String,
    val imageUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val available: Boolean,
    val isFavorite: Boolean = false
)