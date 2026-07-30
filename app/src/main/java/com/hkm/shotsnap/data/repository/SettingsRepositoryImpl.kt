package com.hkm.shotsnap.data.repository

import com.hkm.shotsnap.data.local.datastore.SettingsDataStore
import com.hkm.shotsnap.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val settingsDataStore: SettingsDataStore
) : SettingsRepository {

    override fun getDefaultSubject(): Flow<String> {
        return settingsDataStore.defaultSubject
    }

    override fun getGridOverlayEnabled(): Flow<Boolean> {
        return settingsDataStore.gridOverlayEnabled
    }

    override fun getAutoEnhanceEnabled(): Flow<Boolean> {
        return settingsDataStore.autoEnhanceEnabled
    }

    override suspend fun setDefaultSubject(subject: String) {
        settingsDataStore.setDefaultSubject(subject)
    }

    override suspend fun setGridOverlayEnabled(enabled: Boolean) {
        settingsDataStore.setGridOverlayEnabled(enabled)
    }

    override suspend fun setAutoEnhanceEnabled(enabled: Boolean) {
        settingsDataStore.setAutoEnhanceEnabled(enabled)
    }
}