package com.example.taurus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.example.taurus.di.LocalAppContainer
import com.example.taurus.ui.navigation.TaurusApp
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Unica Activity de la app. Solo monta el tema y provee el grafo de
 * dependencias a la jerarquia de Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TaurusApplication).container

        setContent {
            TaurusTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    TaurusApp()
                }
            }
        }
    }
}
