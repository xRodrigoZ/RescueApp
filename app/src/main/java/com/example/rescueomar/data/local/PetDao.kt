package com.example.rescueomar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {

    @Query("SELECT * FROM pets ORDER BY id ASC")
    fun observeAllPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavoritePets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE id = :petId LIMIT 1")
    fun observePetById(petId: Int): Flow<PetEntity?>

    @Query("UPDATE pets SET isFavorite = :isFavorite WHERE id = :petId")
    suspend fun updateFavoriteStatus(petId: Int, isFavorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pets: List<PetEntity>)

    @Query("SELECT COUNT(*) FROM pets")
    suspend fun countPets(): Int
}