package com.example.taurus.ui.feature.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.usecase.animal.ObtenerAnimalesConMetricasUseCase
import com.example.taurus.domain.usecase.explotacion.GuardarPesoMetaUseCase
import com.example.taurus.domain.usecase.explotacion.GuardarUnidadPesoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConfiguracionUiState(
    val cargando: Boolean = true,
    val nombreExplotacion: String = "",
    /** Unidad elegida. Decide como se muestran y como se teclean los pesos. */
    val unidad: UnidadPeso = UnidadPeso.KILOGRAMO,
    /** Meta guardada, siempre en kilogramos. Null mientras no se haya definido. */
    val metaKg: Double? = null,
    /** Lo que hay tecleado en el campo, en la unidad elegida. */
    val texto: String = "",
    val animales: List<AnimalConMetricas> = emptyList(),
    val guardando: Boolean = false,
    val mensaje: String? = null
) {
    val unidades: List<UnidadPeso> get() = UnidadPeso.entries

    /**
     * Si hay algo que elegir.
     *
     * Con una sola unidad el selector seria un control de una sola opcion, que
     * ocupa sitio y no decide nada. En cuanto se agregue una segunda unidad al
     * catalogo, aparece solo: no hay que tocar esta pantalla.
     */
    val permiteElegirUnidad: Boolean get() = unidades.size > 1

    /** Lo tecleado, llevado a kilogramos: es como se guarda. */
    val metaTecleadaKg: Double? get() = unidad.texto(texto)

    /** La meta guardada, escrita en la unidad elegida y lista para mostrar. */
    val metaFormateada: String? get() = metaKg?.let { unidad.formatear(it) }

    val enElHato: Int get() = animales.count { it.animal.sigueEnFinca }

    /**
     * Cuantos animales del hato ya pasarian la meta que se esta tecleando.
     *
     * Se calcula sobre el valor TECLEADO y no sobre el guardado: asi el numero
     * se mueve mientras se escribe y se ve la consecuencia de elegir una meta u
     * otra antes de guardarla.
     */
    val yaLaPasarian: Int?
        get() = metaTecleadaKg?.let { meta ->
            animales.count { it.animal.sigueEnFinca && it.pesoActualKg >= meta }
        }

    val hayCambio: Boolean get() = metaTecleadaKg != metaKg

    val puedeGuardarMeta: Boolean get() = !guardando && texto.isNotBlank() && hayCambio
}

/**
 * Configuracion de la explotacion.
 *
 * Por ahora dos cosas, y las dos son del negocio y no del telefono: a cuantos
 * kilos se quiere llevar los toros, y en que unidad se dicen los pesos. Viven
 * en `explotacion` y no como preferencia local para que dos personas con la
 * misma app no vean numeros distintos ni discutan metas distintas.
 */
class ConfiguracionViewModel(
    private val guardarPesoMeta: GuardarPesoMetaUseCase,
    private val guardarUnidadPeso: GuardarUnidadPesoUseCase,
    explotacionRepository: ExplotacionRepository,
    obtenerAnimales: ObtenerAnimalesConMetricasUseCase
) : ViewModel() {

    /** Null mientras no se haya tocado el campo: ahi manda la meta guardada. */
    private val tecleado = MutableStateFlow<String?>(null)
    private val proceso = MutableStateFlow(Proceso())

    val uiState: StateFlow<ConfiguracionUiState> =
        combine(
            explotacionRepository.observarExplotacionActiva(),
            obtenerAnimales(),
            tecleado,
            proceso
        ) { explotacion, animales, escrito, pro ->
            val unidad = explotacion?.unidadPeso ?: UnidadPeso.KILOGRAMO
            val metaKg = explotacion?.pesoMetaKg
            ConfiguracionUiState(
                cargando = false,
                nombreExplotacion = explotacion?.nombre.orEmpty(),
                unidad = unidad,
                metaKg = metaKg,
                // Sin nada tecleado, el campo muestra la meta guardada
                // convertida a la unidad elegida.
                texto = escrito ?: metaKg?.let { unidad.aTexto(it) }.orEmpty(),
                animales = animales,
                guardando = pro.guardando,
                mensaje = pro.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ConfiguracionUiState()
        )

    fun onTextoCambiado(texto: String) {
        tecleado.value = texto
    }

    fun onUnidadCambiada(unidad: UnidadPeso) {
        if (unidad == uiState.value.unidad) return

        proceso.value = Proceso(guardando = true)
        viewModelScope.launch {
            proceso.value = when (val resultado = guardarUnidadPeso(unidad)) {
                is Resultado.Exito -> {
                    // Se suelta lo tecleado para que el campo se vuelva a
                    // dibujar en la unidad nueva. Sin esto, un "430" escrito en
                    // kilos se quedaria en pantalla como si fueran arrobas.
                    tecleado.value = null
                    Proceso(mensaje = "Los pesos ahora se muestran en ${unidad.etiqueta.lowercase()}")
                }

                is Resultado.Error -> Proceso(mensaje = resultado.mensaje)
            }
        }
    }

    fun guardarMeta() {
        val estado = uiState.value
        if (!estado.puedeGuardarMeta) return

        proceso.value = Proceso(guardando = true)
        viewModelScope.launch {
            // Se guarda en kilogramos, siempre, aunque se haya tecleado en arrobas.
            proceso.value = when (val resultado = guardarPesoMeta(estado.metaTecleadaKg)) {
                is Resultado.Exito -> {
                    tecleado.value = null
                    Proceso(mensaje = "Peso meta guardado")
                }

                is Resultado.Error -> Proceso(mensaje = resultado.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        proceso.value = proceso.value.copy(mensaje = null)
    }

    private data class Proceso(
        val guardando: Boolean = false,
        val mensaje: String? = null
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ConfiguracionViewModel(
                    guardarPesoMeta = container.guardarPesoMeta,
                    guardarUnidadPeso = container.guardarUnidadPeso,
                    explotacionRepository = container.explotacionRepository,
                    obtenerAnimales = container.obtenerAnimalesConMetricas
                )
            }
        }
    }
}
