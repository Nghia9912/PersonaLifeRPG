package com.personaliferpg.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.personaliferpg.app.ui.navigation.PersonaNavGraph
import com.personaliferpg.app.ui.theme.PersonaLifeRpgTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val appContainer = (application as PersonaApplication).container

        setContent {
            PersonaLifeRpgTheme {
                PersonaNavGraph(appContainer = appContainer)
            }
        }
    }
}
