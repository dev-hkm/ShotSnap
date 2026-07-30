package com.hkm.shotsnap.di

import android.content.Context
import com.hkm.shotsnap.data.local.database.ShotSnapDatabase
import com.hkm.shotsnap.data.local.datastore.SettingsDataStore
import com.hkm.shotsnap.data.repository.CaptureRepositoryImpl
import com.hkm.shotsnap.data.repository.SettingsRepositoryImpl
import com.hkm.shotsnap.domain.repository.CaptureRepository
import com.hkm.shotsnap.domain.repository.SettingsRepository

class AppContainer(context: Context) {
    private val database = ShotSnapDatabase.getInstance(context)
    private val captureDao = database.captureDao()
    private val settingsDataStore = SettingsDataStore(context)
    private val filesDir = context.filesDir

    val captureRepository: CaptureRepository = CaptureRepositoryImpl(captureDao, filesDir)
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(settingsDataStore)
}