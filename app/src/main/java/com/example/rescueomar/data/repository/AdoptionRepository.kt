package com.example.rescueomar.data.repository

import com.example.rescueomar.domain.model.AdoptionRequest
import com.example.rescueomar.domain.model.Pet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AdoptionRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val adoptionsCollection = firestore.collection("adoption_requests")

    fun observeMyRequests(): Flow<List<AdoptionRequest>> = callbackFlow {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid.orEmpty()
        val email = currentUser?.email.orEmpty()

        val query: Query = if (uid.isNotBlank()) {
            adoptionsCollection.whereEqualTo("userId", uid)
        } else if (email.isNotBlank()) {
            adoptionsCollection.whereEqualTo("userEmail", email)
        } else {
            adoptionsCollection
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            val items = snapshot?.documents?.mapNotNull { doc ->
                AdoptionRequest(
                    id = doc.getString("id") ?: doc.id,
                    petId = doc.getString("petId").orEmpty(),
                    petName = doc.getString("petName").orEmpty(),
                    userId = doc.getString("userId").orEmpty(),
                    userEmail = doc.getString("userEmail").orEmpty(),
                    notes = doc.getString("notes").orEmpty(),
                    createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
                    status = doc.getString("status") ?: "Solicitada"
                )
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()

            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun submitRequest(pet: Pet, notes: String = ""): Result<AdoptionRequest> = runCatching {
        val user = auth.currentUser
        val requestId = UUID.randomUUID().toString()
        val request = AdoptionRequest(
            id = requestId,
            petId = pet.id,
            petName = pet.name,
            userId = user?.uid.orEmpty(),
            userEmail = user?.email.orEmpty(),
            notes = notes.trim(),
            createdAtMillis = System.currentTimeMillis(),
            status = "Solicitada"
        )

        val payload = hashMapOf(
            "id" to request.id,
            "petId" to request.petId,
            "petName" to request.petName,
            "userId" to request.userId,
            "userEmail" to request.userEmail,
            "notes" to request.notes,
            "createdAtMillis" to request.createdAtMillis,
            "status" to request.status
        )

        adoptionsCollection.document(requestId).set(payload).await()
        request
    }
}