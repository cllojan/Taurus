package com.example.taurus.ui.feature.alimentacion.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.usecase.alimentacion.RegistrarSuministroUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FormularioSuministro(
    val idInsumo: String? = null,
    val idPotrero: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val cantidad: String = "",
    val observaciones: String = ""
)

data class NuevoSuministroUiState(
    val formulario: FormularioSuministro = FormularioSuministro(),
    val insumos: List<Insumo> = emptyList(),
    val potreros: List<Potrero> = emptyList(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val insumo: Insumo? get() = insumos.firstOrNull { it.id == formulario.idInsumo }
    val unidad: String get() = insumo?.unidadMedida ?: "unidades"

    val puedeGuardar: Boolean
        get() = formulario.idInsumo != null &&
            formulario.idPotrero != null &&
            (formulario.cantidad.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0.0 &&
            !guardando
}

/**
 * Registro de una entrega de alimento a un potrero.
 *
 * El suministro se anota por potrero y no por animal porque el alimento se
 * reparte al grupo; el reparto del costo entre los animales presentes lo hace
 * despues el calculo de costos.
 */
class NuevoSuministroViewModel(
    private val registrarSuministro: RegistrarSuministroUseCase,
    inventarioRepository: InventarioRepository,
    explotacionRepository: ExplotacionRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioSuministro())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NuevoSuministroUiState> =
        combine(
            formulario,
            inventarioRepository.observarInsumos(),
            explotacionRepository.observarPotreros(),
            guardando,
            combine(guardado, mensaje) { listo, aviso -> listo to aviso }
        ) { datos, insumos, potreros, enCurso, (listo, aviso) ->
            NuevoSuministroUiState(
                formulario = datos,
                insumos = insumos.filter { it.activo },
                potreros = potreros.filter { it.activo },
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevoSuministroUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioSuministro) {
        formulario.value = nuevo
    }

    fun guardar() {
        val datos = formulario.value
        val idInsumo = datos.idInsumo ?: return
        val idPotrero = datos.idPotrero ?: return
        val cantidad = datos.cantidad.replace(',', '.').toDoubleOrNull() ?: return
        if (guardando.value) return

        viewModelScope.launch {
            guardando.value = true
            val resultado = registrarSuministro(
                Suministro(
                    idPotrero = idPotrero,
                    idInsumo = idInsumo,
                    fecha = datos.fecha,
                    cantidad = cantidad,
                    observaciones = datos.observaciones.trim().takeIf { it.isNotBlank() }
                )
            )
            guardando.value = false
            when (resultado) {
                is Resultado.Exito -> {
                    // El aviso de stock insuficiente no invalida la entrega.
                    mensaje.value = resultado.dato.aviso ?: "Suministro registrado"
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
                NuevoSuministroViewModel(
                    registrarSuministro = container.registrarSuministro,
                    inventarioRepository = container.inventarioRepository,
                    explotacionRepository = container.explotacionRepository
                )
            }
        }
    }
}
