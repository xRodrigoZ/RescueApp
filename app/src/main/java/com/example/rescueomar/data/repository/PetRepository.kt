package com.example.rescueomar.data.repository

import com.example.rescueomar.data.local.PetDao
import com.example.rescueomar.data.local.toModel
import com.example.rescueomar.model.Pet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PetRepository(private val petDao: PetDao) {

    fun observeAllPets(): Flow<List<Pet>> =
        petDao.observeAllPets().map { entities -> entities.map { it.toModel() } }

    fun observeFavoritePets(): Flow<List<Pet>> =
        petDao.observeFavoritePets().map { entities -> entities.map { it.toModel() } }

    fun observePetById(petId: Int): Flow<Pet?> =
        petDao.observePetById(petId).map { it?.toModel() }

    suspend fun toggleFavorite(petId: Int, currentFavorite: Boolean) {
        petDao.updateFavoriteStatus(petId = petId, isFavorite = !currentFavorite)
    }
}