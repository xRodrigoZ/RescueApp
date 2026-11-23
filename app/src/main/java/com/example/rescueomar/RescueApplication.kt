package com.example.rescueomar

import android.app.Application
import androidx.room.Room
import com.example.rescueomar.data.local.RescueDatabase
import com.example.rescueomar.data.location.LocationTracker
import com.example.rescueomar.data.media.ImageStorageManager
import com.example.rescueomar.data.repository.AdoptionRepository
import com.example.rescueomar.data.repository.AuthRepository
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.google.firebase.FirebaseApp

class RescueApplication : Application() {

    val database: RescueDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            RescueDatabase::class.java,
            "rescue_omar_db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository()
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepository(authRepository)
    }

    val petRepository: PetRepository by lazy {
        PetRepository(petDao = database.petDao())
    }

    val reportRepository: ReportRepository by lazy {
        ReportRepository(
            reportDao = database.petReportDao(),
            petDao = database.petDao()
        )
    }

    val adoptionRepository: AdoptionRepository by lazy {
        AdoptionRepository()
    }

    val locationTracker: LocationTracker by lazy {
        LocationTracker(applicationContext)
    }

    val imageStorageManager: ImageStorageManager by lazy {
        ImageStorageManager(applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}