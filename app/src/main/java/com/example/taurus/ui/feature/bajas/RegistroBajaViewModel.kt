package com.example.taurus.ui.feature.bajas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.explotacion.ObtenerUnidadPesoUseCase
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.MotivoBaja
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.usecase.animal.RegistrarBajaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RegistroBajaUiState(
    /**
     * Unidad en que se teclea el peso. Lo guardado son kilogramos: si la finca
     * dice arrobas, lo escrito se convierte antes de guardar.
     */
    val unidad: UnidadPeso = UnidadPeso.KILOGRAMO,
    val cargando: Boolean = true,
    val animales: List<Animal> = emptyList(),
    val idAnimal: String? = null,
    val motivo: MotivoBaja = MotivoBaja.MUERTE,
    val fecha: LocalDate = LocalDate.now(),
    val causaProbable: String = "",
    val pesoEstimado: String = "",
    val observaciones: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val animalSeleccionado: Animal? get() = animales.firstOrNull { it.id == idAnimal }

    val puedeGuardar: Boolean get() = !guardando && idAnimal != null
}

/**
 * Baja de un animal: la salida del hato que no es una venta.
 *
 * Es una accion que no se puede deshacer -- el esquema permite una sola baja
 * por animal --, asi que la pantalla pide confirmacion con un boton
 * destructivo y no con el verde de guardar.
 */
class RegistroBajaViewModel(
    private val registrarBaja: RegistrarBajaUseCase,
    animalRepository: AnimalRepository,
    obtenerUnidadPeso: ObtenerUnidadPesoUseCase
) : ViewModel() {

    private val formulario = MutableStateFlow(Formulario())
    private val proceso = MutableStateFlow(Proceso())

    val uiState: StateFlow<RegistroBajaUiState> =
        combine(
            animalRepository.observarAnimales(),
            obtenerUnidadPeso(),
            formulario,
            proceso
        ) { animales, unidadPeso, form, pro ->
            RegistroBajaUiState(
                cargando = false,
                // Solo los que siguen en el hato pueden darse de baja.
                animales = animales.filter { it.sigueEnFinca },
                idAnimal = form.idAnimal,
                motivo = form.motivo,
                fecha = form.fecha,
                causaProbable = form.causaProbable,
                pesoEstimado = form.pesoEstimado,
                unidad = unidadPeso,
                observaciones = form.observaciones,
                guardando = pro.guardando,
                guardado = pro.guardado,
                mensaje = pro.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RegistroBajaUiState()
        )

    fun onAnimalSeleccionado(id: String) {
        formulario.value = formulario.value.copy(idAnimal = id)
    }

    fun onMotivoCambiado(motivo: MotivoBaja) {
        formulario.value = formulario.value.copy(motivo = motivo)
    }

    fun onCausaCambiada(texto: String) {
        formulario.value = formulario.value.copy(causaProbable = texto)
    }

    fun onPesoCambiado(texto: String) {
        formulario.value = formulario.value.copy(pesoEstimado = texto)
    }

    fun onObservacionesCambiadas(texto: String) {
        formulario.value = formulario.value.copy(observaciones = texto)
    }

    fun guardar() {
        val estado = uiState.value
        val idAnimal = estado.idAnimal ?: return
        if (!estado.puedeGuardar) return

        proceso.value = Proceso(guardando = true)
        viewModelScope.launch {
            val resultado = registrarBaja(
                idAnimal = idAnimal,
                motivo = estado.motivo,
                fecha = estado.fecha,
                causaProbable = estado.causaProbable,
                // Lo tecleado esta en la unidad de la finca; se guarda en kg.
                pesoEstimado = estado.unidad.texto(estado.pesoEstimado),
                observaciones = estado.observaciones
            )
            proceso.value = when (resultado) {
                is Resultado.Exito -> Proceso(
                    guardado = true,
                    mensaje = "${estado.animalSeleccionado?.etiquetaVisible} dado de baja"
                )

                is Resultado.Error -> Proceso(mensaje = resultado.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        proceso.value = proceso.value.copy(mensaje = null)
    }

    private data class Formulario(
        val idAnimal: String? = null,
        val motivo: MotivoBaja = MotivoBaja.MUERTE,
        val fecha: LocalDate = LocalDate.now(),
        val causaProbable: String = "",
        val pesoEstimado: String = "",
        val observaciones: String = ""
    )

    private data class Proceso(
        val guardando: Boolean = false,
        val guardado: Boolean = false,
        val mensaje: String? = null
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RegistroBajaViewModel(
                    registrarBaja = container.registrarBaja,
                    animalRepository = container.animalRepository,
                    obtenerUnidadPeso = container.obtenerUnidadPeso
                )
            }
        }
    }
}
