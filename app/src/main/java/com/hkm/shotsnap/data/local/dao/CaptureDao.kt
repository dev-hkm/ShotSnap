package com.hkm.shotsnap.data.local.dao

import androidx.room.*
import com.hkm.shotsnap.data.local.entity.CaptureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CaptureDao {
    @Query("SELECT * FROM captures ORDER BY capturedAt DESC")
    fun getAllCaptures(): Flow<List<CaptureEntity>>

    @Query("SELECT * FROM captures WHERE subject = :subject ORDER BY capturedAt DESC")
    fun getCapturesBySubject(subject: String): Flow<List<CaptureEntity>>

    @Query("SELECT * FROM captures WHERE capturedAt BETWEEN :startTime AND :endTime ORDER BY capturedAt DESC")
    fun getCapturesByDateRange(startTime: Long, endTime: Long): Flow<List<CaptureEntity>>

    @Query("SELECT * FROM captures WHERE id = :id")
    fun getCaptureById(id: Long): Flow<CaptureEntity?>

    @Query("SELECT DISTINCT subject FROM captures ORDER BY subject ASC")
    fun getAllSubjects(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCapture(capture: CaptureEntity): Long

    @Update
    suspend fun updateCapture(capture: CaptureEntity)

    @Delete
    suspend fun deleteCapture(capture: CaptureEntity)

    @Query("DELETE FROM captures WHERE id IN (:ids)")
    suspend fun deleteCapturesByIds(ids: List<Long>)

    @Query("SELECT * FROM captures WHERE extractedText LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%' ORDER BY capturedAt DESC")
    fun searchCaptures(query: String): Flow<List<CaptureEntity>>
}