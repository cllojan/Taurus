package com.example.taurus.ui.feature.potreros

import com.example.taurus.domain.model.ResumenPotrero

data class PotrerosUiState(
    val cargando: Boolean = true,
    val potreros: List<ResumenPotrero> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
)
