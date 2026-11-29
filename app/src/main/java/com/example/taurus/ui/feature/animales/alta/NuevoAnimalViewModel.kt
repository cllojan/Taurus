package com.example.taurus.ui.feature.animales.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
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
    val pesoMeta: String = "",
    val precio: String = ""
)

data class NuevoAnimalUiState(
    val formulario: FormularioAnimal = FormularioAnimal(),
    val razas: List<Raza> = emptyList(),
    val potreros: List<Potrero> = emptyList(),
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
    explotacionRepository: ExplotacionRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioAnimal())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NuevoAnimalUiState> =
        combine(
            formulario,
            catalogoRepository.observarRazas(),
            explotacionRepository.observarPotreros(),
            guardando,
            combine(guardado, mensaje) { listo, aviso -> listo to aviso }
        ) { datos, razas, potreros, enCurso, (listo, aviso) ->
            NuevoAnimalUiState(
                formulario = datos,
                razas = razas.filter { it.activo },
                potreros = potreros.filter { it.activo },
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
            val resultado = altaAnimal(
                DatosAltaAnimal(
                    codigoInterno = datos.codigoInterno,
                    arete = datos.arete,
                    apodo = datos.apodo,
                    sexo = datos.sexo,
                    idRaza = datos.idRaza,
                    origen = datos.origen,
                    fechaIngreso = datos.fechaIngreso,
                    pesoIngresoKg = datos.peso.replace(',', '.').toDoubleOrNull(),
                    pesoMetaKg = datos.pesoMeta.replace(',', '.').toDoubleOrNull(),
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
                    explotacionRepository = container.explotacionRepository
                )
            }
        }
    }
}
