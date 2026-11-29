package com.example.taurus.ui.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.dashboard.ObtenerResumenFincaUseCase
import com.example.taurus.domain.usecase.potrero.ObtenerResumenPotrerosUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Expone los indicadores de la explotacion a la pantalla de resumen.
 * No conoce Compose ni Android: solo transforma flujos de dominio en estado de UI.
 */
class DashboardViewModel(
    obtenerResumenFinca: ObtenerResumenFincaUseCase,
    obtenerResumenPotreros: ObtenerResumenPotrerosUseCase
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> =
        combine(
            obtenerResumenFinca(),
            obtenerResumenPotreros()
        ) { resumen, potreros ->
            DashboardUiState(cargando = false, resumen = resumen, potreros = potreros)
        }
            .catch { e ->
                emit(DashboardUiState(cargando = false, error = e.message ?: "Error al cargar el resumen"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DashboardUiState()
            )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DashboardViewModel(
                    obtenerResumenFinca = container.obtenerResumenFinca,
                    obtenerResumenPotreros = container.obtenerResumenPotreros
                )
            }
        }
    }
}
