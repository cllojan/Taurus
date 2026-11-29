package com.example.taurus.domain.model

/**
 * Indicadores globales de la explotacion que alimentan el tablero principal.
 *
 * @param animalesEnRetiro animales con un [Tratamiento] cuyo periodo de retiro
 *   en carne aun no ha terminado: no pueden destinarse a faena.
 * @param insumosBajoMinimo insumos cuyo stock calculado quedo por debajo de su
 *   stock minimo.
 */
data class ResumenFinca(
    val totalAnimalesActivos: Int,
    val potrerosOcupados: Int,
    val pesoTotalKg: Double,
    val pesoPromedioKg: Double,
    val gdpPromedioKgDia: Double,
    val animalesListosParaVenta: Int,
    val costoSuministrosMes: Double,
    val animalesEnRetiro: Int,
    val insumosBajoMinimo: Int
) {
    companion object {
        val VACIO = ResumenFinca(
            totalAnimalesActivos = 0,
            potrerosOcupados = 0,
            pesoTotalKg = 0.0,
            pesoPromedioKg = 0.0,
            gdpPromedioKgDia = 0.0,
            animalesListosParaVenta = 0,
            costoSuministrosMes = 0.0,
            animalesEnRetiro = 0,
            insumosBajoMinimo = 0
        )
    }
}
