package com.example.taurus.domain.usecase.potrero

import com.example.taurus.domain.model.PotreroConFinca
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Los potreros de la explotacion, cada uno con su finca resuelta.
 *
 * Existe porque **un potrero nunca se muestra solo**. "Potrero 4" no dice nada
 * si no se sabe de que finca es, y la finca es la etapa del engorde: elegir un
 * potrero de Engorde en vez de uno de Desarrollo es la decision mas consecuente
 * que se toma sobre un animal. Un desplegable que solo diga el nombre obliga a
 * recordar de memoria a que finca pertenece cada uno.
 *
 * La regla va en un caso de uso y no en cada pantalla porque hay cuatro
 * selectores de potrero -- alta de animal, compra de lote, traslado (origen y
 * destino) y entrega de alimento -- y cuatro copias de la misma regla divergen
 * en cuanto una cambie. Es la lectura de catalogo que si merece envolverse: no
 * devuelve una tabla, cruza dos y deriva la etiqueta.
 */
class ObtenerPotrerosUseCase(
    private val explotacionRepository: ExplotacionRepository
) {
    operator fun invoke(): Flow<List<PotreroConFinca>> =
        combine(
            explotacionRepository.observarPotreros(),
            explotacionRepository.observarFincas()
        ) { potreros, fincas ->
            val fincasPorId = fincas.associateBy { it.id }

            potreros
                .map { PotreroConFinca(potrero = it, finca = fincasPorId[it.idFinca]) }
                // Agrupados por finca: en el desplegable salen juntos los de
                // Desarrollo y juntos los de Engorde, que es como se piensan.
                .sortedWith(compareBy({ it.nombreFinca }, { it.nombre }))
        }
}
