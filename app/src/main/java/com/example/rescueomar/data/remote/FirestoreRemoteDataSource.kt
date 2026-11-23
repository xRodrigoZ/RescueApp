package com.example.rescueomar.data.remote

import com.example.rescueomar.data.remote.entity.AdoptionRemoteEntity
import com.example.rescueomar.data.remote.entity.PetRemoteEntity
import com.example.rescueomar.data.remote.entity.PetReportRemoteEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRemoteDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val petsCollection = firestore.collection("pets")
    private val reportsCollection = firestore.collection("pet_reports")
    private val adoptionsCollection = firestore.collection("adoptions")

    fun observePets(): Flow<List<PetRemoteEntity>> =
        petsCollection.snapshots().map { snapshot ->
            snapshot.toObjects(PetRemoteEntity::class.java)
        }

    fun observeReportsByUser(userId: String): Flow<List<PetReportRemoteEntity>> =
        reportsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PetReportRemoteEntity::class.java)
            }

    fun observeAdoptionsByUser(userId: String): Flow<List<AdoptionRemoteEntity>> =
        adoptionsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AdoptionRemoteEntity::class.java)
            }

    suspend fun createReportAndPublishPet(
        report: PetReportRemoteEntity,
        pet: PetRemoteEntity
    ) {
        val reportDoc = reportsCollection.document()
        val petDoc = petsCollection.document()

        firestore.runBatch { batch ->
            batch.set(reportDoc, report.copy(id = reportDoc.id))
            batch.set(petDoc, pet.copy(id = petDoc.id))
        }.await()
    }

    suspend fun createAdoptionRequest(adoption: AdoptionRemoteEntity) {
        val adoptionDoc = adoptionsCollection.document()
        adoptionDoc.set(adoption.copy(id = adoptionDoc.id)).await()
    }
}