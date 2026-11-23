package com.example.rescueomar.data.repository

import android.net.Uri
import com.example.rescueomar.data.local.PetDao
import com.example.rescueomar.data.local.toEntity
import com.example.rescueomar.data.local.toModel
import com.example.rescueomar.domain.model.Pet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PetRepository(
    private val petDao: PetDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val petsCollection = firestore.collection("pets")
    private val adoptionsCollection = firestore.collection("adoption_requests")

    fun observePets(): Flow<List<Pet>> = flow {
        refreshPets()
        emitAll(
            petDao.observeAllPets().map { entities ->
                entities.map { it.toModel() }.distinctBy { it.id }
            }
        )
    }

    fun observeFavoritePets(): Flow<List<Pet>> =
        petDao.observeFavoritePets().map { entities ->
            entities.map { it.toModel() }.distinctBy { it.id }
        }

    fun observePetById(id: String): Flow<Pet?> =
        petDao.observePetById(id).map { entity ->
            entity?.toModel()
        }

    suspend fun refreshPets(): Result<Unit> = runCatching {
        val snapshot = petsCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .get()
            .await()

        val remotePets = snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name").orEmpty()
            val species = doc.getString("species").orEmpty()
            if (name.isBlank() && species.isBlank()) return@mapNotNull null

            val imageUrl = doc.getString("imageUrl")
            val rawAge = doc.getString("age")
                ?: doc.getLong("age")?.let { years ->
                    if (years == 1L) "1 año" else "$years años"
                }
                ?: ""

            val available = doc.getBoolean("available") ?: true

            Pet(
                id = doc.id,
                remoteId = doc.id,
                name = name,
                species = species,
                breed = doc.getString("breed").orEmpty(),
                age = rawAge,
                gender = doc.getString("gender").orEmpty(),
                size = doc.getString("size").orEmpty(),
                description = doc.getString("description").orEmpty(),
                imageUrl = imageUrl,
                location = doc.getString("location").orEmpty(),
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                isFavorite = doc.getBoolean("isFavorite") ?: false,
                isAdopted = !available
            )
        }.distinctBy { it.id }

        if (remotePets.isNotEmpty()) {
            petDao.upsertAll(remotePets.map { it.toEntity() })
        }
    }

    suspend fun toggleFavorite(petId: String, currentFavorite: Boolean? = null): Result<Unit> = runCatching {
        val newValue = !(currentFavorite ?: false)
        petDao.setFavorite(petId, newValue)
        petsCollection.document(petId)
            .update("isFavorite", newValue)
            .await()
    }

    suspend fun requestAdoption(pet: Pet, notes: String = ""): Result<Unit> = runCatching {
        val user = auth.currentUser
        val requestId = UUID.randomUUID().toString()
        val payload = hashMapOf(
            "id" to requestId,
            "petId" to pet.id,
            "petName" to pet.name,
            "userId" to (user?.uid ?: "guest"),
            "userEmail" to (user?.email ?: ""),
            "notes" to notes,
            "createdAtMillis" to System.currentTimeMillis(),
            "status" to "Solicitada"
        )
        adoptionsCollection.document(requestId).set(payload).await()
    }

    suspend fun uploadPetImage(uri: Uri): Result<String> = runCatching {
        val ref = storage.reference.child("pets/${UUID.randomUUID()}.jpg")
        ref.putFile(uri).await()
        ref.downloadUrl.await().toString()
    }
}