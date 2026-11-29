package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId

/*
 * Seccion 3 de MODELO-RELACIONAL.md: TERCEROS.
 *
 * [Proveedor] y [Cliente] tienen la misma forma pero son relaciones distintas a
 * proposito: a un proveedor se le compran animales e insumos, a un cliente se
 * le venden animales, y el esquema no permite confundir ambos roles.
 */

/** `proveedor`: de quien se compran animales ([Compra]) e insumos ([CompraInsumo]). */
data class Proveedor(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val nombre: String,
    val ruc: String? = null,
    val tipo: String? = null,
    val telefono: String? = null,
    val ubicacion: String? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/** `cliente`: a quien se le venden los animales ([Venta]). */
data class Cliente(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val nombre: String,
    val ruc: String? = null,
    val tipo: String? = null,
    val telefono: String? = null,
    val ubicacion: String? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)
