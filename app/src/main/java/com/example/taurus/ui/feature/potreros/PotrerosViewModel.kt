package com.example.taurus.ui.feature.potreros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Potrero
import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.usecase.potrero.GuardarPotreroUseCase
import com.example.taurus.domain.usecase.potrero.ObtenerResumenPotrerosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PotrerosViewModel(
    obtenerResumenPotreros: ObtenerResumenPotrerosUseCase,
    private val guardarPotrero: GuardarPotreroUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PotrerosUiState> =
        combine(obtenerResumenPotreros(), mensaje) { potreros, aviso ->
            PotrerosUiState(cargando = false, potreros = potreros, mensaje = aviso)
        }
            .catch { e ->
                emit(PotrerosUiState(cargando = false, error = e.message ?: "Error al cargar potreros"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = PotrerosUiState()
            )

    /**
     * Pasa por [GuardarPotreroUseCase] y no por el repositorio.
     *
     * Antes escribia directo, asi que editar un potrero desde la lista se
     * salteaba las cuatro validaciones del caso de uso -- entre ellas el nombre
     * repetido dentro de la misma finca, que entonces llegaba al usuario como
     * el texto crudo de una restriccion de SQLite. La pantalla de alta si usaba
     * el caso de uso: habia dos caminos para la misma escritura y solo uno
     * validaba.
     */
    fun guardar(potrero: Potrero) {
        viewModelScope.launch {
            mensaje.value = when (val resultado = guardarPotrero(potrero)) {
                is Resultado.Exito -> "Potrero guardado"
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
                PotrerosViewModel(
                    obtenerResumenPotreros = container.obtenerResumenPotreros,
                    guardarPotrero = container.guardarPotrero
                )
            }
        }
    }
}
