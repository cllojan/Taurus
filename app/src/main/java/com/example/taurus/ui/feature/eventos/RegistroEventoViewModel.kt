package com.example.taurus.ui.feature.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.TipoEvento
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.usecase.animal.RegistrarEventoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RegistroEventoUiState(
    val cargando: Boolean = true,
    val animales: List<Animal> = emptyList(),
    val tipos: List<TipoEvento> = emptyList(),
    val idAnimal: String? = null,
    val idTipoEvento: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val observaciones: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val animalSeleccionado: Animal? get() = animales.firstOrNull { it.id == idAnimal }

    val puedeGuardar: Boolean get() = !guardando && idAnimal != null && idTipoEvento != null
}

/**
 * Registro de un evento de manejo: la bitacora libre del animal.
 *
 * Aqui va lo que no es un pesaje ni un tratamiento -- marcaje, revision,
 * cambio de arete, paso a engorde --, tipificado por el catalogo
 * `tipo_evento`. Es el registro que meses despues explica por que un animal
 * hizo lo que hizo, y era la ultima tabla del modelo a la que la app no
 * llegaba.
 */
class RegistroEventoViewModel(
    private val registrarEvento: RegistrarEventoUseCase,
    animalRepository: AnimalRepository,
    catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(Formulario())
    private val proceso = MutableStateFlow(Proceso())

    val uiState: StateFlow<RegistroEventoUiState> =
        combine(
            animalRepository.observarAnimales(),
            catalogoRepository.observarTiposEvento(),
            formulario,
            proceso
        ) { animales, tipos, form, pro ->
            RegistroEventoUiState(
                cargando = false,
                animales = animales.filter { it.sigueEnFinca },
                tipos = tipos,
                idAnimal = form.idAnimal,
                idTipoEvento = form.idTipoEvento,
                fecha = form.fecha,
                observaciones = form.observaciones,
                guardando = pro.guardando,
                guardado = pro.guardado,
                mensaje = pro.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RegistroEventoUiState()
        )

    fun onAnimalSeleccionado(id: String) {
        formulario.value = formulario.value.copy(idAnimal = id)
    }

    fun onTipoCambiado(id: String) {
        formulario.value = formulario.value.copy(idTipoEvento = id)
    }

    fun onObservacionesCambiadas(texto: String) {
        formulario.value = formulario.value.copy(observaciones = texto)
    }

    fun guardar() {
        val estado = uiState.value
        val idAnimal = estado.idAnimal ?: return
        val idTipo = estado.idTipoEvento ?: return
        if (!estado.puedeGuardar) return

        proceso.value = Proceso(guardando = true)
        viewModelScope.launch {
            val resultado = registrarEvento(
                idAnimal = idAnimal,
                idTipoEvento = idTipo,
                fecha = estado.fecha,
                observaciones = estado.observaciones
            )
            proceso.value = when (resultado) {
                is Resultado.Exito -> Proceso(guardado = true, mensaje = "Evento registrado")
                is Resultado.Error -> Proceso(mensaje = resultado.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        proceso.value = proceso.value.copy(mensaje = null)
    }

    private data class Formulario(
        val idAnimal: String? = null,
        val idTipoEvento: String? = null,
        val fecha: LocalDate = LocalDate.now(),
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
                RegistroEventoViewModel(
                    registrarEvento = container.registrarEvento,
                    animalRepository = container.animalRepository,
                    catalogoRepository = container.catalogoRepository
                )
            }
        }
    }
}
