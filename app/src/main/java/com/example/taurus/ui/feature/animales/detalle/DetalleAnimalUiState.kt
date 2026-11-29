package com.example.taurus.ui.feature.animales.detalle

import com.example.taurus.domain.usecase.animal.DetalleAnimal

data class DetalleAnimalUiState(
    val cargando: Boolean = true,
    val detalle: DetalleAnimal? = null,
    val mensaje: String? = null,
    val error: String? = null
) {
    val noEncontrado: Boolean get() = !cargando && detalle == null && error == null
}
