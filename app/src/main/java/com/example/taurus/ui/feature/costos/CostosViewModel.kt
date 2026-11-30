package com.example.taurus.ui.feature.costos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.CategoriaCosto
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.usecase.costo.CostoConDetalle
import com.example.taurus.domain.usecase.costo.ObtenerCostosUseCase
import com.example.taurus.domain.usecase.costo.RegistrarCostoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CostosUiState(
    val cargando: Boolean = true,
    val costos: List<CostoConDetalle> = emptyList(),
    val categorias: List<CategoriaCosto> = emptyList(),
    val fincas: List<Finca> = emptyList(),
    val idCategoria: String? = null,
    val idFinca: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val monto: String = "",
    val descripcion: String = "",
    val guardando: Boolean = false,
    val mensaje: String? = null
) {
    val montoDouble: Double? get() = monto.replace(',', '.').toDoubleOrNull()

    val puedeGuardar: Boolean
        get() = !guardando && idCategoria != null && (montoDouble ?: 0.0) > 0.0

    /** Lo gastado en el mes corriente: la cifra que se revisa. */
    val totalDelMes: Double
        get() {
            val inicio = LocalDate.now().withDayOfMonth(1)
            return costos
                .filter { !it.costo.fecha.isBefore(inicio) }
                .sumOf { it.costo.monto }
        }
}

/**
 * Gastos generales de la operacion: jornales, mantenimiento, transporte.
 *
 * Son los costos que no se pueden imputar a un animal concreto. La pantalla
 * junta el alta y el historial porque se consultan juntos: se registra el
 * jornal del mes mirando el del mes anterior.
 */
class CostosViewModel(
    private val registrarCosto: RegistrarCostoUseCase,
    obtenerCostos: ObtenerCostosUseCase,
    catalogoRepository: CatalogoRepository,
    explotacionRepository: ExplotacionRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(Formulario())
    private val guardando = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CostosUiState> =
        combine(
            obtenerCostos(),
            catalogoRepository.observarCategoriasCosto(),
            explotacionRepository.observarFincas(),
            formulario,
            combine(guardando, mensaje) { g, m -> g to m }
        ) { costos, categorias, fincas, form, (enCurso, aviso) ->
            CostosUiState(
                cargando = false,
                costos = costos,
                categorias = categorias,
                fincas = fincas,
                idCategoria = form.idCategoria,
                idFinca = form.idFinca,
                fecha = form.fecha,
                monto = form.monto,
                descripcion = form.descripcion,
                guardando = enCurso,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CostosUiState()
        )

    fun onCategoriaCambiada(id: String) {
        formulario.value = formulario.value.copy(idCategoria = id)
    }

    fun onFincaCambiada(id: String?) {
        formulario.value = formulario.value.copy(idFinca = id)
    }

    fun onMontoCambiado(texto: String) {
        formulario.value = formulario.value.copy(monto = texto)
    }

    fun onDescripcionCambiada(texto: String) {
        formulario.value = formulario.value.copy(descripcion = texto)
    }

    fun guardar() {
        val estado = uiState.value
        val idCategoria = estado.idCategoria ?: return
        if (!estado.puedeGuardar) return

        guardando.value = true
        viewModelScope.launch {
            val resultado = registrarCosto(
                idCategoriaCosto = idCategoria,
                fecha = estado.fecha,
                monto = estado.montoDouble ?: 0.0,
                descripcion = estado.descripcion,
                idFinca = estado.idFinca
            )
            when (resultado) {
                is Resultado.Exito -> {
                    // El formulario se limpia: registrar varios gastos seguidos
                    // es lo normal al cerrar el mes.
                    formulario.value = Formulario(idCategoria = idCategoria)
                    mensaje.value = "Gasto registrado"
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            guardando.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    private data class Formulario(
        val idCategoria: String? = null,
        val idFinca: String? = null,
        val fecha: LocalDate = LocalDate.now(),
        val monto: String = "",
        val descripcion: String = ""
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CostosViewModel(
                    registrarCosto = container.registrarCosto,
                    obtenerCostos = container.obtenerCostos,
                    catalogoRepository = container.catalogoRepository,
                    explotacionRepository = container.explotacionRepository
                )
            }
        }
    }
}
