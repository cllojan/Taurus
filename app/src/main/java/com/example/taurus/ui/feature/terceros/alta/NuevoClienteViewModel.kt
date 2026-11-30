package com.example.taurus.ui.feature.terceros.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.tercero.DatosTercero
import com.example.taurus.domain.usecase.tercero.GuardarClienteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Alta de un cliente: a quien se le venden los animales.
 *
 * Comparte el formulario con el proveedor porque en el esquema son la misma
 * forma -- `cliente` y `proveedor` tienen las mismas columnas -- y lo unico que
 * cambia es de que lado del negocio esta.
 *
 * En `tipo` cabe la distincion que importa: casi siempre es un **comerciante**,
 * y rara vez se vende directo al **camal**.
 */
class NuevoClienteViewModel(
    private val guardarCliente: GuardarClienteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevoProveedorUiState())
    val uiState: StateFlow<NuevoProveedorUiState> = _uiState.asStateFlow()

    fun onFormularioCambiado(formulario: FormularioTercero) {
        _uiState.value = _uiState.value.copy(formulario = formulario)
    }

    fun guardar() {
        val estado = _uiState.value
        if (!estado.puedeGuardar) return

        _uiState.value = estado.copy(guardando = true)
        viewModelScope.launch {
            val datos = with(estado.formulario) {
                DatosTercero(
                    nombre = nombre,
                    ruc = ruc,
                    tipo = tipo,
                    telefono = telefono,
                    ubicacion = ubicacion
                )
            }
            _uiState.value = when (val resultado = guardarCliente(datos)) {
                is Resultado.Exito -> estado.copy(
                    guardando = false,
                    guardado = true,
                    mensaje = "Cliente ${estado.formulario.nombre} guardado"
                )

                is Resultado.Error -> estado.copy(guardando = false, mensaje = resultado.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        _uiState.value = _uiState.value.copy(mensaje = null)
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { NuevoClienteViewModel(guardarCliente = container.guardarCliente) }
        }
    }
}
