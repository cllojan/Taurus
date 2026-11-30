package com.example.taurus.ui.feature.insumos.compra

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.usecase.inventario.InsumoConStock
import com.example.taurus.domain.usecase.inventario.LineaCompraInsumo
import com.example.taurus.domain.usecase.inventario.ObtenerInsumosConStockUseCase
import com.example.taurus.domain.usecase.inventario.RegistrarCompraInsumoUseCase
import com.example.taurus.domain.usecase.tercero.ObtenerTercerosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Una linea de la factura, tal como se teclea. */
data class LineaFormulario(
    val idInsumo: String? = null,
    val cantidad: String = "",
    val costoUnitario: String = "",
    val loteFabricante: String = ""
) {
    val cantidadDouble: Double? get() = cantidad.replace(',', '.').toDoubleOrNull()
    val costoDouble: Double? get() = costoUnitario.replace(',', '.').toDoubleOrNull()

    val completa: Boolean get() = idInsumo != null && (cantidadDouble ?: 0.0) > 0.0

    val subtotal: Double? get() = costoDouble?.let { c -> cantidadDouble?.let { it * c } }
}

data class CompraInsumoUiState(
    val cargando: Boolean = true,
    val insumos: List<InsumoConStock> = emptyList(),
    val proveedores: List<Proveedor> = emptyList(),
    val idProveedor: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val numeroFactura: String = "",
    val lineas: List<LineaFormulario> = listOf(LineaFormulario()),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    fun nombreInsumo(id: String?): String =
        insumos.firstOrNull { it.insumo.id == id }?.nombre.orEmpty()

    fun unidadDe(id: String?): String =
        insumos.firstOrNull { it.insumo.id == id }?.unidad.orEmpty()

    /** Total de la factura, derivado de las lineas. */
    val total: Double get() = lineas.mapNotNull { it.subtotal }.sum()

    /** Insumos ya bajo mínimo: son los que se vino a reponer. */
    val bajoMinimo: List<InsumoConStock> get() = insumos.filter { it.bajoMinimo }

    val puedeGuardar: Boolean get() = !guardando && lineas.any { it.completa }
}

/**
 * Compra de insumos para reponer bodega.
 *
 * Arriba se listan los insumos que ya estan bajo minimo: es lo que se vino a
 * comprar, y verlo evita volver del pueblo sin el antibiotico.
 */
class CompraInsumoViewModel(
    private val registrarCompra: RegistrarCompraInsumoUseCase,
    obtenerInsumos: ObtenerInsumosConStockUseCase,
    obtenerTerceros: ObtenerTercerosUseCase
) : ViewModel() {

    private val cabecera = MutableStateFlow(Cabecera())
    private val lineas = MutableStateFlow(listOf(LineaFormulario()))
    private val proceso = MutableStateFlow(Proceso())

    val uiState: StateFlow<CompraInsumoUiState> =
        combine(
            obtenerInsumos(),
            obtenerTerceros.proveedores(),
            cabecera,
            lineas,
            proceso
        ) { insumos, proveedores, cab, filas, pro ->
            CompraInsumoUiState(
                cargando = false,
                insumos = insumos,
                proveedores = proveedores,
                idProveedor = cab.idProveedor,
                fecha = cab.fecha,
                numeroFactura = cab.numeroFactura,
                lineas = filas,
                guardando = pro.guardando,
                guardado = pro.guardado,
                mensaje = pro.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CompraInsumoUiState()
        )

    fun onProveedorCambiado(id: String) {
        cabecera.value = cabecera.value.copy(idProveedor = id)
    }

    fun onFacturaCambiada(texto: String) {
        cabecera.value = cabecera.value.copy(numeroFactura = texto)
    }

    fun onLineaCambiada(indice: Int, linea: LineaFormulario) {
        lineas.value = lineas.value.toMutableList().also { it[indice] = linea }
    }

    fun onAgregarLinea() {
        lineas.value = lineas.value + LineaFormulario()
    }

    fun onQuitarLinea(indice: Int) {
        if (lineas.value.size <= 1) return
        lineas.value = lineas.value.toMutableList().also { it.removeAt(indice) }
    }

    fun guardar() {
        val estado = uiState.value
        if (!estado.puedeGuardar) return

        proceso.value = Proceso(guardando = true)
        viewModelScope.launch {
            val aGuardar = estado.lineas.filter { it.completa }.map { linea ->
                LineaCompraInsumo(
                    idInsumo = linea.idInsumo!!,
                    cantidad = linea.cantidadDouble!!,
                    costoUnitario = linea.costoDouble,
                    loteFabricante = linea.loteFabricante
                )
            }

            val resultado = registrarCompra(
                lineas = aGuardar,
                fecha = estado.fecha,
                idProveedor = estado.idProveedor,
                numeroFactura = estado.numeroFactura
            )
            proceso.value = when (resultado) {
                is Resultado.Exito -> Proceso(
                    guardado = true,
                    mensaje = "Compra registrada: ${aGuardar.size} productos al inventario"
                )

                is Resultado.Error -> Proceso(mensaje = resultado.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        proceso.value = proceso.value.copy(mensaje = null)
    }

    private data class Cabecera(
        val idProveedor: String? = null,
        val fecha: LocalDate = LocalDate.now(),
        val numeroFactura: String = ""
    )

    private data class Proceso(
        val guardando: Boolean = false,
        val guardado: Boolean = false,
        val mensaje: String? = null
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompraInsumoViewModel(
                    registrarCompra = container.registrarCompraInsumo,
                    obtenerInsumos = container.obtenerInsumosConStock,
                    obtenerTerceros = container.obtenerTerceros
                )
            }
        }
    }
}
