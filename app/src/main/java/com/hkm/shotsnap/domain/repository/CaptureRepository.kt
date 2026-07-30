package com.hkm.shotsnap.domain.repository

import com.hkm.shotsnap.domain.model.Capture
import kotlinx.coroutines.flow.Flow

interface CaptureRepository {
    fun getAllCaptures(): Flow<List<Capture>>
    fun getCapturesBySubject(subject: String): Flow<List<Capture>>
    fun getCapturesByDateRange(startTime: Long, endTime: Long): Flow<List<Capture>>
    fun getCaptureById(id: Long): Flow<Capture?>
    fun getAllSubjects(): Flow<List<String>>
    suspend fun saveCapture(capture: Capture): Long
    suspend fun updateCapture(capture: Capture)
    suspend fun deleteCapture(capture: Capture)
    suspend fun deleteCapturesByIds(ids: List<Long>)
    fun searchCaptures(query: String): Flow<List<Capture>>
}