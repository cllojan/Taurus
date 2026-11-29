package com.example.taurus.ui.feature.sanidad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.usecase.sanidad.ObtenerTratamientosUseCase
import com.example.taurus.domain.usecase.sanidad.RegistrarTratamientoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SanidadViewModel(
    obtenerTratamientos: ObtenerTratamientosUseCase,
    private val registrarTratamiento: RegistrarTratamientoUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SanidadUiState> =
        combine(obtenerTratamientos(), mensaje) { tratamientos, aviso ->
            SanidadUiState(cargando = false, tratamientos = tratamientos, mensaje = aviso)
        }
            .catch { e ->
                emit(SanidadUiState(cargando = false, error = e.message ?: "Error al cargar sanidad"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SanidadUiState()
            )

    fun registrar(tratamiento: Tratamiento, detalles: List<TratamientoDetalle>) {
        viewModelScope.launch {
            mensaje.value = when (val resultado = registrarTratamiento(tratamiento, detalles)) {
                is Resultado.Exito -> "Tratamiento registrado"
                is Resultado.Error -> resultado.mensaje
            }
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SanidadViewModel(
                    obtenerTratamientos = container.obtenerTratamientos,
                    registrarTratamiento = container.registrarTratamiento
                )
            }
        }
    }
}
