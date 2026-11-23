package com.example.rescueomar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PetEntity::class, PetReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RescueDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
    abstract fun petReportDao(): PetReportDao
}