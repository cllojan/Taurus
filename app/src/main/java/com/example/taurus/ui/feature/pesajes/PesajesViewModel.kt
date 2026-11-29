package com.example.taurus.ui.feature.pesajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.usecase.pesaje.ObtenerPesajesUseCase
import com.example.taurus.domain.usecase.pesaje.RegistrarPesajeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Jornada de pesajes: historial general y registro de nuevas basculadas.
 */
class PesajesViewModel(
    obtenerPesajes: ObtenerPesajesUseCase,
    animalRepository: AnimalRepository,
    private val registrarPesaje: RegistrarPesajeUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PesajesUiState> =
        combine(
            obtenerPesajes(),
            animalRepository.observarAnimales(),
            mensaje
        ) { pesajes, animales, aviso ->
            PesajesUiState(
                cargando = false,
                pesajes = pesajes,
                // Solo se pesa lo que sigue en la finca.
                animalesDisponibles = animales
                    .filter { it.sigueEnFinca }
                    .sortedBy { it.codigoInterno },
                mensaje = aviso
            )
        }
            .catch { e ->
                emit(PesajesUiState(cargando = false, error = e.message ?: "Error al cargar pesajes"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = PesajesUiState()
            )

    fun registrar(
        idAnimal: String,
        pesoKg: Double,
        fecha: LocalDate = LocalDate.now(),
        metodo: MetodoPeso = MetodoPeso.BASCULA,
        condicionCorporal: Double? = null,
        idPersonal: String? = null
    ) {
        viewModelScope.launch {
            val pesaje = Pesaje(
                idAnimal = idAnimal,
                idPersonal = idPersonal,
                fecha = fecha,
                pesoKg = pesoKg,
                metodo = metodo,
                condicionCorporal = condicionCorporal
            )
            mensaje.value = when (val resultado = registrarPesaje(pesaje)) {
                is Resultado.Exito -> "Pesaje registrado"
                is Resultado.Error -> resultado.mensaje
            }
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PesajesViewModel(
                    obtenerPesajes = container.obtenerPesajes,
                    animalRepository = container.animalRepository,
                    registrarPesaje = container.registrarPesaje
                )
            }
        }
    }
}
