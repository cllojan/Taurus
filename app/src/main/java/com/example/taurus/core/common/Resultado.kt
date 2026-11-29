package com.example.taurus.core.common

/**
 * Resultado de una operacion de escritura, para que el ViewModel pueda
 * distinguir exito de error sin depender de excepciones.
 */
sealed interface Resultado<out T> {
    data class Exito<out T>(val dato: T) : Resultado<T>
    data class Error(val mensaje: String, val causa: Throwable? = null) : Resultado<Nothing>
}

inline fun <T> ejecutarSeguro(bloque: () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: Exception) {
        Resultado.Error(e.message ?: "Error inesperado", e)
    }
