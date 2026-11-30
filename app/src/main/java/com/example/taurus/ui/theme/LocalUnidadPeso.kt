package com.example.taurus.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.example.taurus.domain.model.UnidadPeso

/**
 * Unidad en que esta app muestra los pesos: kilogramos o arrobas.
 *
 * Va por `CompositionLocal` y no por el `UiState` de cada pantalla porque lo
 * necesitan **veintiuna** presentaciones repartidas en nueve pantallas, y
 * ninguna lo necesita para decidir nada: solo para escribir el numero. Pasarlo
 * por veintiun parametros seria ruido en todas las firmas para un dato que es
 * ambiental, igual que el tema o el idioma.
 *
 * No es `staticCompositionLocalOf` a proposito: su valor **cambia** cuando se
 * elige otra unidad en configuracion, y la version estatica no recompone a
 * quien lo lee.
 *
 * Los pesos se siguen guardando en kilogramos. Esto es presentacion.
 */
val LocalUnidadPeso = compositionLocalOf { UnidadPeso.KILOGRAMO }
