package com.example.taurus.ui.feature.animales.detalle

import com.example.taurus.domain.model.RentabilidadAnimal
import com.example.taurus.domain.usecase.animal.DetalleAnimal

data class DetalleAnimalUiState(
    val cargando: Boolean = true,
    val detalle: DetalleAnimal? = null,
    /**
     * Lo que lleva costado el animal y a que precio hay que venderlo.
     *
     * Null mientras no se resuelva el calculo: la ficha se muestra igual, que
     * es lo que importa en el corral, y el bloque de plata aparece cuando esta.
     */
    val rentabilidad: RentabilidadAnimal? = null,
    val mensaje: String? = null,
    val error: String? = null
) {
    val noEncontrado: Boolean get() = !cargando && detalle == null && error == null
}
