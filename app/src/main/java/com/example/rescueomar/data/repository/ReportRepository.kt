package com.example.rescueomar.data.repository

import android.net.Uri
import com.example.rescueomar.data.local.PetDao
import com.example.rescueomar.data.local.PetReportDao
import com.example.rescueomar.data.local.toEntity
import com.example.rescueomar.data.local.toModel
import com.example.rescueomar.domain.model.Pet
import com.example.rescueomar.domain.model.PetReport
import com.example.rescueomar.domain.model.ReportStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ReportRepository(
    private val reportDao: PetReportDao,
    private val petDao: PetDao? = null,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val reportsCollection = firestore.collection("pet_reports")
    private val petsCollection = firestore.collection("pets")

    fun observeReports(): Flow<List<PetReport>> = flow {
        refreshReports()
        emitAll(
            reportDao.observeAllReports().map { entities ->
                entities.map { it.toModel() }
            }
        )
    }

    fun observeMyReports(): Flow<List<PetReport>> {
        val user = auth.currentUser
        val uid = user?.uid.orEmpty()
        val email = user?.email.orEmpty()
        return reportDao.observeReportsByUser(uid, email).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun observeReportById(id: String): Flow<PetReport?> =
        reportDao.observeReportById(id).map { entity ->
            entity?.toModel()
        }

    suspend fun refreshReports(): Result<Unit> = runCatching {
        val snapshot = reportsCollection
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .get()
            .await()

        val remoteReports = snapshot.documents.mapNotNull { doc ->
            val species = doc.getString("species").orEmpty()
            val description = doc.getString("description").orEmpty()
            if (species.isBlank() && description.isBlank()) return@mapNotNull null

            val imageUrl = doc.getString("imageUrl")
            val date = doc.getString("date").orEmpty()
            val statusString = doc.getString("status") ?: ReportStatus.REPORTED.label

            PetReport(
                id = doc.id,
                userId = doc.getString("userId").orEmpty(),
                userEmail = doc.getString("userEmail").orEmpty(),
                species = species,
                description = description,
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                imageUrl = imageUrl,
                imageUri = imageUrl,
                date = date,
                dateFormatted = date,
                createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
                status = ReportStatus.fromString(statusString).label
            )
        }

        if (remoteReports.isNotEmpty()) {
            reportDao.upsertAll(remoteReports.map { it.toEntity() })
        }
    }

    suspend fun submitReport(
        species: String,
        description: String,
        latitude: Double,
        longitude: Double,
        imageUri: Uri? = null,
        status: ReportStatus = ReportStatus.REPORTED
    ): Result<PetReport> = runCatching {
        val user = auth.currentUser
        val reportId = UUID.randomUUID().toString()
        val nowMillis = System.currentTimeMillis()
        val dateFormatted = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(Date(nowMillis))

        val uploadedUrl: String? = imageUri?.let { uri ->
            val storageRef = storage.reference.child("reports/$reportId.jpg")
            storageRef.putFile(uri).await()
            storageRef.downloadUrl.await().toString()
        }

        val finalImage = uploadedUrl ?: imageUri?.toString()
        val statusLabel = status.label
        val cleanSpecies = species.trim()
        val cleanDescription = description.trim()

        val report = PetReport(
            id = reportId,
            userId = user?.uid.orEmpty(),
            userEmail = user?.email.orEmpty(),
            species = cleanSpecies,
            description = cleanDescription,
            latitude = latitude,
            longitude = longitude,
            imageUrl = uploadedUrl,
            imageUri = finalImage,
            date = dateFormatted,
            dateFormatted = dateFormatted,
            createdAtMillis = nowMillis,
            status = statusLabel
        )

        val firestoreData = hashMapOf(
            "id" to report.id,
            "userId" to report.userId,
            "userEmail" to report.userEmail,
            "species" to report.species,
            "description" to report.description,
            "latitude" to report.latitude,
            "longitude" to report.longitude,
            "imageUrl" to finalImage,
            "date" to report.date,
            "createdAtMillis" to report.createdAtMillis,
            "status" to statusLabel
        )

        reportsCollection.document(reportId).set(firestoreData).await()
        reportDao.upsertReport(report.toEntity())

        // Publicar también en el catálogo de mascotas disponibles ("pets")
        val petName = "${cleanSpecies.ifBlank { "Mascota" }} reportado"
        val pet = Pet(
            id = reportId,
            remoteId = reportId,
            name = petName,
            species = cleanSpecies.ifBlank { "Otro" },
            breed = "Mestizo",
            age = "Desconocida",
            gender = "No especificado",
            size = "Mediano",
            description = cleanDescription,
            imageUrl = finalImage,
            location = String.format(Locale.US, "%.4f, %.4f", latitude, longitude),
            latitude = latitude,
            longitude = longitude,
            isFavorite = false,
            isAdopted = false
        )

        val petFirestoreData = hashMapOf(
            "id" to pet.id,
            "name" to pet.name,
            "species" to pet.species,
            "breed" to pet.breed,
            "age" to pet.age,
            "gender" to pet.gender,
            "size" to pet.size,
            "description" to pet.description,
            "imageUrl" to pet.imageUrl,
            "location" to pet.location,
            "latitude" to pet.latitude,
            "longitude" to pet.longitude,
            "isFavorite" to false,
            "available" to true
        )

        petsCollection.document(reportId).set(petFirestoreData).await()
        petDao?.upsertAll(listOf(pet.toEntity()))

        report
    }

    suspend fun createReport(
        species: String,
        description: String,
        latitude: Double,
        longitude: Double,
        imageUri: Uri? = null,
        status: ReportStatus = ReportStatus.REPORTED
    ): Result<PetReport> = submitReport(
        species = species,
        description = description,
        latitude = latitude,
        longitude = longitude,
        imageUri = imageUri,
        status = status
    )

    suspend fun updateReportStatus(reportId: String, newStatus: ReportStatus): Result<Unit> = runCatching {
        val label = newStatus.label
        reportDao.updateStatus(reportId, label)
        reportsCollection.document(reportId)
            .update("status", label)
            .await()
    }
}