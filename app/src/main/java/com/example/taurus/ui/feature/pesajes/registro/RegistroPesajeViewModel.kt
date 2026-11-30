package com.example.taurus.ui.feature.pesajes.registro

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
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.usecase.pesaje.ObtenerPesoActualUseCase
import com.example.taurus.domain.usecase.pesaje.RegistrarPesajeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RegistroPesajeUiState(
    /**
     * Unidad en que se teclea el peso. Lo guardado son kilogramos: si la finca
     * dice arrobas, lo escrito se convierte antes de guardar.
     */
    val unidad: UnidadPeso = UnidadPeso.KILOGRAMO,
    val animales: List<Animal> = emptyList(),
    val idAnimal: String? = null,
    val peso: String = "",
    val metodo: MetodoPeso = MetodoPeso.BASCULA,
    val fecha: LocalDate = LocalDate.now(),
    val pesoAnterior: Double? = null,
    val fechaPesoAnterior: LocalDate? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null
) {
    val animal: Animal? get() = animales.firstOrNull { it.id == idAnimal }

    val pesoValido: Boolean get() = (peso.toDoubleOrNull() ?: 0.0) > 0.0

    val puedeGuardar: Boolean get() = idAnimal != null && pesoValido && !guardando

    /** Lo que se leia la ultima vez, para detectar un cero de mas al teclear. */
    val referencia: String?
        get() = pesoAnterior?.let { anterior ->
            "Anterior: " + unidad.formatear(anterior) +
                (fechaPesoAnterior?.let { " el " + it } ?: "")
        }
}

/**
 * Registro de basculada, pensado para encadenar animales sin salir de la
 * pantalla: al guardar se limpia el peso y se conserva metodo y fecha, que es
 * lo que no cambia entre dos animales de la misma jornada.
 */
class RegistroPesajeViewModel(
    private val registrarPesaje: RegistrarPesajeUseCase,
    private val obtenerPesoActual: ObtenerPesoActualUseCase,
    animalRepository: AnimalRepository,
    obtenerUnidadPeso: ObtenerUnidadPesoUseCase
) : ViewModel() {

    private val seleccion = MutableStateFlow(SeleccionPesaje())
    private val guardando = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    private data class SeleccionPesaje(
        val idAnimal: String? = null,
        val peso: String = "",
        val metodo: MetodoPeso = MetodoPeso.BASCULA,
        val fecha: LocalDate = LocalDate.now(),
        val pesoAnterior: Double? = null,
        val fechaPesoAnterior: LocalDate? = null
    )

    val uiState: StateFlow<RegistroPesajeUiState> =
        combine(
            animalRepository.observarAnimales(),
            obtenerUnidadPeso(),
            seleccion,
            guardando,
            mensaje
        ) { animales, unidadPeso, datos, enCurso, aviso ->
            RegistroPesajeUiState(
                animales = animales.filter { it.sigueEnFinca },
                idAnimal = datos.idAnimal,
                peso = datos.peso,
                metodo = datos.metodo,
                fecha = datos.fecha,
                pesoAnterior = datos.pesoAnterior,
                fechaPesoAnterior = datos.fechaPesoAnterior,
                unidad = unidadPeso,
                guardando = enCurso,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RegistroPesajeUiState()
        )

    fun onAnimalSeleccionado(idAnimal: String) {
        seleccion.value = seleccion.value.copy(idAnimal = idAnimal)
        viewModelScope.launch {
            // El "peso anterior" es el peso actual del animal, y quien sabe
            // derivarlo es el dominio: aqui se consume, no se recalcula.
            val ultimo = obtenerPesoActual(idAnimal).first()
            seleccion.value = seleccion.value.copy(
                pesoAnterior = ultimo?.pesoKg,
                fechaPesoAnterior = ultimo?.fecha
            )
        }
    }

    fun onDigito(digito: Char) {
        val actual = seleccion.value.peso
        if (digito == '.' && actual.contains('.')) return
        if (actual.length >= 6) return
        seleccion.value = seleccion.value.copy(peso = actual + digito)
    }

    fun onBorrar() {
        seleccion.value = seleccion.value.copy(peso = seleccion.value.peso.dropLast(1))
    }

    fun onMetodoCambiado(metodo: MetodoPeso) {
        seleccion.value = seleccion.value.copy(metodo = metodo)
    }

    fun onFechaCambiada(fecha: LocalDate) {
        seleccion.value = seleccion.value.copy(fecha = fecha)
    }

    fun guardar() {
        val datos = seleccion.value
        // Lo tecleado esta en la unidad de la finca; en `pesaje` van kilogramos.
        val peso = uiState.value.unidad.texto(datos.peso)
        val idAnimal = datos.idAnimal
        if (idAnimal == null || peso == null || guardando.value) return

        viewModelScope.launch {
            guardando.value = true
            val resultado = registrarPesaje(
                Pesaje(
                    idAnimal = idAnimal,
                    fecha = datos.fecha,
                    pesoKg = peso,
                    metodo = datos.metodo
                )
            )
            guardando.value = false
            mensaje.value = when (resultado) {
                // `peso` ya esta en kilogramos; se escribe con la unidad de
                // la finca. Antes se concatenaba el texto TECLEADO con " kg",
                // asi que tecleando en otra unidad el aviso mentia.
                is Resultado.Exito ->
                    "Pesaje guardado: " + uiState.value.unidad.formatear(peso)
                is Resultado.Error -> resultado.mensaje
            }
            if (resultado is Resultado.Exito) {
                // Listo para el siguiente animal de la manga.
                seleccion.value = datos.copy(
                    idAnimal = null,
                    peso = "",
                    pesoAnterior = null,
                    fechaPesoAnterior = null
                )
            }
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RegistroPesajeViewModel(
                    registrarPesaje = container.registrarPesaje,
                    obtenerPesoActual = container.obtenerPesoActual,
                    animalRepository = container.animalRepository,
                    obtenerUnidadPeso = container.obtenerUnidadPeso
                )
            }
        }
    }
}
