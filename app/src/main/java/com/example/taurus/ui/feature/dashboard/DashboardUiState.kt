package com.example.taurus.ui.feature.dashboard

import com.example.taurus.domain.model.ResumenFinca
import com.example.taurus.domain.model.ResumenPotrero

/**
 * Estado que la pantalla de resumen necesita para dibujarse.
 * Inmutable: el ViewModel emite copias nuevas.
 */
data class DashboardUiState(
    val cargando: Boolean = true,
    val resumen: ResumenFinca = ResumenFinca.VACIO,
    val potreros: List<ResumenPotrero> = emptyList(),
    val error: String? = null
) {
    /** Potreros con animales dentro: los vacios no se listan en el tablero. */
    val potrerosConAnimales: List<ResumenPotrero>
        get() = potreros.filter { it.totalAnimales > 0 }
}
