package com.hkm.shotsnap.domain.model

data class Capture(
    val id: Long = 0,
    val imagePath: String,
    val subject: String,
    val extractedText: String?,
    val capturedAt: Long,
    val enhanced: Boolean = false
)