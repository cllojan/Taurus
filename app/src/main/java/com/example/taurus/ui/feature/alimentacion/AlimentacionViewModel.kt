package com.example.taurus.ui.feature.alimentacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.usecase.alimentacion.ObtenerSuministrosUseCase
import com.example.taurus.domain.usecase.alimentacion.RegistrarSuministroUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Alimentacion: entregas de insumo a los potreros.
 *
 * El aviso de stock insuficiente llega como parte del exito, no como error: la
 * entrega queda registrada y el mensaje solo pide revisar el inventario.
 */
class AlimentacionViewModel(
    obtenerSuministros: ObtenerSuministrosUseCase,
    explotacionRepository: ExplotacionRepository,
    inventarioRepository: InventarioRepository,
    private val registrarSuministro: RegistrarSuministroUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AlimentacionUiState> =
        combine(
            obtenerSuministros(),
            explotacionRepository.observarPotreros(),
            inventarioRepository.observarInsumos(),
            mensaje
        ) { suministros, potreros, insumos, aviso ->
            AlimentacionUiState(
                cargando = false,
                suministros = suministros,
                potrerosDisponibles = potreros.filter { it.activo },
                insumosDisponibles = insumos.filter { it.activo },
                mensaje = aviso
            )
        }
            .catch { e ->
                emit(
                    AlimentacionUiState(
                        cargando = false,
                        error = e.message ?: "Error al cargar la alimentacion"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AlimentacionUiState()
            )

    fun registrar(suministro: Suministro) {
        viewModelScope.launch {
            mensaje.value = when (val resultado = registrarSuministro(suministro)) {
                is Resultado.Exito -> resultado.dato.aviso ?: "Suministro registrado"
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
                AlimentacionViewModel(
                    obtenerSuministros = container.obtenerSuministros,
                    explotacionRepository = container.explotacionRepository,
                    inventarioRepository = container.inventarioRepository,
                    registrarSuministro = container.registrarSuministro
                )
            }
        }
    }
}
