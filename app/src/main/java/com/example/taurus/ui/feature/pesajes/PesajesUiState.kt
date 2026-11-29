package com.example.taurus.ui.feature.pesajes

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.usecase.pesaje.PesajeConAnimal

data class PesajesUiState(
    val cargando: Boolean = true,
    val pesajes: List<PesajeConAnimal> = emptyList(),
    val animalesDisponibles: List<Animal> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
)
