package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.MovimientoInventario

/*
 * Como se le pone precio a lo que sale de bodega.
 *
 * Esta en un archivo propio porque la regla la usan tres calculos distintos --
 * el costo de sanidad, el de alimentacion y el consumo por finca -- igual que
 * en el esquema se extrajo a la vista `v_costo_insumo_promedio`. Escrita tres
 * veces, divergiria en cuanto una cambiara.
 */

/**
 * Costo de referencia de cada insumo: el promedio de lo pagado por el en las
 * compras. Equivale a `v_costo_insumo_promedio`.
 *
 * Solo entran las lineas con costo conocido. Un insumo que nunca se compro con
 * precio no aparece en el mapa, y eso es deliberado: la ausencia se propaga
 * hasta [CostosDelHato.insumosSinPrecio][com.example.taurus.domain.model.CostosDelHato.insumosSinPrecio]
 * para que la pantalla pueda decir que el costo sale por lo bajo, en vez de
 * fingir un cero.
 */
internal fun promedioPorInsumo(detalles: List<CompraInsumoDetalle>): Map<String, Double> =
    detalles
        .mapNotNull { detalle -> detalle.costoUnitario?.let { detalle.idInsumo to it } }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, costos) -> costos.average() }

/**
 * Valor de una salida de almacen.
 *
 * Primero el costo que quedo **congelado en el movimiento de inventario** el
 * dia de la operacion, y solo si falta, el promedio de las compras.
 *
 * El orden importa y no es el que tenia el esquema. Valorar siempre al promedio
 * hace que comprar mas caro hoy encarezca retroactivamente todo lo que se gasto
 * el ano pasado: el margen de un animal vendido en marzo cambiaria en
 * noviembre, sin que nada de marzo hubiera cambiado. El movimiento, en cambio,
 * guarda lo que costaba ese frasco cuando se abrio.
 *
 * Devuelve null -- y no cero -- cuando no hay con que valorar, para que quien
 * llama pueda contar el insumo como dato faltante.
 */
internal fun valorDeSalida(
    idInsumo: String,
    cantidad: Double?,
    movimientos: List<MovimientoInventario>,
    referencia: Map<String, Double>
): Double? {
    val congelado = movimientos.filterNot { it.anulado }.mapNotNull { it.valor }
    if (congelado.isNotEmpty()) return congelado.sum()

    val promedio = referencia[idInsumo] ?: return null
    return (cantidad ?: 0.0) * promedio
}
