package com.example.taurus.ui.feature.insumos.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.TipoInsumo
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.usecase.inventario.AltaInsumoUseCase
import com.example.taurus.domain.usecase.inventario.DatosAltaInsumo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FormularioInsumo(
    val nombre: String = "",
    val idTipoInsumo: String? = null,
    val unidadMedida: String = "",
    val principioActivo: String = "",
    val stockMinimo: String = "",
    val diasRetiro: String = "",
    val existenciaInicial: String = "",
    val costoUnitario: String = ""
)

data class NuevoInsumoUiState(
    val formulario: FormularioInsumo = FormularioInsumo(),
    val tipos: List<TipoInsumo> = emptyList(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val puedeGuardar: Boolean
        get() = formulario.nombre.isNotBlank() &&
            formulario.unidadMedida.isNotBlank() &&
            !guardando
}

/** Alta de insumo de almacen, con su existencia inicial si ya hay en bodega. */
class NuevoInsumoViewModel(
    private val altaInsumo: AltaInsumoUseCase,
    catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioInsumo())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NuevoInsumoUiState> =
        combine(
            formulario,
            catalogoRepository.observarTiposInsumo(),
            guardando,
            combine(guardado, mensaje) { listo, aviso -> listo to aviso }
        ) { datos, tipos, enCurso, (listo, aviso) ->
            NuevoInsumoUiState(
                formulario = datos,
                tipos = tipos.filter { it.activo },
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevoInsumoUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioInsumo) {
        formulario.value = nuevo
    }

    fun guardar() {
        if (guardando.value) return
        val datos = formulario.value

        viewModelScope.launch {
            guardando.value = true
            val resultado = altaInsumo(
                DatosAltaInsumo(
                    nombre = datos.nombre,
                    unidadMedida = datos.unidadMedida,
                    idTipoInsumo = datos.idTipoInsumo,
                    principioActivo = datos.principioActivo,
                    stockMinimo = datos.stockMinimo.replace(',', '.').toDoubleOrNull(),
                    diasRetiroCarne = datos.diasRetiro.toIntOrNull(),
                    existenciaInicial = datos.existenciaInicial.replace(',', '.').toDoubleOrNull(),
                    costoUnitario = datos.costoUnitario.replace(',', '.').toDoubleOrNull()
                )
            )
            guardando.value = false
            when (resultado) {
                is Resultado.Exito -> {
                    mensaje.value = datos.nombre + " agregado al almacén"
                    guardado.value = true
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NuevoInsumoViewModel(
                    altaInsumo = container.altaInsumo,
                    catalogoRepository = container.catalogoRepository
                )
            }
        }
    }
}
