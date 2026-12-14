package com.devmobile.example.petalert

import android.app.Application
import com.devmobile.example.petalert.ui.AppContainer


class PetAlertApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        appContainer = AppContainer(this)
    }
}