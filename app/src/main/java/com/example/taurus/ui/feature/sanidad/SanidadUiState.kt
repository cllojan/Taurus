package com.example.taurus.ui.feature.sanidad

import com.example.taurus.domain.usecase.sanidad.TratamientoDetallado
import java.time.LocalDate

data class SanidadUiState(
    val cargando: Boolean = true,
    val tratamientos: List<TratamientoDetallado> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
) {
    /**
     * Tratamientos cuyo periodo de retiro en carne sigue vigente: esos animales
     * no pueden ir a faena todavia.
     */
    fun enRetiro(hoy: LocalDate = LocalDate.now()): List<TratamientoDetallado> =
        tratamientos.filter { it.enRetiro(hoy) }
}
