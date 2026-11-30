package com.example.taurus.ui.feature.ventas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.usecase.explotacion.ObtenerUnidadPesoUseCase
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.Cliente
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.usecase.animal.ObtenerAnimalesConMetricasUseCase
import com.example.taurus.domain.usecase.tercero.ObtenerTercerosUseCase
import com.example.taurus.domain.usecase.venta.BorradorVenta
import com.example.taurus.domain.usecase.venta.CalcularCuentaVentaUseCase
import com.example.taurus.domain.usecase.venta.CuentaVenta
import com.example.taurus.domain.usecase.venta.LineaVenta
import com.example.taurus.domain.usecase.venta.RegistrarVentaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NuevaVentaUiState(
    /**
     * Unidad en que se teclea el peso. Lo guardado son kilogramos: si la finca
     * dice arrobas, lo escrito se convierte antes de guardar.
     */
    val unidad: UnidadPeso = UnidadPeso.KILOGRAMO,
    val cargando: Boolean = true,
    val clientes: List<Cliente> = emptyList(),
    val idCliente: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val modalidadPrecio: ModalidadPrecio = ModalidadPrecio.POR_KILO,
    /** Precio por kilo acordado, para la modalidad por kilo. */
    val precioPorKilo: String = "",
    /** Monto total cerrado, para la modalidad precio del lote. */
    val montoLote: String = "",
    /**
     * Como se pesaron los animales de esta venta.
     *
     * Va en la cabecera y no por animal porque la forma de pesar es la misma
     * para todo el grupo: o se usa la bascula del comprador, o la de la finca,
     * o se calcula a ojo. Al guardar se copia a cada linea, que es donde el
     * esquema lo pide (`venta_animal.metodo_peso`).
     *
     * Opcional. Sin elegir queda vacio, que es la verdad cuando nadie lo
     * declaro -- antes se guardaba "bascula" por defecto y eso era mentira en
     * una finca que todavia pesa a ojo.
     */
    val metodoPeso: MetodoPeso? = null,
    /**
     * Nota libre de la venta: lo que no se calcula, se lee.
     *
     * Es donde queda constancia de como se cerro el trato: "se peso hoy a los
     * toros antes de vender", "el comprador peso en su bascula cada animal",
     * "regateo el peso de dos". El peso facturado dice cuanto se cobro; esta
     * nota dice por que.
     */
    val observaciones: String = "",
    val candidatos: List<AnimalConMetricas> = emptyList(),
    val seleccionados: Set<String> = emptySet(),
    /** Peso de salida por animal: el que se factura. */
    val pesos: Map<String, String> = emptyMap(),
    /**
     * Precio cerrado de cada animal, solo en la modalidad por animal.
     *
     * Va por animal y no como un precio unico porque en un mismo grupo cada
     * cabeza se negocia aparte -- igual que en la compra, donde dentro del
     * mismo lote cada animal suele tener un precio distinto.
     */
    val precios: Map<String, String> = emptyMap(),
    /**
     * La cuenta de la venta, ya repartida por el dominio.
     *
     * Llega calculada en vez de derivarse aqui: el reparto es aritmetica de
     * plata y su sitio es la capa de dominio.
     */
    val cuenta: CuentaVenta = CuentaVenta(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    /**
     * Un animal en periodo de retiro NO se puede vender: su carne todavia no
     * puede ir a faena. El esquema lo bloquea con `fn_validar_retiro_venta`;
     * aqui se atenua la fila para que no se intente.
     */
    fun bloqueado(item: AnimalConMetricas): Boolean = item.enPeriodoRetiro

    val vendibles: List<AnimalConMetricas> get() = candidatos.filterNot { bloqueado(it) }

    fun pesoDe(idAnimal: String): String = pesos[idAnimal].orEmpty()

    fun precioDe(idAnimal: String): String = precios[idAnimal].orEmpty()

    /** Precio cerrado de un animal, si se tecleo. */
    fun precioAnimalDe(idAnimal: String): Double? =
        precios[idAnimal]?.replace(',', '.')?.toDoubleOrNull()

    /**
     * Peso facturado efectivo, EN KILOGRAMOS: el tecleado -- que viene en la
     * unidad de la finca y se convierte -- o, si no se tecleo, el ultimo pesaje
     * conocido, que ya esta en kilogramos.
     *
     * Rellenar con el ultimo peso conocido es regla de PANTALLA, no de negocio:
     * ahorra teclear cuando no hubo regateo. Por eso vive aqui y lo que viaja al
     * dominio es un peso ya resuelto.
     */
    fun pesoEfectivo(item: AnimalConMetricas): Double? =
        pesos[item.animal.id]?.let { unidad.texto(it) }
            ?: item.pesoActualKg.takeIf { it > 0 }

    val precioKg: Double? get() = precioPorKilo.replace(',', '.').toDoubleOrNull()

    /**
     * Los numeros de la venta tal como estan tecleados.
     *
     * El ViewModel los junta; **no los calcula**. El reparto entre animales lo
     * hace [CalcularCuentaVentaUseCase], que es puro y esta probado: de aqui
     * salieron dos defectos reales cuando la aritmetica vivia en esta clase.
     */
    val borrador: BorradorVenta
        get() = BorradorVenta(
            modalidadPrecio = modalidadPrecio,
            lineas = candidatos
                .filter { it.animal.id in seleccionados }
                .map {
                    LineaVenta(
                        idAnimal = it.animal.id,
                        pesoKg = pesoEfectivo(it),
                        precioAnimal = precioAnimalDe(it.animal.id)
                    )
                },
            precioPorKilo = precioKg,
            montoLote = montoLote.replace(',', '.').toDoubleOrNull()
        )

    val pesoTotal: Double get() = cuenta.pesoTotal

    val montoTotal: Double get() = cuenta.montoTotal

    val pidePrecioKg: Boolean get() = modalidadPrecio == ModalidadPrecio.POR_KILO
    val pideMontoLote: Boolean get() = modalidadPrecio == ModalidadPrecio.PRECIO_LOTE

    /** En la modalidad por animal el precio se teclea en la fila de cada uno. */
    val pidePrecioPorAnimal: Boolean get() = modalidadPrecio == ModalidadPrecio.POR_ANIMAL

    /** Animales marcados a los que todavia les falta el precio. */
    val sinPrecio: Int get() = cuenta.sinPrecio

    val resumen: String
        get() = buildString {
            append("${seleccionados.size} animales")
            // El peso total esta en kilogramos; se escribe en la unidad de
            // la finca, como el resto de la pantalla.
            if (pesoTotal > 0) append(" · " + unidad.formatear(pesoTotal, decimales = 0))
            if (montoTotal > 0) append(" · $${"%.2f".format(montoTotal)}")
        }

    /**
     * Si la venta se puede guardar.
     *
     * Lo decide la cuenta, no esta clase: `completa` ya exige animales, peso,
     * monto y que no falte ningun precio. Aqui solo se suma lo que es de la
     * pantalla -- que no haya un guardado en curso -- y la unica regla que
     * depende de un campo visible, el precio por kilo.
     */
    val puedeGuardar: Boolean
        get() = !guardando &&
            cuenta.completa &&
            (!pidePrecioKg || (precioKg ?: 0.0) > 0)

    val hayClientes: Boolean get() = clientes.isNotEmpty()

    val metodosPeso: List<MetodoPeso> get() = MetodoPeso.entries
}

/**
 * Registro de una venta de animales.
 *
 * Se vende a un **tercero**: casi siempre un comerciante, rara vez directo al
 * camal. Por eso el cliente es el primer campo y es opcional en el esquema,
 * pero en la practica siempre se sabe a quien se le vendio.
 *
 * ## El grupo de venta se arma aqui
 *
 * Una venta mezcla animales de distintos lotes de compra, segun cuales esten
 * listos. No es el lote con el que entraron ni el potrero en que andan: es una
 * tercera agrupacion que nace en esta pantalla. Por eso la lista parte del hato
 * completo y no de un potrero.
 */
class NuevaVentaViewModel(
    private val registrarVenta: RegistrarVentaUseCase,
    private val calcularCuenta: CalcularCuentaVentaUseCase,
    obtenerUnidadPeso: ObtenerUnidadPesoUseCase,
    obtenerAnimales: ObtenerAnimalesConMetricasUseCase,
    obtenerTerceros: ObtenerTercerosUseCase
) : ViewModel() {

    private val idCliente = MutableStateFlow<String?>(null)
    private val modalidad = MutableStateFlow(ModalidadPrecio.POR_KILO)
    private val precioKilo = MutableStateFlow("")
    private val montoLote = MutableStateFlow("")
    private val metodoPeso = MutableStateFlow<MetodoPeso?>(null)
    private val observaciones = MutableStateFlow("")
    private val seleccionados = MutableStateFlow<Set<String>>(emptySet())
    private val pesos = MutableStateFlow<Map<String, String>>(emptyMap())
    private val precios = MutableStateFlow<Map<String, String>>(emptyMap())
    private val guardando = MutableStateFlow(false)
    private val guardado = MutableStateFlow(false)
    private val mensaje = MutableStateFlow<String?>(null)

    // `combine` llega hasta cinco flujos: el metodo de peso y la nota viajan
    // emparejados en el quinto.
    private val constancia = combine(metodoPeso, observaciones) { metodo, nota -> metodo to nota }

    private val cabecera =
        combine(idCliente, modalidad, precioKilo, montoLote, constancia) { c, m, p, l, (met, nota) ->
            Cabecera(c, m, p, l, met, nota)
        }

    private val seleccion =
        combine(seleccionados, pesos, precios, obtenerUnidadPeso()) { marcados, p, pr, unidadPeso ->
            Seleccion(marcados, p, pr, unidadPeso)
        }

    private val proceso = combine(guardando, guardado, mensaje) { g, ok, aviso ->
        Triple(g, ok, aviso)
    }

    val uiState: StateFlow<NuevaVentaUiState> =
        combine(
            obtenerAnimales(),
            obtenerTerceros.clientes(),
            cabecera,
            seleccion,
            proceso
        ) { animales, clientes, cab, sel, (enCurso, listo, aviso) ->
            val enFinca = animales.filter { it.animal.sigueEnFinca }
            val base = NuevaVentaUiState(
                cargando = false,
                clientes = clientes,
                idCliente = cab.idCliente,
                modalidadPrecio = cab.modalidad,
                precioPorKilo = cab.precioKilo,
                montoLote = cab.montoLote,
                metodoPeso = cab.metodoPeso,
                observaciones = cab.observaciones,
                candidatos = enFinca,
                seleccionados = sel.marcados,
                pesos = sel.pesos,
                precios = sel.precios,
                unidad = sel.unidad,
                guardando = enCurso,
                guardado = listo,
                mensaje = aviso
            )
            // El borrador se arma con el estado ya poblado y la cuenta se pide
            // al dominio: asi la pantalla nunca ve un total que calculo ella.
            base.copy(cuenta = calcularCuenta(base.borrador))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NuevaVentaUiState()
        )

    fun onClienteCambiado(id: String) {
        idCliente.value = id
    }

    fun onModalidadCambiada(nueva: ModalidadPrecio) {
        modalidad.value = nueva
    }

    fun onPrecioKiloCambiado(valor: String) {
        precioKilo.value = valor
    }

    fun onMontoLoteCambiado(valor: String) {
        montoLote.value = valor
    }

    fun onMetodoPesoCambiado(metodo: MetodoPeso) {
        metodoPeso.value = metodo
    }

    fun onObservacionesCambiadas(texto: String) {
        observaciones.value = texto
    }

    fun onMarcar(idAnimal: String, marcado: Boolean) {
        seleccionados.value = if (marcado) {
            seleccionados.value + idAnimal
        } else {
            seleccionados.value - idAnimal
        }
    }

    fun onPesoCambiado(idAnimal: String, valor: String) {
        pesos.value = pesos.value + (idAnimal to valor)
    }

    fun onPrecioAnimalCambiado(idAnimal: String, valor: String) {
        precios.value = precios.value + (idAnimal to valor)
    }

    fun guardar() {
        val estado = uiState.value
        if (!estado.puedeGuardar) return

        guardando.value = true
        viewModelScope.launch {
            val resultado = registrarVenta(
                borrador = estado.borrador,
                idCliente = estado.idCliente,
                fecha = estado.fecha,
                metodoPeso = estado.metodoPeso,
                observaciones = estado.observaciones
            )
            when (resultado) {
                is Resultado.Exito -> {
                    guardado.value = true
                    mensaje.value =
                        "Venta de ${estado.cuenta.cantidadAnimales} animales registrada"
                }

                is Resultado.Error -> mensaje.value = resultado.mensaje
            }
            guardando.value = false
        }
    }

    fun consumirMensaje() {
        mensaje.value = null
    }

    private data class Cabecera(
        val idCliente: String?,
        val modalidad: ModalidadPrecio,
        val precioKilo: String,
        val montoLote: String,
        val metodoPeso: MetodoPeso?,
        val observaciones: String
    )

    private data class Seleccion(
        val marcados: Set<String>,
        val pesos: Map<String, String>,
        val precios: Map<String, String>,
        val unidad: UnidadPeso
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                NuevaVentaViewModel(
                    registrarVenta = container.registrarVenta,
                    calcularCuenta = container.calcularCuentaVenta,
                    obtenerUnidadPeso = container.obtenerUnidadPeso,
                    obtenerAnimales = container.obtenerAnimalesConMetricas,
                    obtenerTerceros = container.obtenerTerceros
                )
            }
        }
    }
}
