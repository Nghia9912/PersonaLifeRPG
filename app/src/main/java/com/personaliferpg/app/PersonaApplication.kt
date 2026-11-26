package com.personaliferpg.app

import android.app.Application
import com.personaliferpg.app.di.AppContainer

class PersonaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
