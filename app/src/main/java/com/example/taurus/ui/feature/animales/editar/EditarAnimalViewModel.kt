package com.example.taurus.ui.feature.animales.editar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.usecase.animal.GuardarAnimalUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Lo que se puede corregir de un animal ya registrado.
 *
 * No estan aqui a proposito:
 *
 * - **`codigo_interno`**: es el identificador que ya se dijo en voz alta y se
 *   anoto en papel. Cambiarlo rompe la correspondencia con el mundo fisico.
 * - **`fecha_ingreso`**: es el inicio del historial, y moverla invalida los
 *   pesajes y las estancias que cuelgan de ella. El esquema lo defiende con
 *   un trigger que rechaza fechas anteriores al ingreso.
 * - **`estado`**: se cambia vendiendo o dando de baja, no editando. Es lo que
 *   mantiene coherente `fecha_salida`.
 */
data class FormularioEdicion(
    val arete: String = "",
    val apodo: String = "",
    val marca: String = "",
    val chip: String = "",
    val idRaza: String? = null,
    val precioCompra: String = ""
)

data class EditarAnimalUiState(
    val cargando: Boolean = true,
    val animal: Animal? = null,
    val formulario: FormularioEdicion = FormularioEdicion(),
    val razas: List<Raza> = emptyList(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val puedeGuardar: Boolean get() = animal != null && !guardando

    val titulo: String get() = animal?.etiquetaVisible.orEmpty()
}

/**
 * Edicion de un animal ya registrado.
 *
 * Es lo que cierra el ciclo de la captura rapida: un lote se da de alta con lo
 * minimo -- codigo y potrero -- y el arete, el apodo o el precio se completan
 * despues desde la ficha, cuando se tienen. Sin esta pantalla, lo que quedaba
 * en blanco en el paso 2 de la compra se quedaba en blanco para siempre.
 */
class EditarAnimalViewModel(
    private val idAnimal: String,
    private val animalRepository: AnimalRepository,
    private val guardarAnimal: GuardarAnimalUseCase,
    catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val formulario = MutableStateFlow<FormularioEdicion?>(null)
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<EditarAnimalUiState> =
        combine(
            animalRepository.observarAnimal(idAnimal),
            catalogoRepository.observarRazas(),
            formulario,
            guardando,
            combine(guardado, mensaje) { listo, aviso -> listo to aviso }
        ) { animal, razas, form, enCurso, (listo, aviso) ->
            EditarAnimalUiState(
                cargando = animal == null && !listo,
                animal = animal,
                // Mientras nadie teclee nada, el formulario espeja lo guardado.
                formulario = form ?: animal.aFormulario(),
                razas = razas,
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EditarAnimalUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioEdicion) {
        formulario.value = nuevo
    }

    fun guardar() {
        val estado = uiState.value
        val actual = estado.animal ?: return
        if (!estado.puedeGuardar) return
        val form = estado.formulario

        guardando.value = true
        viewModelScope.launch {
            val actualizado = actual.copy(
                arete = form.arete.trim().takeIf { it.isNotBlank() },
                apodo = form.apodo.trim().takeIf { it.isNotBlank() },
                marca = form.marca.trim().takeIf { it.isNotBlank() },
                chip = form.chip.trim().takeIf { it.isNotBlank() },
                idRaza = form.idRaza,
                precioCompra = form.precioCompra.replace(',', '.').toDoubleOrNull()
            )

            when (val resultado = guardarAnimal(actualizado)) {
                is Resultado.Exito -> {
                    guardado.value = true
                    mensaje.value = "Cambios guardados"
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            guardando.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer, idAnimal: String): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    EditarAnimalViewModel(
                        idAnimal = idAnimal,
                        animalRepository = container.animalRepository,
                        guardarAnimal = container.guardarAnimal,
                        catalogoRepository = container.catalogoRepository
                    )
                }
            }
    }
}

private fun Animal?.aFormulario(): FormularioEdicion = FormularioEdicion(
    arete = this?.arete.orEmpty(),
    apodo = this?.apodo.orEmpty(),
    marca = this?.marca.orEmpty(),
    chip = this?.chip.orEmpty(),
    idRaza = this?.idRaza,
    precioCompra = this?.precioCompra?.sinDecimalesSiEntero().orEmpty()
)

private fun Double.sinDecimalesSiEntero(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
