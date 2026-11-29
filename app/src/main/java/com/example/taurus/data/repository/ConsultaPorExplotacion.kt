package com.example.taurus.data.repository

import com.example.taurus.core.sesion.SesionActiva
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/*
 * Utilidades comunes a los repositorios: acotan una consulta a la explotacion
 * activa y traducen la lista de entidades a dominio.
 *
 * Mientras no hay explotacion activa se emite el valor vacio en lugar de no
 * emitir nada, para que la UI muestre su estado vacio y no se quede cargando.
 */

@OptIn(ExperimentalCoroutinesApi::class)
internal fun <E, D> SesionActiva.lista(
    consulta: (String) -> Flow<List<E>>,
    aDominio: (E) -> D
): Flow<List<D>> =
    idExplotacion.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else consulta(id).map { filas -> filas.map(aDominio) }
    }

@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> SesionActiva.valor(
    consulta: (String) -> Flow<T>,
    porDefecto: T
): Flow<T> =
    idExplotacion.flatMapLatest { id ->
        if (id == null) flowOf(porDefecto) else consulta(id)
    }

/** Id de la explotacion activa; falla si todavia no se ha resuelto. */
internal fun SesionActiva.idActivoObligatorio(): String =
    idExplotacion.value ?: error("No hay una explotacion activa en la sesion")
