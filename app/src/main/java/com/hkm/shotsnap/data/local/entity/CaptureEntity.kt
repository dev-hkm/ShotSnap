package com.hkm.shotsnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "captures")
data class CaptureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,
    val subject: String,
    val extractedText: String?,
    val capturedAt: Long,
    val enhanced: Boolean = false
)