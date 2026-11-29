package com.example.taurus.ui.feature.compras.captura

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.compra.CapturaAnimal
import com.example.taurus.domain.usecase.compra.CompletarCapturaLoteUseCase
import com.example.taurus.domain.usecase.compra.CompraConAnimales
import com.example.taurus.domain.usecase.compra.ObtenerCompraConAnimalesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Las dos columnas que se capturan, una pasada por cada una. */
enum class ColumnaCaptura(val etiqueta: String, val unidad: String) {
    PESOS("Pesos", "kg"),
    PRECIOS("Precios", "$")
}

data class CapturaLoteUiState(
    val cargando: Boolean = true,
    val lote: CompraConAnimales? = null,
    val columna: ColumnaCaptura = ColumnaCaptura.PESOS,
    /** Valor tecleado por animal, por columna. Lo que no se toco no esta. */
    val pesos: Map<String, String> = emptyMap(),
    val precios: Map<String, String> = emptyMap(),
    /** Fila activa: la que recibe las teclas del teclado numerico. */
    val idActivo: String? = null,
    val mismoValorParaTodos: Boolean = false,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    val animales get() = lote?.animales.orEmpty()

    /** Los valores de la columna que se esta capturando. */
    val valores: Map<String, String>
        get() = if (columna == ColumnaCaptura.PESOS) pesos else precios

    /** La columna de precios no se teclea cuando el precio es derivado. */
    val precioSeCaptura: Boolean get() = lote?.precioSeCaptura == true

    val llenos: Int get() = valores.count { it.value.isNotBlank() }

    val avance: String get() = "$llenos de ${animales.size}"

    val puedeGuardar: Boolean get() = !guardando && llenos > 0

    fun valorDe(idAnimal: String): String = valores[idAnimal].orEmpty()
}

/**
 * Paso 2 de la compra: captura rapida de los pesos y precios del lote.
 *
 * ## Por columnas, no animal por animal
 *
 * Se capturan todos los pesos y luego todos los precios. Es como se trabaja de
 * verdad: los animales pasan por la manga de a uno y se anota el peso de cada
 * uno; los precios se revisan despues, con la hoja del proveedor en la mano.
 * Un formulario por animal obligaria a diez pasadas por los mismos dos campos.
 *
 * ## Lo capturado no se pierde
 *
 * Las fichas ya existen en la base desde el paso 1 y cada "Guardar" escribe lo
 * que haya. Salir a medias es un estado valido: al volver, el avance
 * ("4 de 6") dice que falta.
 */
