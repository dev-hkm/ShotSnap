package com.hkm.shotsnap

import android.app.Application
import com.hkm.shotsnap.di.AppContainer

class ShotSnapApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}