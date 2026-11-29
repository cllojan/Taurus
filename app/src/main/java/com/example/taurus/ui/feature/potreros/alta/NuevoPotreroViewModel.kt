package com.example.taurus.ui.feature.potreros.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.usecase.potrero.GuardarPotreroUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FormularioPotrero(
    val idFinca: String? = null,
    val nombre: String = "",
    val areaHa: String = "",
    val tipoPasto: String = "",
    val capacidad: String = ""
)

data class NuevoPotreroUiState(
    val formulario: FormularioPotrero = FormularioPotrero(),
    val fincas: List<Finca> = emptyList(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val puedeGuardar: Boolean
        get() = formulario.nombre.isNotBlank() && formulario.idFinca != null && !guardando
}

/** Alta de potrero: la division de finca donde pastan los animales. */
class NuevoPotreroViewModel(
    private val guardarPotrero: GuardarPotreroUseCase,
    explotacionRepository: ExplotacionRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioPotrero())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NuevoPotreroUiState> =
        combine(
            formulario,
            explotacionRepository.observarFincas(),
            guardando,
            combine(guardado, mensaje) { listo, aviso -> listo to aviso }
        ) { datos, fincas, enCurso, (listo, aviso) ->
            val activas = fincas.filter { it.activa }
            NuevoPotreroUiState(
                // Con una sola finca no se pregunta: se elige sola.
                formulario = if (datos.idFinca == null && activas.size == 1) {
                    datos.copy(idFinca = activas.first().id)
                } else {
                    datos
                },
                fincas = activas,
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevoPotreroUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioPotrero) {
        formulario.value = nuevo
    }

    fun guardar() {
        val datos = uiState.value.formulario
        val idFinca = datos.idFinca ?: return
        if (guardando.value) return

        viewModelScope.launch {
            guardando.value = true
            val resultado = guardarPotrero(
                Potrero(
                    idFinca = idFinca,
                    nombre = datos.nombre,
                    areaHa = datos.areaHa.replace(',', '.').toDoubleOrNull(),
                    tipoPasto = datos.tipoPasto.trim().takeIf { it.isNotBlank() },
                    capacidadAnimales = datos.capacidad.toIntOrNull()
                )
            )
            guardando.value = false
            when (resultado) {
                is Resultado.Exito -> {
                    mensaje.value = "Potrero ${datos.nombre} creado"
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
                NuevoPotreroViewModel(
                    guardarPotrero = container.guardarPotrero,
                    explotacionRepository = container.explotacionRepository
                )
            }
        }
    }
}