class CapturaLoteViewModel(
    private val idCompra: String,
    private val completarCaptura: CompletarCapturaLoteUseCase,
    obtenerCompra: ObtenerCompraConAnimalesUseCase
) : ViewModel() {

    private val columna = MutableStateFlow(ColumnaCaptura.PESOS)
    private val pesos = MutableStateFlow<Map<String, String>>(emptyMap())
    private val precios = MutableStateFlow<Map<String, String>>(emptyMap())
    private val idActivo = MutableStateFlow<String?>(null)
    private val mismoValor = MutableStateFlow(false)
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    private val edicion = combine(pesos, precios, idActivo, mismoValor) { p, pr, activo, mismo ->
        Edicion(p, pr, activo, mismo)
    }

    private val proceso = combine(guardando, guardado, mensaje) { enCurso, listo, aviso ->
        Proceso(enCurso, listo, aviso)
    }

    val uiState: StateFlow<CapturaLoteUiState> =
        combine(
            obtenerCompra(idCompra),
            columna,
            edicion,
            proceso
        ) { lote, col, ed, pr ->
            CapturaLoteUiState(
                cargando = false,
                lote = lote,
                columna = col,
                // Al abrir, las casillas arrancan con lo que ya hay guardado:
                // asi retomar un lote a medias muestra lo capturado y no en blanco.
                pesos = ed.pesos.ifEmpty { lote.pesosGuardados() },
                precios = ed.precios.ifEmpty { lote.preciosGuardados() },
                idActivo = ed.idActivo ?: lote?.animales?.firstOrNull()?.id,
                mismoValorParaTodos = ed.mismoValor,
                guardando = pr.guardando,
                guardado = pr.guardado,
                mensaje = pr.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CapturaLoteUiState()
        )

    fun onColumnaCambiada(nueva: ColumnaCaptura) {
        columna.value = nueva
        idActivo.value = uiState.value.animales.firstOrNull()?.id
    }

    fun onFilaSeleccionada(idAnimal: String) {
        idActivo.value = idAnimal
    }

    fun onDigito(digito: Char) {
        val id = uiState.value.idActivo ?: return
        val actual = uiState.value.valorDe(id)
        if (digito == '.' && actual.contains('.')) return
        if (actual.length >= MAXIMO_DIGITOS) return
        escribir(id, actual + digito)
    }

    fun onBorrar() {
        val id = uiState.value.idActivo ?: return
        escribir(id, uiState.value.valorDe(id).dropLast(1))
    }

    /** Salta a la fila siguiente: es la tecla que encadena la jornada de manga. */
    fun onSiguiente() {
        val estado = uiState.value
        val ids = estado.animales.map { it.id }
        val posicion = ids.indexOf(estado.idActivo)
        if (posicion >= 0 && posicion < ids.lastIndex) {
            idActivo.value = ids[posicion + 1]
        }
    }

    /**
     * "Mismo valor para todos": un lote parejo se captura una vez.
     *
     * Al activarlo copia el valor de la fila activa a todas. Es frecuente en
     * precios -- se acordo lo mismo por cada animal -- y raro en pesos.
     */
    fun onMismoValorParaTodos(activado: Boolean) {
        mismoValor.value = activado
        if (!activado) return
        val estado = uiState.value
        val valor = estado.idActivo?.let { estado.valorDe(it) }.orEmpty()
        if (valor.isBlank()) return
        val todos = estado.animales.associate { it.id to valor }
        if (estado.columna == ColumnaCaptura.PESOS) pesos.value = todos else precios.value = todos
    }

    fun guardar() {
        val estado = uiState.value
        if (!estado.puedeGuardar) return

        guardando.value = true
        viewModelScope.launch {
            val capturas = estado.animales.mapNotNull { animal ->
                val peso = estado.pesos[animal.id]?.toDoubleOrNull()
                val precio = estado.precios[animal.id]?.toDoubleOrNull()
                if (peso == null && precio == null) return@mapNotNull null
                CapturaAnimal(
                    idAnimal = animal.id,
                    pesoIngresoKg = peso,
                    precioCompra = precio
                )
            }

            when (val resultado = completarCaptura(idCompra, capturas)) {
                is Resultado.Exito -> {
                    guardado.value = true
                    mensaje.value = "Lote guardado"
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            guardando.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    /** Se consume el aviso de guardado para que no vuelva a navegar. */
    fun consumirGuardado() {
        guardado.value = false
    }

    private fun escribir(idAnimal: String, valor: String) {
        val estado = uiState.value
        val destino = if (estado.columna == ColumnaCaptura.PESOS) pesos else precios
        val base = if (estado.columna == ColumnaCaptura.PESOS) estado.pesos else estado.precios
        destino.value = if (estado.mismoValorParaTodos) {
            estado.animales.associate { it.id to valor }
        } else {
            base + (idAnimal to valor)
        }
    }

    private data class Edicion(
        val pesos: Map<String, String>,
        val precios: Map<String, String>,
        val idActivo: String?,
        val mismoValor: Boolean
    )

    private data class Proceso(
        val guardando: Boolean,
        val guardado: Boolean,
        val mensaje: String?
    )

    companion object {
        private const val MAXIMO_DIGITOS = 7

        fun fabrica(container: AppContainer, idCompra: String): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    CapturaLoteViewModel(
                        idCompra = idCompra,
                        completarCaptura = container.completarCapturaLote,
                        obtenerCompra = container.obtenerCompraConAnimales
                    )
                }
            }
    }
}

private fun CompraConAnimales?.pesosGuardados(): Map<String, String> =
    this?.animales.orEmpty()
        .mapNotNull { animal -> animal.pesoIngreso?.let { animal.id to formatearNumero(it) } }
        .toMap()

private fun CompraConAnimales?.preciosGuardados(): Map<String, String> =
    this?.animales.orEmpty()
        .mapNotNull { animal -> animal.precioCompra?.let { animal.id to formatearNumero(it) } }
        .toMap()

/** Sin decimales cuando es entero: en la casilla se lee "280", no "280.0". */
private fun formatearNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()
