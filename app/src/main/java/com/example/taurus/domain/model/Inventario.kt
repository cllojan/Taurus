package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.LocalDate

/*
 * Seccion 6 de MODELO-RELACIONAL.md: INSUMOS, INVENTARIO Y ALIMENTACION.
 *
 * El stock de un [Insumo] no se guarda como atributo: es la suma de los
 * [MovimientoInventario], que son el libro mayor del almacen. Cada movimiento
 * apunta a su origen ([CompraInsumoDetalle] para las entradas,
 * [TratamientoDetalle] o [Suministro] para las salidas), de modo que todo
 * cambio de stock es trazable hasta el documento que lo provoco.
 */

/**
 * `insumo`: producto de almacen (medicamento, alimento, sal mineral...).
 *
 * [diasRetiroCarne] es el periodo de retiro del producto y alimenta el calculo
 * de la fecha de fin de retiro del [Tratamiento]. [stockMinimo] sirve para
 * avisar de reposicion comparandolo con el stock calculado.
 */
data class Insumo(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idTipoInsumo: String? = null,
    val nombre: String,
    val principioActivo: String? = null,
    val unidadMedida: String,
    val presentacion: String? = null,
    val stockMinimo: Double? = null,
    val diasRetiroCarne: Int? = null,
    val requiereReceta: Boolean = false,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/** `compra_insumo`: cabecera de una compra de insumos a un [Proveedor]. */
data class CompraInsumo(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idProveedor: String? = null,
    val fecha: LocalDate,
    val montoTotal: Double? = null,
    val numeroFactura: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `compra_insumo_detalle`: linea de una [CompraInsumo].
 *
 * Clave candidata: (idCompraInsumo, idInsumo), un insumo no se repite en la
 * misma factura. [loteFabricante] y [fechaVencimiento] son los del fabricante y
 * permiten rastrear un producto vencido hasta los animales que lo recibieron.
 */
data class CompraInsumoDetalle(
    val id: String = nuevoId(),
    val idCompraInsumo: String,
    val idInsumo: String,
    val cantidad: Double,
    val costoUnitario: Double? = null,
    val loteFabricante: String? = null,
    val fechaVencimiento: LocalDate? = null,
    val subtotal: Double? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Subtotal almacenado o, si falta, el calculado desde cantidad y costo. */
    val subtotalEfectivo: Double?
        get() = subtotal ?: costoUnitario?.let { it * cantidad }

    fun estaVencido(hoy: LocalDate = LocalDate.now()): Boolean =
        fechaVencimiento?.isBefore(hoy) == true
}

/**
 * `movimiento_inventario`: asiento del libro de almacen.
 *
 * Las tres claves ajenas de origen son excluyentes: una entrada apunta a
 * [idCompraInsumoDetalle], y una salida a [idTratamientoDetalle] (sanidad) o a
 * [idSuministro] (alimentacion). Un [TipoMovimiento.AJUSTE] no apunta a ninguna.
 */
data class MovimientoInventario(
    val id: String = nuevoId(),
    val idInsumo: String,
    val idExplotacion: String,
    val idFinca: String? = null,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val tipo: TipoMovimiento,
    val cantidad: Double,
    val costoUnitario: Double? = null,
    val idCompraInsumoDetalle: String? = null,
    val idTratamientoDetalle: String? = null,
    val idSuministro: String? = null,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Cantidad con signo: lo que este movimiento suma o resta al stock. */
    val cantidadConSigno: Double
        get() = if (anulado) 0.0 else cantidad * tipo.signo

    /** Valor monetario del movimiento, si se conoce el costo unitario. */
    val valor: Double? get() = costoUnitario?.let { it * cantidad }
}

/**
 * `suministro`: entrega de un [Insumo] a un [Potrero], es decir la
 * alimentacion. Se registra por potrero y no por animal porque el alimento se
 * reparte al grupo; el costo por animal se reparte despues entre las
 * [Estancia] abiertas de ese potrero.
 */
data class Suministro(
    val id: String = nuevoId(),
    val idPotrero: String,
    val idInsumo: String,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val cantidad: Double,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)
