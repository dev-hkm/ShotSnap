package com.hkm.shotsnap.data.repository

import com.hkm.shotsnap.data.local.dao.CaptureDao
import com.hkm.shotsnap.data.local.entity.CaptureEntity
import com.hkm.shotsnap.domain.model.Capture
import com.hkm.shotsnap.domain.repository.CaptureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.File

class CaptureRepositoryImpl(
    private val captureDao: CaptureDao,
    private val filesDir: File
) : CaptureRepository {

    override fun getAllCaptures(): Flow<List<Capture>> {
        return captureDao.getAllCaptures().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCapturesBySubject(subject: String): Flow<List<Capture>> {
        return captureDao.getCapturesBySubject(subject).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCapturesByDateRange(startTime: Long, endTime: Long): Flow<List<Capture>> {
        return captureDao.getCapturesByDateRange(startTime, endTime).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCaptureById(id: Long): Flow<Capture?> {
        return captureDao.getCaptureById(id).map { it?.toDomain() }
    }

    override fun getAllSubjects(): Flow<List<String>> {
        return captureDao.getAllSubjects()
    }

    override suspend fun saveCapture(capture: Capture): Long {
        return captureDao.insertCapture(capture.toEntity())
    }

    override suspend fun updateCapture(capture: Capture) {
        captureDao.updateCapture(capture.toEntity())
    }

    override suspend fun deleteCapture(capture: Capture) {
        // Delete the image file
        val file = File(capture.imagePath)
        if (file.exists()) {
            file.delete()
        }
        captureDao.deleteCapture(capture.toEntity())
    }

    override suspend fun deleteCapturesByIds(ids: List<Long>) {
        // Delete image files
        ids.forEach { id ->
            val entity = captureDao.getCaptureById(id).firstOrNull()
            entity?.let {
                val file = File(it.imagePath)
                if (file.exists()) {
                    file.delete()
                }
            }
        }
        captureDao.deleteCapturesByIds(ids)
    }

    override fun searchCaptures(query: String): Flow<List<Capture>> {
        return captureDao.searchCaptures(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private fun CaptureEntity.toDomain(): Capture {
        return Capture(
            id = id,
            imagePath = imagePath,
            subject = subject,
            extractedText = extractedText,
            capturedAt = capturedAt,
            enhanced = enhanced
        )
    }

    private fun Capture.toEntity(): CaptureEntity {
        return CaptureEntity(
            id = id,
            imagePath = imagePath,
            subject = subject,
            extractedText = extractedText,
            capturedAt = capturedAt,
            enhanced = enhanced
        )
    }
}