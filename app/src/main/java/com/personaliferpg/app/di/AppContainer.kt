package com.personaliferpg.app.di

import android.content.Context
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.auth.GoogleAuthHelper
import com.personaliferpg.app.core.database.PersonaDatabase
import com.personaliferpg.app.data.repository.PlayerRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: PersonaDatabase by lazy {
        PersonaDatabase.getInstance(appContext)
    }

    val playerRepository: PlayerRepository by lazy {
        PlayerRepository(database)
    }

    val soundManager: SoundManager by lazy {
        SoundManager(appContext)
    }

    val googleAuthHelper: GoogleAuthHelper by lazy {
        GoogleAuthHelper()
    }
}
