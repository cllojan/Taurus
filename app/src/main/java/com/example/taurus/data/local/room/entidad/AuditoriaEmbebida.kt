package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import java.time.Instant

/**
 * Columnas `creado_en` / `actualizado_en`, presentes en las 31 tablas.
 *
 * Se incrusta con `@Embedded`, asi que no crea tabla propia: cada entidad que
 * la declara obtiene esas dos columnas con su nombre del esquema.
 */
data class AuditoriaEmbebida(
    @ColumnInfo(name = "creado_en") val creadoEn: Instant,
    @ColumnInfo(name = "actualizado_en") val actualizadoEn: Instant
)
