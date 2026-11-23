package com.example.rescueomar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PetReportDao {
    @Query("SELECT * FROM pet_reports ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllReports(): Flow<List<PetReportEntity>>

    @Query("SELECT * FROM pet_reports WHERE userEmail = :email OR userId = :userId ORDER BY createdAtMillis DESC, id DESC")
    fun observeReportsByUser(userId: String, email: String): Flow<List<PetReportEntity>>

    @Query("SELECT * FROM pet_reports WHERE remoteId = :id OR CAST(id AS TEXT) = :id LIMIT 1")
    fun observeReportById(id: String): Flow<PetReportEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReport(report: PetReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(reports: List<PetReportEntity>)

    @Query("UPDATE pet_reports SET status = :status WHERE remoteId = :id OR CAST(id AS TEXT) = :id")
    suspend fun updateStatus(id: String, status: String)
}