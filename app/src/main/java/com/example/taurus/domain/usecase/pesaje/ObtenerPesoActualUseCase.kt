package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.PesajeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Ultimo peso conocido de un animal.
 *
 * Es el equivalente en la capa de dominio de la vista `v_peso_actual`. El peso
 * actual **no se guarda** en ninguna columna: se deriva del pesaje mas reciente
 * no anulado. Un campo `animal.peso_actual` se desincroniza siempre, porque
 * basta con corregir o anular un pesaje para que mienta.
 *
 * Existe como caso de uso y no como consulta de la pantalla porque la pregunta
 * "¿cuanto pesa hoy este animal?" la hacen tres sitios distintos: la jornada de
 * bascula (para mostrar el peso anterior), la ficha del animal y el calculo de
 * la GDP. Antes [com.example.taurus.ui.feature.pesajes.registro] la resolvia
 * por su cuenta dentro del ViewModel, con su propio `filterNot { anulado }` y
 * su propio `maxByOrNull { fecha }`: la misma regla escrita dos veces, lista
 * para divergir en cuanto una de las dos cambie.
 */
class ObtenerPesoActualUseCase(
    private val pesajeRepository: PesajeRepository
) {
    /** Observa el peso actual del animal; null mientras no tenga ningun pesaje. */
    operator fun invoke(idAnimal: String): Flow<PesoConocido?> =
        pesajeRepository.observarPesajesDeAnimal(idAnimal).map { pesajes ->
            pesajes.ultimoVigenteDe(idAnimal)?.aPesoConocido()
        }

    /**
     * Resuelve el peso actual sobre una lista ya cargada, sin volver a
     * consultar. Lo usa quien tiene los pesajes del hato completo en memoria
     * y no quiere una consulta por animal.
     */
    fun de(idAnimal: String, pesajes: List<Pesaje>): PesoConocido? =
        pesajes.ultimoVigenteDe(idAnimal)?.aPesoConocido()
}

private fun Pesaje.aPesoConocido() = PesoConocido(pesoKg, fecha, metodo)

/**
 * Peso medido en una fecha, con el metodo que se uso.
 *
 * [metodo] viaja junto al peso a proposito: 340 kg a ojo y 340 kg en bascula no
 * valen lo mismo, y la pantalla tiene que poder decir de donde sale la cifra.
 */
data class PesoConocido(
    val pesoKg: Double,
    val fecha: LocalDate,
    val metodo: MetodoPeso?
)
