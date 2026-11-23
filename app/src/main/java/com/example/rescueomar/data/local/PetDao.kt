package com.example.rescueomar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM pets ORDER BY id DESC")
    fun observeAllPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE isFavorite = 1 ORDER BY id DESC")
    fun observeFavoritePets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE remoteId = :id OR CAST(id AS TEXT) = :id LIMIT 1")
    fun observePetById(id: String): Flow<PetEntity?>

    @Query("SELECT COUNT(*) FROM pets")
    suspend fun countPets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(pets: List<PetEntity>)

    @Query("UPDATE pets SET isFavorite = :isFavorite WHERE remoteId = :id OR CAST(id AS TEXT) = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM pets")
    suspend fun clearAll()
}