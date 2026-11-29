package com.example.taurus.ui.feature.insumos

import com.example.taurus.domain.usecase.inventario.InsumoConStock

/** Las dos familias de insumo que maneja la finca. */
enum class FamiliaInsumo(val titulo: String) {
    SANIDAD("Sanidad"),
    ALIMENTACION("Alimentación")
}

data class InsumosUiState(
    val cargando: Boolean = true,
    val insumos: List<InsumoConStock> = emptyList(),
    val familia: FamiliaInsumo = FamiliaInsumo.SANIDAD,
    val mensaje: String? = null,
    val error: String? = null
) {
    val sanidad: List<InsumoConStock> get() = insumos.filter { it.esSanidad }
    val alimentacion: List<InsumoConStock> get() = insumos.filterNot { it.esSanidad }

    /** Lo que se muestra en la pestana abierta. */
    val visibles: List<InsumoConStock>
        get() = when (familia) {
            FamiliaInsumo.SANIDAD -> sanidad
            FamiliaInsumo.ALIMENTACION -> alimentacion
        }

    /** Cuantos insumos estan en o por debajo de su minimo de reposicion. */
    val bajoMinimo: Int get() = insumos.count { it.bajoMinimo }
}
