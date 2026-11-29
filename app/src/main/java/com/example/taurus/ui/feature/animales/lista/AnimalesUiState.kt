package com.example.taurus.ui.feature.animales.lista

import com.example.taurus.domain.model.AnimalConMetricas

data class AnimalesUiState(
    val cargando: Boolean = true,
    val animales: List<AnimalConMetricas> = emptyList(),
    val busqueda: String = "",
    /** Chip activo; null es "Todos". */
    val filtro: FiltroAnimales? = null,
    val mensaje: String? = null,
    val error: String? = null
)
