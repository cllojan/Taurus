package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.LocalDate

/*
 * Seccion 7 de MODELO-RELACIONAL.md: COMERCIAL Y COSTOS.
 */

/**
 * `venta`: cabecera de una venta a un [Cliente]. Los animales vendidos van en
 * [VentaAnimal], asi que una venta puede llevar varias cabezas en una sola
 * factura.
 */
data class Venta(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idCliente: String? = null,
    val fecha: LocalDate,
    val modalidadPrecio: ModalidadPrecio? = null,
    val cantidadAnimales: Int? = null,
    val pesoTotal: Double? = null,
    val montoTotal: Double? = null,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Precio por kilo efectivo de la venta, si hay peso y monto. */
    val precioPorKg: Double?
        get() = if (pesoTotal != null && pesoTotal > 0.0 && montoTotal != null) {
            montoTotal / pesoTotal
        } else {
            null
        }
}

/**
 * `venta_animal`: detalle de una [Venta], un animal por fila.
 *
 * Clave candidata: [idAnimal], porque un animal se vende una sola vez. Es la
 * contraparte comercial de [BajaAnimal]: entre las dos cubren todas las salidas
 * del inventario.
 */
data class VentaAnimal(
    val id: String = nuevoId(),
    val idVenta: String,
    val idAnimal: String,
    val pesoVenta: Double? = null,
    val metodoPeso: MetodoPeso? = null,
    val precioKg: Double? = null,
    val subtotal: Double? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Subtotal almacenado o, si falta, el calculado desde peso y precio. */
    val subtotalEfectivo: Double?
        get() = subtotal ?: if (pesoVenta != null && precioKg != null) pesoVenta * precioKg else null
}

/**
 * `costo`: gasto de la explotacion que no pasa por el almacen de insumos
 * (jornales, combustible, arriendos...), clasificado por [CategoriaCosto].
 *
 * Con [idFinca] se imputa a un predio concreto; nulo, es un costo general de la
 * explotacion.
 */
data class Costo(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idFinca: String? = null,
    val idCategoriaCosto: String? = null,
    val fecha: LocalDate,
    val descripcion: String? = null,
    val monto: Double,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)
