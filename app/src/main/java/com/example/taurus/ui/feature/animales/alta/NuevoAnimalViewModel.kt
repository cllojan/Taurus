package com.example.taurus.ui.feature.animales.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.explotacion.ObtenerUnidadPesoUseCase
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.PotreroConFinca
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.usecase.potrero.ObtenerPotrerosUseCase
import com.example.taurus.domain.usecase.animal.AltaAnimalUseCase
import com.example.taurus.domain.usecase.animal.DatosAltaAnimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Lo que el usuario lleva escrito en el formulario. */
data class FormularioAnimal(
    val codigoInterno: String = "",
    val arete: String = "",
    val apodo: String = "",
    val sexo: Sexo = Sexo.MACHO,
    val origen: OrigenAnimal = OrigenAnimal.COMPRADO,
    val idRaza: String? = null,
    val idPotrero: String? = null,
    val fechaIngreso: LocalDate = LocalDate.now(),
    val peso: String = "",
    /** Peso al que se piensa vender: de el sale "listo para venta". */
    val precio: String = ""
)

data class NuevoAnimalUiState(
    val formulario: FormularioAnimal = FormularioAnimal(),
    val razas: List<Raza> = emptyList(),
    val potreros: List<PotreroConFinca> = emptyList(),
    /**
     * Unidad en que se teclea el peso. Lo guardado son kilogramos: si la finca
     * dice arrobas, lo escrito se convierte antes de guardar.
     */
    val unidad: UnidadPeso = UnidadPeso.KILOGRAMO,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    /**
     * El codigo ya no es obligatorio: si se deja vacio lo emite
     * [com.example.taurus.domain.usecase.compra.GenerarCodigoAnimalUseCase]
     * siguiendo la numeracion. Antes habia que inventarlo en el corral.
     */
    val puedeGuardar: Boolean
        get() = !guardando
}

/**
 * Alta de animal.
 *
 * El formulario vive aqui y no en la pantalla para que un giro del telefono en
 * mitad de la captura no borre lo escrito.
 */
class NuevoAnimalViewModel(
    private val altaAnimal: AltaAnimalUseCase,
    catalogoRepository: CatalogoRepository,
    obtenerPotreros: ObtenerPotrerosUseCase,
    obtenerUnidadPeso: ObtenerUnidadPesoUseCase
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioAnimal())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NuevoAnimalUiState> =
        combine(
            formulario,
            catalogoRepository.observarRazas(),
            obtenerPotreros(),
            guardando,
            // El quinto hueco de `combine` lleva tres cosas: no quedan mas.
            combine(guardado, mensaje, obtenerUnidadPeso()) { listo, aviso, unidadPeso ->
                Triple(listo, aviso, unidadPeso)
            }
        ) { datos, razas, potreros, enCurso, (listo, aviso, unidadPeso) ->
            NuevoAnimalUiState(
                formulario = datos,
                razas = razas.filter { it.activo },
                potreros = potreros.filter { it.activo },
                unidad = unidadPeso,
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevoAnimalUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioAnimal) {
        formulario.value = nuevo
    }

    fun guardar() {
        if (guardando.value) return
        viewModelScope.launch {
            guardando.value = true
            val datos = formulario.value
            // La unidad vive en el estado, no en el formulario: es de la
            // explotacion y no algo que se teclee en esta pantalla.
            val unidad = uiState.value.unidad
            val resultado = altaAnimal(
                DatosAltaAnimal(
                    codigoInterno = datos.codigoInterno,
                    arete = datos.arete,
                    apodo = datos.apodo,
                    sexo = datos.sexo,
                    idRaza = datos.idRaza,
                    origen = datos.origen,
                    fechaIngreso = datos.fechaIngreso,
                    // Lo tecleado esta en la unidad de la finca; se guarda en kg.
                    pesoIngresoKg = unidad.texto(datos.peso),
                    idPotrero = datos.idPotrero,
                    precioCompra = datos.precio.replace(',', '.').toDoubleOrNull()
                )
            )
            guardando.value = false
            when (resultado) {
                is Resultado.Exito -> {
                    mensaje.value = "Animal ${datos.codigoInterno} registrado"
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
                NuevoAnimalViewModel(
                    altaAnimal = container.altaAnimal,
                    catalogoRepository = container.catalogoRepository,
                    obtenerPotreros = container.obtenerPotreros,
                    obtenerUnidadPeso = container.obtenerUnidadPeso
                )
            }
        }
    }
}
