package com.example.taurus.core.sesion

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Explotacion sobre la que trabaja la sesion.
 *
 * El modelo relacional es multiexplotacion: casi todas las relaciones cuelgan de
 * `explotacion`, asi que toda consulta necesita saber en cual se esta. En vez de
 * arrastrar ese id por los casos de uso y los ViewModels, los repositorios lo
 * leen de aqui y exponen datos ya acotados.
 *
 * Es un flujo y no un valor fijo porque al arrancar la app todavia no se conoce:
 * se resuelve al abrir la base de datos y la UI se recompone cuando llega.
 */
interface SesionActiva {
    val idExplotacion: StateFlow<String?>
    fun activar(idExplotacion: String)
    fun cerrar()
}

class SesionActivaEnMemoria : SesionActiva {

    private val _idExplotacion = MutableStateFlow<String?>(null)
    override val idExplotacion: StateFlow<String?> = _idExplotacion.asStateFlow()

    override fun activar(idExplotacion: String) {
        _idExplotacion.value = idExplotacion
    }

    override fun cerrar() {
        _idExplotacion.value = null
    }
}
