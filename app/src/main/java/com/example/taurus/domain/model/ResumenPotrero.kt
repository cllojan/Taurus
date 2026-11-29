package com.example.taurus.domain.model

/**
 * Indicadores agregados de un [Potrero], calculados sobre los animales con
 * [Estancia] abierta en el.
 *
 * Sustituye al antiguo resumen por lote: en el modelo relacional la agrupacion
 * de animales no es una entidad propia, sino el potrero en que estan.
 */
data class ResumenPotrero(
    val potrero: Potrero,
    val finca: Finca?,
    val totalAnimales: Int,
    val pesoPromedioKg: Double,
    val gdpPromedioKgDia: Double,
    val kgGanadosTotal: Double,
    val cantidadSuministrada: Double,
    val costoSuministros: Double
) {
    /** Costo de alimento por kilo ganado. Null mientras no haya ganancia medible. */
    val costoPorKgGanado: Double?
        get() = if (kgGanadosTotal > 0.0) costoSuministros / kgGanadosTotal else null

    /** Cabezas por hectarea. Null si el potrero no tiene area registrada. */
    val cargaAnimalPorHa: Double?
        get() = potrero.cargaAnimalPorHa(totalAnimales)

    /** Animales por encima de la capacidad declarada del potrero. */
    val sobrecupo: Int
        get() = potrero.capacidadAnimales?.let { (totalAnimales - it).coerceAtLeast(0) } ?: 0
}
