package com.example.taurus.ui.feature.animales.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.usecase.animal.ObtenerDetalleAnimalUseCase
import com.example.taurus.domain.usecase.costo.ObtenerRentabilidadUseCase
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
 * Ficha de un animal: datos, pesajes, tratamientos, eventos y estancias.
 * Permite registrar un pesaje rapido desde la misma pantalla.
 */
class DetalleAnimalViewModel(
    private val idAnimal: String,
    obtenerDetalle: ObtenerDetalleAnimalUseCase,
    obtenerRentabilidad: ObtenerRentabilidadUseCase,
    private val registrarPesaje: RegistrarPesajeUseCase
) : ViewModel() {

    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetalleAnimalUiState> =
        combine(
            obtenerDetalle(idAnimal),
            // El caso de uso calcula el hato completo y aqui se busca uno. Es
            // deliberado: el reparto del alimento del potrero no se puede
            // resolver animal por animal, porque el costo de una entrega
            // depende de cuantos mas estaban ese dia.
            obtenerRentabilidad(),
            mensaje
        ) { detalle, hato, aviso ->
            DetalleAnimalUiState(
                cargando = false,
                detalle = detalle,
                rentabilidad = hato.animales.firstOrNull { it.animal.id == idAnimal },
                mensaje = aviso
            )
        }
            .catch { e ->
                emit(DetalleAnimalUiState(cargando = false, error = e.message ?: "Error al cargar el animal"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DetalleAnimalUiState()
            )

    fun registrarPesaje(
        pesoKg: Double,
        fecha: LocalDate = LocalDate.now(),
        metodo: MetodoPeso = MetodoPeso.BASCULA
    ) {
        viewModelScope.launch {
            val pesaje = Pesaje(
                idAnimal = idAnimal,
                fecha = fecha,
                pesoKg = pesoKg,
                metodo = metodo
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
        fun fabrica(container: AppContainer, idAnimal: String): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    DetalleAnimalViewModel(
                        idAnimal = idAnimal,
                        obtenerDetalle = container.obtenerDetalleAnimal,
                        obtenerRentabilidad = container.obtenerRentabilidad,
                        registrarPesaje = container.registrarPesaje
                    )
                }
            }
    }
}
