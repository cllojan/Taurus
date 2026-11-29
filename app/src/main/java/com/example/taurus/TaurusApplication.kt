package com.example.taurus

import android.app.Application
import com.example.taurus.di.AppContainer
import com.example.taurus.di.AppContainerPorDefecto
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Punto de entrada de la app.
 *
 * Abre la base de datos, siembra la explotacion de demostracion la primera vez
 * y activa la sesion sobre ella. El sembrado corre en un scope propio y no
 * bloquea el arranque: mientras no hay explotacion activa los repositorios
 * emiten listas vacias, asi que la UI se dibuja y se completa al terminar.
 *
 * [HiltAndroidApp] genera el componente raiz de Hilt, ya disponible para cuando
 * se migre la inyeccion; hasta entonces el grafo que consume la UI es [container].
 */
@HiltAndroidApp
class TaurusApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainerPorDefecto(this)

        scope.launch {
            container.sembradoDemo.preparar()
        }
    }
}
