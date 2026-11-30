package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.ConsumoInsumo
import com.example.taurus.domain.model.TipoMovimiento
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.YearMonth

/**
 * En que se va la plata de bodega: consumo por finca, insumo y mes. Equivale a
 * `v_consumo_insumo_finca`.
 *
 * Responde la pregunta que el costo por animal no contesta: si la cuenta de
 * medicina subio, en cual de las dos fincas subio y desde que mes.
 *
 * Solo entran las salidas: las entradas son compra, no consumo, y un ajuste de
 * inventario no es plata gastada sino un error de conteo que se corrige.
 */
class ObtenerConsumoInsumosUseCase(
    private val inventarioRepository: InventarioRepository,
    private val explotacionRepository: ExplotacionRepository
) {
    operator fun invoke(): Flow<List<ConsumoInsumo>> =
        combine(
            inventarioRepository.observarMovimientos(),
            inventarioRepository.observarInsumos(),
            inventarioRepository.observarDetallesCompraInsumo(),
            explotacionRepository.observarFincas()
        ) { movimientos, insumos, detallesCompra, fincas ->
            val referencia = promedioPorInsumo(detallesCompra)
            val insumosPorId = insumos.associateBy { it.id }
            val fincasPorId = fincas.associateBy { it.id }

            movimientos
                .filter { !it.anulado && it.tipo == TipoMovimiento.SALIDA && it.idFinca != null }
                // Una salida sin finca no se puede atribuir: el stock se lleva
                // por explotacion, asi que el dato es opcional en el modelo.
                .groupBy { Clave(it.idFinca!!, it.idInsumo, YearMonth.from(it.fecha)) }
                .map { (clave, delGrupo) ->
                    val insumo = insumosPorId[clave.idInsumo]
                    ConsumoInsumo(
                        idFinca = clave.idFinca,
                        nombreFinca = fincasPorId[clave.idFinca]?.nombre ?: "Finca eliminada",
                        idInsumo = clave.idInsumo,
                        nombreInsumo = insumo?.nombre ?: "Insumo eliminado",
                        unidad = insumo?.unidadMedida ?: "u",
                        mes = clave.mes,
                        cantidad = delGrupo.sumOf { it.cantidad },
                        costo = delGrupo.sumOf { movimiento ->
                            valorDeSalida(
                                idInsumo = movimiento.idInsumo,
                                cantidad = movimiento.cantidad,
                                movimientos = listOf(movimiento),
                                referencia = referencia
                            ) ?: 0.0
                        }
                    )
                }
                // El mes mas reciente primero, y dentro del mes lo mas caro:
                // es el orden en que se revisa un gasto que subio.
                .sortedWith(
                    compareByDescending<ConsumoInsumo> { it.mes }.thenByDescending { it.costo }
                )
        }

    private data class Clave(val idFinca: String, val idInsumo: String, val mes: YearMonth)
}
