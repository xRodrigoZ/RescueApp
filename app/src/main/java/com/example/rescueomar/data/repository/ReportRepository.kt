package com.example.rescueomar.data.repository

import com.example.rescueomar.data.local.PetDao
import com.example.rescueomar.data.local.PetEntity
import com.example.rescueomar.data.local.PetReportDao
import com.example.rescueomar.data.local.PetReportEntity
import com.example.rescueomar.data.local.toModel
import com.example.rescueomar.model.PetReport
import com.example.rescueomar.model.ReportStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportRepository(
    private val reportDao: PetReportDao,
    private val petDao: PetDao
) {

    fun observeReportsByUser(userEmail: String): Flow<List<PetReport>> =
        reportDao.observeReportsByUser(userEmail).map { entities -> entities.map { it.toModel() } }

    fun observeReportById(reportId: Int): Flow<PetReport?> =
        reportDao.observeReportById(reportId).map { it?.toModel() }

    suspend fun createReport(
        userEmail: String,
        species: String,
        description: String,
        latitude: Double,
        longitude: Double,
        imageUri: String?
    ): Long {
        val cleanDesc = description.trim()
        val formattedDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        val reportEntity = PetReportEntity(
            userEmail = userEmail,
            species = species,
            description = cleanDesc,
            latitude = latitude,
            longitude = longitude,
            imageUri = imageUri,
            date = formattedDate,
            status = ReportStatus.PUBLISHED
        )
        val reportId = reportDao.insertReport(reportEntity)

        val petEntity = PetEntity(
            name = "$species reportado",
            species = species,
            breed = "Mestizo",
            age = 12,
            size = "Mediano",
            description = cleanDesc,
            imageUri = imageUri,
            latitude = latitude,
            longitude = longitude,
            available = true,
            isFavorite = false
        )
        petDao.insertAll(listOf(petEntity))

        return reportId
    }
}