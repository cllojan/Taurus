package com.example.taurus.ui.feature.animales.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.usecase.animal.EliminarAnimalUseCase
import com.example.taurus.domain.usecase.animal.GuardarAnimalUseCase
import com.example.taurus.domain.usecase.animal.ObtenerAnimalesConMetricasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Inventario de animales con busqueda y filtro por chips.
 *
 * La busqueda recorre los cuatro identificadores que tiene un animal en el
 * modelo (codigo interno, arete, apodo y chip), porque en campo cada persona
 * reconoce al animal por uno distinto. El filtrado se hace sobre el flujo de
 * dominio, nunca dentro del Composable.
 */
class AnimalesViewModel(
    obtenerAnimales: ObtenerAnimalesConMetricasUseCase,
    private val guardarAnimal: GuardarAnimalUseCase,
    private val eliminarAnimal: EliminarAnimalUseCase
) : ViewModel() {

    private val busqueda = MutableStateFlow("")
    private val filtro = MutableStateFlow<FiltroAnimales?>(null)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AnimalesUiState> =
        combine(
            obtenerAnimales(),
            busqueda,
            filtro,
            mensaje
        ) { animales, texto, chip, aviso ->
            val filtrados = animales
                .filter { chip == null || chip.aplica(it) }
                .filter { coincide(it, texto) }

            AnimalesUiState(
                cargando = false,
                animales = filtrados,
                busqueda = texto,
                filtro = chip,
                mensaje = aviso
            )
        }
            .catch { e ->
                emit(AnimalesUiState(cargando = false, error = e.message ?: "Error al cargar animales"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AnimalesUiState()
            )

    private fun coincide(item: AnimalConMetricas, texto: String): Boolean {
        if (texto.isBlank()) return true
        val animal = item.animal
        return listOfNotNull(
            animal.codigoInterno,
            animal.arete,
            animal.apodo,
            animal.chip,
            animal.marca
        ).any { it.contains(texto, ignoreCase = true) }
    }

    fun onBusquedaCambiada(texto: String) {
        busqueda.value = texto
    }

    fun onFiltroCambiado(chip: FiltroAnimales?) {
        filtro.value = chip
    }

    fun guardar(animal: Animal) {
        viewModelScope.launch {
            mensaje.value = when (val resultado = guardarAnimal(animal)) {
                is Resultado.Exito -> "Animal guardado"
                is Resultado.Error -> resultado.mensaje
            }
        }
    }

    fun eliminar(idAnimal: String) {
        viewModelScope.launch {
            mensaje.value = try {
                eliminarAnimal(idAnimal)
                "Animal eliminado"
            } catch (e: Exception) {
                // Un animal ya facturado lo protege la clave ajena de venta_animal.
                e.message ?: "No se pudo eliminar el animal"
            }
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AnimalesViewModel(
                    obtenerAnimales = container.obtenerAnimalesConMetricas,
                    guardarAnimal = container.guardarAnimal,
                    eliminarAnimal = container.eliminarAnimal
                )
            }
        }
    }
}
