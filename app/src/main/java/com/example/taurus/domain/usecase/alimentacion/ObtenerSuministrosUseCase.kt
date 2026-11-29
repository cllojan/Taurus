package com.example.taurus.domain.usecase.alimentacion

import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Suministro de alimento con el potrero y el insumo resueltos, y con el costo
 * que le asigno el movimiento de inventario.
 *
 * El costo no esta en `suministro`: vive en el `movimiento_inventario` de salida
 * que genero esa entrega, valorado al ultimo costo de compra del insumo. De ahi
 * se lee para no duplicar el dato en dos relaciones.
 */
data class SuministroDetallado(
    val suministro: Suministro,
    val potrero: Potrero?,
    val insumo: Insumo?,
    val costo: Double
) {
    val nombrePotrero: String get() = potrero?.nombre ?: "Potrero eliminado"
    val nombreInsumo: String get() = insumo?.nombre ?: "Insumo eliminado"
    val unidad: String get() = insumo?.unidadMedida ?: "u"
}

class ObtenerSuministrosUseCase(
    private val inventarioRepository: InventarioRepository,
    private val explotacionRepository: ExplotacionRepository
) {
    operator fun invoke(): Flow<List<SuministroDetallado>> =
        combine(
            inventarioRepository.observarSuministros(),
            explotacionRepository.observarPotreros(),
            inventarioRepository.observarInsumos(),
            inventarioRepository.observarMovimientos()
        ) { suministros, potreros, insumos, movimientos ->
            val potrerosPorId = potreros.associateBy { it.id }
            val insumosPorId = insumos.associateBy { it.id }
            val costoPorSuministro = costosPorSuministro(movimientos)

            suministros
                .sortedByDescending { it.fecha }
                .map { suministro ->
                    SuministroDetallado(
                        suministro = suministro,
                        potrero = potrerosPorId[suministro.idPotrero],
                        insumo = insumosPorId[suministro.idInsumo],
                        costo = costoPorSuministro[suministro.id] ?: 0.0
                    )
                }
        }

    private fun costosPorSuministro(movimientos: List<MovimientoInventario>): Map<String, Double> =
        movimientos
            .filter { !it.anulado && it.idSuministro != null }
            .groupBy { it.idSuministro!! }
            .mapValues { (_, lista) -> lista.sumOf { it.valor ?: 0.0 } }
}
