package com.example.taurus.ui.feature.rentabilidad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.ConsumoInsumo
import com.example.taurus.domain.model.RentabilidadAnimal
import com.example.taurus.domain.model.RentabilidadHato
import com.example.taurus.domain.usecase.costo.ObtenerConsumoInsumosUseCase
import com.example.taurus.domain.usecase.costo.ObtenerRentabilidadUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Las tres preguntas de dinero, en el orden en que se hacen.
 *
 * Son conceptos de pantalla y no columnas de la base: nadie pregunta por
 * `venta_animal`, preguntan "¿cuánto llevo puesto en lo que tengo?".
 */
enum class VistaDinero(val etiqueta: String) {
    /** Cuanto llevo invertido en lo que todavia esta en el potrero. */
    EN_PIE("En pie"),

    /** Cuanto dejo lo que ya se vendio. */
    VENDIDOS("Vendidos"),

    /** En que se va la plata de bodega. */
    BODEGA("Bodega")
}

data class RentabilidadUiState(
    val cargando: Boolean = true,
    val hato: RentabilidadHato = RentabilidadHato(),
    val consumo: List<ConsumoInsumo> = emptyList(),
    val vista: VistaDinero = VistaDinero.EN_PIE
) {
    /** Los animales de la vista elegida. Vacio en bodega, que no va por animal. */
    val animales: List<RentabilidadAnimal>
        get() = when (vista) {
            VistaDinero.EN_PIE -> hato.enPie
            VistaDinero.VENDIDOS -> hato.vendidos
            VistaDinero.BODEGA -> emptyList()
        }

    fun conteoDe(vista: VistaDinero): Int = when (vista) {
        VistaDinero.EN_PIE -> hato.enPie.size
        VistaDinero.VENDIDOS -> hato.vendidos.size
        VistaDinero.BODEGA -> consumo.size
    }

    val costoDeBodega: Double get() = consumo.sumOf { it.costo }

    /**
     * Mientras haya insumos usados sin precio registrado, el costo sale por lo
     * bajo y el margen por lo alto. La pantalla lo dice en vez de callarlo.
     */
    val datoIncompleto: Boolean get() = !hato.completo
}

/**
 * Costos y rentabilidad del hato.
 *
 * Reune en una sola pantalla las tres cosas que hay que mirar juntas: lo que
 * llevan puesto los animales que siguen en el potrero, lo que dejaron los que
 * ya se vendieron y en que se esta gastando la bodega. Separadas en tres
 * secciones distintas obligarian a sumar de cabeza.
 *
 * Todo el calculo viene de la capa de dominio; aqui solo se elige cual de las
 * tres vistas se muestra.
 */
class RentabilidadViewModel(
    obtenerRentabilidad: ObtenerRentabilidadUseCase,
    obtenerConsumoInsumos: ObtenerConsumoInsumosUseCase
) : ViewModel() {

    private val vista = MutableStateFlow(VistaDinero.EN_PIE)

    val uiState: StateFlow<RentabilidadUiState> =
        combine(
            obtenerRentabilidad(),
            obtenerConsumoInsumos(),
            vista
        ) { hato, consumo, elegida ->
            RentabilidadUiState(
                cargando = false,
                hato = hato,
                consumo = consumo,
                vista = elegida
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RentabilidadUiState()
        )

    fun onVistaCambiada(elegida: VistaDinero) {
        vista.value = elegida
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RentabilidadViewModel(
                    obtenerRentabilidad = container.obtenerRentabilidad,
                    obtenerConsumoInsumos = container.obtenerConsumoInsumos
                )
            }
        }
    }
}
