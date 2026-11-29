package com.example.taurus.ui.feature.compras.alta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.usecase.compra.DatosCompraLote
import com.example.taurus.domain.usecase.compra.RegistrarCompraLoteUseCase
import com.example.taurus.domain.usecase.tercero.ObtenerTercerosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Los datos comunes del lote. Se piden UNA vez para los N animales.
 *
 * Que este formulario sea corto es el punto de toda la pantalla: son siete
 * campos para diez animales, en vez de siete por animal.
 */
data class FormularioCompra(
    val fecha: LocalDate = LocalDate.now(),
    val idProveedor: String? = null,
    val idPotreroDestino: String? = null,
    val idRaza: String? = null,
    val sexo: Sexo = Sexo.MACHO,
    val modalidadPrecio: ModalidadPrecio = ModalidadPrecio.POR_ANIMAL,
    val cantidadAnimales: Int = 6,
    val edadEstimadaMeses: String = "",
    val pesoMetaKg: String = "",
    /** Solo en PRECIO_LOTE: lo que se pago por el lote completo. */
    val montoTotalLote: String = "",
    /** Solo en POR_KILO: el precio acordado por kilo. */
    val precioPorKilo: String = "",
    val observaciones: String = ""
)

data class NuevaCompraUiState(
    val formulario: FormularioCompra = FormularioCompra(),
    val proveedores: List<Proveedor> = emptyList(),
    val potreros: List<Potrero> = emptyList(),
    val razas: List<Raza> = emptyList(),
    val guardando: Boolean = false,
    /** Id de la compra creada: dispara la navegacion al paso 2. */
    val idCompraCreada: String? = null,
    val mensaje: String? = null
) {
    /** El monto del lote solo se pide cuando es el dato, no cuando se deriva. */
    val pideMontoLote: Boolean
        get() = formulario.modalidadPrecio == ModalidadPrecio.PRECIO_LOTE

    val pidePrecioPorKilo: Boolean
        get() = formulario.modalidadPrecio == ModalidadPrecio.POR_KILO

    val puedeCrear: Boolean
        get() = !guardando &&
            formulario.cantidadAnimales > 0 &&
            (!pideMontoLote || formulario.montoTotalLote.toDoubleOrNull()?.let { it > 0 } == true) &&
            (!pidePrecioPorKilo || formulario.precioPorKilo.toDoubleOrNull()?.let { it > 0 } == true)

    val textoAccion: String get() = "Crear ${formulario.cantidadAnimales} fichas"

    val hayProveedores: Boolean get() = proveedores.isNotEmpty()
}

/**
 * Paso 1 de la compra de un lote.
 *
 * Al confirmar crea la compra y sus N fichas de animal, y expone
 * [NuevaCompraUiState.idCompraCreada] para que la navegacion siga al paso 2,
 * donde se capturan pesos y precios.
 */
class NuevaCompraViewModel(
    private val registrarCompraLote: RegistrarCompraLoteUseCase,
    obtenerTerceros: ObtenerTercerosUseCase,
    explotacionRepository: ExplotacionRepository,
    catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val formulario = MutableStateFlow(FormularioCompra())
    private val guardando = MutableStateFlow(false)
    private val idCompraCreada = MutableStateFlow<String?>(null)
    private val mensaje = MutableStateFlow<String?>(null)

    private val catalogos = combine(
        obtenerTerceros.proveedores(),
        explotacionRepository.observarPotreros(),
        catalogoRepository.observarRazas()
    ) { proveedores, potreros, razas -> Triple(proveedores, potreros, razas) }

    val uiState: StateFlow<NuevaCompraUiState> =
        combine(
            formulario,
            catalogos,
            guardando,
            idCompraCreada,
            mensaje
        ) { form, catalogo, enCurso, idCreada, aviso ->
            val (proveedores, potreros, razas) = catalogo
            NuevaCompraUiState(
                formulario = form,
                proveedores = proveedores,
                potreros = potreros,
                razas = razas,
                guardando = enCurso,
                idCompraCreada = idCreada,
                mensaje = aviso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevaCompraUiState()
        )

    fun onFormularioCambiado(nuevo: FormularioCompra) {
        formulario.value = nuevo
    }

    /** El contador de animales, con tope para que un dedo de mas no cree cien fichas. */
    fun onCantidadCambiada(delta: Int) {
        val actual = formulario.value.cantidadAnimales
        formulario.value = formulario.value.copy(
            cantidadAnimales = (actual + delta).coerceIn(1, 100)
        )
    }

    fun crearFichas() {
        val estado = uiState.value
        if (!estado.puedeCrear) return
        val form = estado.formulario

        guardando.value = true
        viewModelScope.launch {
            val datos = DatosCompraLote(
                cantidadAnimales = form.cantidadAnimales,
                fecha = form.fecha,
                idProveedor = form.idProveedor,
                modalidadPrecio = form.modalidadPrecio,
                idPotreroDestino = form.idPotreroDestino,
                idRaza = form.idRaza,
                sexo = form.sexo,
                pesoMetaKg = form.pesoMetaKg.toDoubleOrNull(),
                edadEstimadaMeses = form.edadEstimadaMeses.toIntOrNull(),
                montoTotalLote = form.montoTotalLote.toDoubleOrNull(),
                precioPorKilo = form.precioPorKilo.toDoubleOrNull(),
                observaciones = form.observaciones.takeIf { it.isNotBlank() }
            )

            when (val resultado = registrarCompraLote(datos)) {
                is Resultado.Exito -> idCompraCreada.value = resultado.dato.idCompra
                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            guardando.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NuevaCompraViewModel(
                    registrarCompraLote = container.registrarCompraLote,
                    obtenerTerceros = container.obtenerTerceros,
                    explotacionRepository = container.explotacionRepository,
                    catalogoRepository = container.catalogoRepository
                )
            }
        }
    }
}
