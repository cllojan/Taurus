package com.example.taurus.domain.usecase.explotacion

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.first

/**
 * Fija el peso meta de la explotacion: a cuantos kilos se quiere llevar los
 * toros.
 *
 * Es UN numero para toda la operacion, no uno por animal. De el se deriva
 * "listo para venta" y los dias que faltan para llegar, asi que cambiarlo
 * recalcula el hato entero -- que es exactamente lo que se quiere: subir la
 * meta de 420 a 450 debe dejar de marcar como listos a los que estaban en el
 * medio, sin tocar ninguna ficha.
 *
 * Que un animal se venda antes de alcanzarla, o despues de pasarla, es lo
 * normal. La meta orienta la decision de venta; no la condiciona ni la bloquea.
 */
class GuardarPesoMetaUseCase(
    private val explotacionRepository: ExplotacionRepository
) {
    /** [pesoMetaKg] nulo borra la meta: deja de marcarse cualquier animal como listo. */
    suspend operator fun invoke(pesoMetaKg: Double?): Resultado<String> {
        if (pesoMetaKg != null && pesoMetaKg <= 0.0) {
            return Resultado.Error("El peso meta debe ser mayor a cero")
        }
        if (pesoMetaKg != null && pesoMetaKg > LIMITE_RAZONABLE_KG) {
            // No es una regla de negocio, es un filtro de dedo: un toro de
            // engorde no llega a dos toneladas, y un cero de mas en la meta
            // dejaria al hato entero sin aparecer nunca como listo.
            return Resultado.Error("Revisa el peso meta: no es un peso de un toro")
        }

        return try {
            val explotacion = explotacionRepository.observarExplotacionActiva().first()
                ?: return Resultado.Error("No hay una explotacion activa")

            Resultado.Exito(
                explotacionRepository.guardarExplotacion(
                    explotacion.copy(pesoMetaKg = pesoMetaKg)
                )
            )
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el peso meta", e)
        }
    }

    companion object {
        const val LIMITE_RAZONABLE_KG = 2_000.0
    }
}
