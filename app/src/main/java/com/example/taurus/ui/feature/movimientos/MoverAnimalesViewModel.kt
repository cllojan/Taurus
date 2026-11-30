package com.example.taurus.ui.feature.movimientos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.PotreroConFinca
import com.example.taurus.domain.usecase.potrero.ObtenerPotrerosUseCase
import com.example.taurus.domain.usecase.animal.MoverAnimalesUseCase
import com.example.taurus.domain.usecase.animal.ObtenerAnimalesConMetricasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MoverAnimalesUiState(
    val cargando: Boolean = true,
    val potreros: List<PotreroConFinca> = emptyList(),
    val idOrigen: String? = null,
    val idDestino: String? = null,
    /** Animales del potrero de origen, o todo el hato si no se filtro. */
    val candidatos: List<AnimalConMetricas> = emptyList(),
    val seleccionados: Set<String> = emptySet(),
    val moviendo: Boolean = false,
    val movido: Boolean = false,
    val mensaje: String? = null
) {
    val todosMarcados: Boolean
        get() = candidatos.isNotEmpty() && seleccionados.size == candidatos.size

    val puedeMover: Boolean
        get() = !moviendo && idDestino != null && seleccionados.isNotEmpty()

    val textoAccion: String
        get() = when (seleccionados.size) {
            0 -> "Selecciona animales"
            1 -> "Mover 1 animal"
            else -> "Mover ${seleccionados.size} animales"
        }

    fun nombrePotrero(id: String?): String =
        potreros.firstOrNull { it.id == id }?.etiqueta ?: "Todo el hato"
}

/**
 * Traslado masivo de animales entre potreros.
 *
 * El flujo es "desde / hacia" y luego marcar: se elige el potrero de origen
 * para acotar la lista, se marcan los animales que van y se confirma una vez.
 * Mover el grupo entero es un toque en "Seleccionar todos".
 *
 * Un animal en periodo de retiro **si** se puede mover: el retiro impide
 * venderlo, no cambiarlo de potrero. Se marca en la fila para que se vea, pero
 * no se bloquea.
 */
class MoverAnimalesViewModel(
    private val moverAnimales: MoverAnimalesUseCase,
    obtenerAnimales: ObtenerAnimalesConMetricasUseCase,
    obtenerPotreros: ObtenerPotrerosUseCase
) : ViewModel() {

    private val idOrigen = MutableStateFlow<String?>(null)
    private val idDestino = MutableStateFlow<String?>(null)
    private val seleccionados = MutableStateFlow<Set<String>>(emptySet())
    private val moviendo = MutableStateFlow(false)
    private val movido = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    private val filtros = combine(idOrigen, idDestino, seleccionados) { origen, destino, marcados ->
        Triple(origen, destino, marcados)
    }

    private val proceso = combine(moviendo, movido, mensaje) { enCurso, listo, aviso ->
        Triple(enCurso, listo, aviso)
    }

    val uiState: StateFlow<MoverAnimalesUiState> =
        combine(
            obtenerAnimales(),
            obtenerPotreros(),
            filtros,
            proceso
        ) { animales, potreros, (origen, destino, marcados), (enCurso, listo, aviso) ->
            // Solo los que siguen en el hato: los vendidos no se mueven.
            val enFinca = animales.filter { it.animal.sigueEnFinca }
            val candidatos = if (origen == null) {
                enFinca
            } else {
                enFinca.filter { it.potreroActual?.id == origen }
            }
            val idsVisibles = candidatos.map { it.animal.id }.toSet()

            MoverAnimalesUiState(
                cargando = false,
                potreros = potreros,
                idOrigen = origen,
                idDestino = destino,
                candidatos = candidatos,
                // Si cambia el origen, lo marcado que ya no se ve se descarta:
                // mover un animal que no esta en pantalla seria una sorpresa.
                seleccionados = marcados intersect idsVisibles,
                moviendo = enCurso,
                movido = listo,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MoverAnimalesUiState()
        )

    fun onOrigenCambiado(id: String?) {
        idOrigen.value = id
        seleccionados.value = emptySet()
    }

    fun onDestinoCambiado(id: String) {
        idDestino.value = id
    }

    fun onMarcar(idAnimal: String, marcado: Boolean) {
        seleccionados.value = if (marcado) {
            seleccionados.value + idAnimal
        } else {
            seleccionados.value - idAnimal
        }
    }

    fun onMarcarTodos(marcar: Boolean) {
        seleccionados.value = if (marcar) {
            uiState.value.candidatos.map { it.animal.id }.toSet()
        } else {
            emptySet()
        }
    }

    fun mover() {
        val estado = uiState.value
        val destino = estado.idDestino ?: return
        if (!estado.puedeMover) return

        moviendo.value = true
        viewModelScope.launch {
            when (val resultado = moverAnimales(estado.seleccionados.toList(), destino)) {
                is Resultado.Exito -> {
                    seleccionados.value = emptySet()
                    movido.value = true
                    mensaje.value = if (resultado.dato == 1) {
                        "1 animal movido a ${estado.nombrePotrero(destino)}"
                    } else {
                        "${resultado.dato} animales movidos a ${estado.nombrePotrero(destino)}"
                    }
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            moviendo.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    fun consumirMovido() {
        movido.value = false
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MoverAnimalesViewModel(
                    moverAnimales = container.moverAnimales,
                    obtenerAnimales = container.obtenerAnimalesConMetricas,
                    obtenerPotreros = container.obtenerPotreros
                )
            }
        }
    }
}
