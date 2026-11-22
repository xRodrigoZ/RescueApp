package com.example.rescueomar

import android.app.Application
import com.example.rescueomar.data.local.AppDatabase
import com.example.rescueomar.data.location.LocationTracker
import com.example.rescueomar.data.media.ImageStorageManager
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.data.repository.SessionRepository

class RescueApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val petRepository: PetRepository by lazy { PetRepository(database.petDao()) }
    val reportRepository: ReportRepository by lazy {
        ReportRepository(database.petReportDao(), database.petDao())
    }
    val sessionRepository: SessionRepository by lazy { SessionRepository() }
    val locationTracker: LocationTracker by lazy { LocationTracker(this) }
    val imageStorageManager: ImageStorageManager by lazy { ImageStorageManager(this) }
}