package com.example.taurus.domain.usecase.explotacion

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.first

/**
 * Cambia la unidad en que la finca dice los pesos: kilogramos o arrobas.
 *
 * **No convierte ningun dato guardado.** En la base todo peso esta en
 * kilogramos y ahi se queda: lo unico que cambia es como se muestra y como se
 * interpreta lo que se teclea de aqui en adelante. Convertir las filas seria el
 * error que esta preferencia existe para evitar -- una base con unidades
 * mezcladas no se puede volver a leer con certeza.
 *
 * Por eso tampoco hay nada que migrar ni que revisar al cambiarla: el mismo
 * animal de 340 kg se lee "340 kg" o "29.98 @" sin que su fila se haya tocado.
 */
class GuardarUnidadPesoUseCase(
    private val explotacionRepository: ExplotacionRepository
) {
    suspend operator fun invoke(unidad: UnidadPeso): Resultado<String> = try {
        val explotacion = explotacionRepository.observarExplotacionActiva().first()
            ?: return Resultado.Error("No hay una explotacion activa")

        Resultado.Exito(
            explotacionRepository.guardarExplotacion(explotacion.copy(unidadPeso = unidad))
        )
    } catch (e: Exception) {
        Resultado.Error(e.message ?: "No se pudo cambiar la unidad de peso", e)
    }
}
