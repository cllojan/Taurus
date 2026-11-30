package com.example.taurus.domain.usecase.explotacion

import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Unidad en que esta finca dice los pesos.
 *
 * La necesitan las pantallas que **piden** un peso, no solo las que lo muestran:
 * si la app dice arrobas, lo que se teclea son arrobas y hay que llevarlo a
 * kilogramos antes de guardar. Olvidarlo en una sola pantalla guarda 30 kg donde
 * van 340, y no se nota -- 30 es un numero creible.
 *
 * Mientras no haya explotacion activa devuelve kilogramos, que es lo que el
 * esquema usa por defecto.
 */
class ObtenerUnidadPesoUseCase(
    private val explotacionRepository: ExplotacionRepository
) {
    operator fun invoke(): Flow<UnidadPeso> =
        explotacionRepository.observarExplotacionActiva()
            .map { it?.unidadPeso ?: UnidadPeso.KILOGRAMO }
}
