package com.example.taurus.di

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Hace accesible el [AppContainer] desde cualquier pantalla sin pasarlo por
 * parametro en toda la jerarquia. Lo provee MainActivity.
 */
val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("Falta proporcionar AppContainer con CompositionLocalProvider.")
}
