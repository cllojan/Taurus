package com.example.taurus.ui.feature.compras.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.compra.CompraConAnimales
import com.example.taurus.domain.usecase.compra.ObtenerComprasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ComprasUiState(
    val cargando: Boolean = true,
    val compras: List<CompraConAnimales> = emptyList(),
    val mensaje: String? = null,
    val error: String? = null
) {
    /** Lotes con fichas sin peso o sin precio: son los que hay que terminar. */
    val incompletas: List<CompraConAnimales> get() = compras.filter { it.incompleta }

    val hayPendientes: Boolean get() = incompletas.isNotEmpty()
}

/**
 * Historial de compras de animales.
 *
 * Existe sobre todo para poder **retomar un lote a medio capturar**. Las fichas
 * se guardan desde el paso 1, asi que salir a mitad de la captura no pierde
 * nada -- pero sin esta pantalla no habia forma de volver a ese lote, y el
 * "guardar incompleto" quedaba inalcanzable desde la interfaz.
 */
class ComprasViewModel(
    obtenerCompras: ObtenerComprasUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ComprasUiState> =
        combine(obtenerCompras(), mensaje) { compras, aviso ->
            ComprasUiState(cargando = false, compras = compras, mensaje = aviso)
        }
            .catch { e ->
                emit(
                    ComprasUiState(
                        cargando = false,
                        error = e.message ?: "Error al cargar las compras"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ComprasUiState()
            )

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { ComprasViewModel(obtenerCompras = container.obtenerCompras) }
        }
    }
}
