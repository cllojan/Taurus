package com.example.taurus.ui.feature.alimentacion

import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.usecase.alimentacion.SuministroDetallado

data class AlimentacionUiState(
    val cargando: Boolean = true,
    val suministros: List<SuministroDetallado> = emptyList(),
    val potrerosDisponibles: List<Potrero> = emptyList(),
    val insumosDisponibles: List<Insumo> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
) {
    val costoTotal: Double get() = suministros.sumOf { it.costo }
}
