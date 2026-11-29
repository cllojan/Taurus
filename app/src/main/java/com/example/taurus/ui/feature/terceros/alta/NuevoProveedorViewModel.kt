package com.example.taurus.ui.feature.terceros.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.tercero.DatosTercero
import com.example.taurus.domain.usecase.tercero.GuardarProveedorUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lo que se teclea en el formulario de proveedor. */
data class FormularioTercero(
    val nombre: String = "",
    val ruc: String = "",
    val tipo: String = "",
    val telefono: String = "",
    val ubicacion: String = ""
)

data class NuevoProveedorUiState(
    val formulario: FormularioTercero = FormularioTercero(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val puedeGuardar: Boolean get() = formulario.nombre.isNotBlank() && !guardando
}

/**
 * Alta de un proveedor: a quien se le compran los animales y los insumos.
 *
 * Hasta ahora `proveedor` era una de las dos tablas del modelo sin ninguna
 * pantalla, asi que el unico proveedor posible era el del sembrado de
 * demostracion y una compra real no se podia atribuir a nadie.
 */
class NuevoProveedorViewModel(
    private val guardarProveedor: GuardarProveedorUseCase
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
            _uiState.value = when (val resultado = guardarProveedor(datos)) {
                is Resultado.Exito -> estado.copy(
                    guardando = false,
                    guardado = true,
                    mensaje = "Proveedor ${estado.formulario.nombre} guardado"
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
            initializer {
                NuevoProveedorViewModel(guardarProveedor = container.guardarProveedor)
            }
        }
    }
}
