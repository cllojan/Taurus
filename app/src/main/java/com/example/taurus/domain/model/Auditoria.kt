package com.example.taurus.domain.model

import java.time.Instant

/**
 * Columnas `creado_en` / `actualizado_en` que llevan las 31 relaciones del
 * modelo. Se agrupan aqui para no repetirlas en cada entidad.
 *
 * `creado_por` NO va aqui: es una clave ajena a `personal` y solo existe en
 * parte de las relaciones, asi que cada entidad la declara cuando le toca.
 */
data class Auditoria(
    val creadoEn: Instant = Instant.now(),
    val actualizadoEn: Instant = Instant.now()
) {
    /** Marca la fila como modificada ahora, conservando la fecha de creacion. */
    fun tocar(ahora: Instant = Instant.now()): Auditoria = copy(actualizadoEn = ahora)
}
