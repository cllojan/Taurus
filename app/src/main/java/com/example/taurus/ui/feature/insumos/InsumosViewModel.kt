package com.example.taurus.ui.feature.insumos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.inventario.ObtenerInsumosConStockUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Insumos: existencias del almacen frente a su minimo de reposicion.
 *
 * La pestana abierta es estado de pantalla, no del dominio, asi que vive aqui
 * y no en el caso de uso: al volver de otra seccion se conserva.
 */
class InsumosViewModel(
    obtenerInsumosConStock: ObtenerInsumosConStockUseCase
) : ViewModel() {

    private val familia = MutableStateFlow(FamiliaInsumo.SANIDAD)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<InsumosUiState> =
        combine(obtenerInsumosConStock(), familia, mensaje) { insumos, pestana, aviso ->
            InsumosUiState(
                cargando = false,
                insumos = insumos,
                familia = pestana,
                mensaje = aviso
            )
        }
            .catch { e ->
                emit(
                    InsumosUiState(
                        cargando = false,
                        error = e.message ?: "Error al cargar los insumos"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = InsumosUiState()
            )

    fun onFamiliaCambiada(nueva: FamiliaInsumo) {
        familia.value = nueva
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                InsumosViewModel(obtenerInsumosConStock = container.obtenerInsumosConStock)
            }
        }
    }
}
