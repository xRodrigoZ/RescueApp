package com.example.rescueomar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PetReportDao {

    @Query("SELECT * FROM pet_reports WHERE userEmail = :userEmail ORDER BY id DESC")
    fun observeReportsByUser(userEmail: String): Flow<List<PetReportEntity>>

    @Query("SELECT * FROM pet_reports WHERE id = :reportId LIMIT 1")
    fun observeReportById(reportId: Int): Flow<PetReportEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: PetReportEntity): Long
}