package com.example.kurs.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kurs.data.model.DoseLog
import com.example.kurs.data.model.DoseStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs WHERE scheduledDateEpochDay = :epochDay ORDER BY scheduledTimeMinutes ASC")
    fun getDosesForDay(epochDay: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE scheduledDateEpochDay BETWEEN :from AND :to")
    fun getDosesForRange(from: Long, to: Long): Flow<List<DoseLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(doses: List<DoseLog>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dose: DoseLog): Long

    @Query("UPDATE dose_logs SET status = :status, takenAt = :takenAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: DoseStatus, takenAt: Long?)

    @Query("SELECT COUNT(*) FROM dose_logs WHERE scheduledDateEpochDay BETWEEN :from AND :to AND status = 'TAKEN'")
    fun getTakenCountForRange(from: Long, to: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM dose_logs WHERE scheduledDateEpochDay BETWEEN :from AND :to AND status != 'UPCOMING'")
    fun getTotalScheduledForRange(from: Long, to: Long): Flow<Int>

    @Query("SELECT * FROM dose_logs WHERE medicationId = :medId AND scheduledDateEpochDay = :epochDay")
    suspend fun getDosesForMedAndDay(medId: Long, epochDay: Long): List<DoseLog>
}
