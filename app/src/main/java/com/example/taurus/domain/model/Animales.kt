package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.LocalDate

/*
 * Seccion 4 de MODELO-RELACIONAL.md: ANIMALES Y TRAZABILIDAD.
 *
 * El hilo de trazabilidad de un animal es: [Compra] (como entro) -> [Animal]
 * (quien es) -> [Estancia] (donde ha estado) -> [Pesaje] / [EventoAnimal]
 * (que le ha pasado) -> [BajaAnimal] o VentaAnimal (como salio).
 */

/**
 * `compra`: cabecera de una compra de animales a un [Proveedor].
 *
 * Es una cabecera sin tabla de detalle: los animales adquiridos apuntan a ella
 * mediante `animal.id_compra`, de modo que [cantidadAnimales], [pesoTotal] y
 * [montoTotal] son los valores negociados y pueden compararse con la suma real
 * de los animales registrados.
 */
data class Compra(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idProveedor: String? = null,
    val fecha: LocalDate,
    val modalidadPrecio: ModalidadPrecio? = null,
    val cantidadAnimales: Int? = null,
    val pesoTotal: Double? = null,
    val montoTotal: Double? = null,
    /**
     * Precio por kilo ACORDADO con el proveedor, solo en
     * [ModalidadPrecio.POR_KILO]. Se cierra el trato antes de pesar, asi que
     * no se puede derivar de [montoTotal] y [pesoTotal], que estan vacios
     * hasta que hay pesos.
     */
    val precioAcordadoKg: Double? = null,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Precio por kilo efectivo de la compra, si hay peso y monto. */
    val precioPorKg: Double?
        get() = if (pesoTotal != null && pesoTotal > 0.0 && montoTotal != null) {
            montoTotal / pesoTotal
        } else {
            null
        }
}

/**
 * `animal`: la entidad central del modelo.
 *
 * Identificacion: [codigoInterno] es obligatorio y unico dentro de la
 * explotacion; [arete], [marca], [apodo] y [chip] son identificadores
 * alternativos opcionales ([arete] tambien unico cuando esta presente).
 *
 * Genealogia: [idMadre] e [idPadre] son claves ajenas recursivas a esta misma
 * relacion, asi que un animal nacido en la finca queda enlazado a sus padres.
 *
 * Salida: [estado] dice si sigue en la finca; [fechaSalida] y [motivoSalida]
 * son el resumen desnormalizado de la [BajaAnimal] o la VentaAnimal que lo
 * saco del inventario.
 */
data class Animal(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val codigoInterno: String,
    val arete: String? = null,
    val marca: String? = null,
    val apodo: String? = null,
    val chip: String? = null,
    val idRaza: String? = null,
    val idCompra: String? = null,
    val idMadre: String? = null,
    val idPadre: String? = null,
    val sexo: Sexo,
    val fechaNacimiento: LocalDate? = null,
    val edadEstimadaIngresoMeses: Int? = null,
    val origen: OrigenAnimal? = null,
    val fechaIngreso: LocalDate,
    val pesoIngreso: Double? = null,
    /** Peso al que se decide vender. Es el criterio con el que se saca al
     * animal del hato, y de el se derivan "listo para venta" y los dias que
     * le faltan; no existe un campo que alguien marque a mano. */
    val pesoMetaKg: Double? = null,
    val precioCompra: Double? = null,
    val estado: EstadoAnimal = EstadoAnimal.ACTIVO,
    val fechaSalida: LocalDate? = null,
    val motivoSalida: String? = null,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Como se nombra el animal en pantalla, de lo mas humano a lo mas tecnico. */
    val etiquetaVisible: String
        get() = apodo?.takeIf { it.isNotBlank() }
            ?: arete?.takeIf { it.isNotBlank() }
            ?: codigoInterno

    val sigueEnFinca: Boolean get() = estado.estaEnFinca

    /**
     * Edad en meses a [hoy]. Usa [fechaNacimiento] si se conoce; si no, parte de
     * [edadEstimadaIngresoMeses] y suma los meses transcurridos desde el ingreso.
     */
    fun edadMeses(hoy: LocalDate = LocalDate.now()): Long? = when {
        fechaNacimiento != null ->
            java.time.temporal.ChronoUnit.MONTHS.between(fechaNacimiento, hoy).coerceAtLeast(0)
        edadEstimadaIngresoMeses != null ->
            edadEstimadaIngresoMeses +
                java.time.temporal.ChronoUnit.MONTHS.between(fechaIngreso, hoy).coerceAtLeast(0)
        else -> null
    }
}

/**
 * `estancia`: periodo en que un [Animal] estuvo en un [Potrero].
 *
 * Es la relacion que sustituye la idea de "lote": la ubicacion de un animal no
 * es un atributo suyo sino un historial, y la estancia abierta
 * ([fechaSalida] nula) es su potrero actual.
 */
data class Estancia(
    val id: String = nuevoId(),
    val idAnimal: String,
    val idPotrero: String,
    val idPersonal: String? = null,
    val fechaEntrada: LocalDate,
    val fechaSalida: LocalDate? = null,
    val motivo: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** El animal sigue en este potrero. */
    val estaAbierta: Boolean get() = fechaSalida == null && !anulado

    fun diasDeEstancia(hoy: LocalDate = LocalDate.now()): Long =
        java.time.temporal.ChronoUnit.DAYS
            .between(fechaEntrada, fechaSalida ?: hoy)
            .coerceAtLeast(0)
}

/**
 * `pesaje`: peso de un [Animal] en una fecha. Base del calculo de la GDP.
 * Clave candidata: (idAnimal, fecha), un pesaje por animal y dia.
 */
data class Pesaje(
    val id: String = nuevoId(),
    val idAnimal: String,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val pesoKg: Double,
    val metodo: MetodoPeso? = null,
    val condicionCorporal: Double? = null,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `evento_animal`: evento de manejo registrado sobre un animal, tipificado por
 * el catalogo [TipoEvento]. Lo sanitario con medicamento va en [Tratamiento];
 * aqui entra todo lo demas (traslados, revisiones, marcaje...).
 */
data class EventoAnimal(
    val id: String = nuevoId(),
    val idAnimal: String,
    val idTipoEvento: String,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val observaciones: String? = null,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `baja_animal`: salida de un animal del inventario por una causa distinta de
 * la venta. Clave candidata: [idAnimal], porque un animal se da de baja una
 * sola vez.
 */
data class BajaAnimal(
    val id: String = nuevoId(),
    val idAnimal: String,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val motivo: MotivoBaja,
    val causaProbable: String? = null,
    val pesoEstimado: Double? = null,
    val observaciones: String? = null,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)
