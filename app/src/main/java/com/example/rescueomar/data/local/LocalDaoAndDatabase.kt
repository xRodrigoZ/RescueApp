package com.example.rescueomar.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalPetDao {

    @Query("SELECT * FROM local_pets ORDER BY localId DESC")
    fun observePets(): Flow<List<LocalPetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pets: List<LocalPetEntity>)

    @Query("DELETE FROM local_pets")
    suspend fun clearAll()
}

@Dao
interface LocalReportDao {

    @Query("SELECT * FROM local_pet_reports WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeReportsByUser(userId: String): Flow<List<LocalPetReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: LocalPetReportEntity): Long
}

@Database(
    entities = [LocalPetEntity::class, LocalPetReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RescueLocalDatabase : RoomDatabase() {

    abstract fun localPetDao(): LocalPetDao
    abstract fun localReportDao(): LocalReportDao

    companion object {
        @Volatile
        private var INSTANCE: RescueLocalDatabase? = null

        fun getInstance(context: Context): RescueLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RescueLocalDatabase::class.java,
                    "rescue_local_cache_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}