package com.hkm.shotsnap.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getDefaultSubject(): Flow<String>
    fun getGridOverlayEnabled(): Flow<Boolean>
    fun getAutoEnhanceEnabled(): Flow<Boolean>
    suspend fun setDefaultSubject(subject: String)
    suspend fun setGridOverlayEnabled(enabled: Boolean)
    suspend fun setAutoEnhanceEnabled(enabled: Boolean)
}