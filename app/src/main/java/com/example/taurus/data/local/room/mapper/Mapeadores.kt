package com.example.taurus.data.local.room.mapper

import com.example.taurus.data.local.room.entidad.AuditoriaEmbebida
import com.example.taurus.domain.model.Auditoria
import com.example.taurus.domain.model.ValorPersistido

/*
 * Traduccion entre la capa de datos y el dominio.
 *
 * Las entidades guardan los atributos de dominio cerrado como texto, igual que
 * el esquema de PostgreSQL; el enum aparece al cruzar hacia el dominio. Asi la
 * capa de datos no impone a la base de datos ninguna restriccion que el esquema
 * real no tenga.
 */

fun AuditoriaEmbebida.aDominio(): Auditoria =
    Auditoria(creadoEn = creadoEn, actualizadoEn = actualizadoEn)

fun Auditoria.aEntidad(): AuditoriaEmbebida =
    AuditoriaEmbebida(creadoEn = creadoEn, actualizadoEn = actualizadoEn)

/** Texto con que se persiste un enum del dominio, o null si el enum es null. */
fun ValorPersistido?.texto(): String? = this?.valor

/**
 * Resuelve un enum obligatorio y falla con un mensaje legible si la fila trae un
 * valor que el dominio no conoce.
 *
 * Un fallo aqui significa que la base de datos tiene un valor fuera del dominio
 * esperado, no un error del usuario: se propaga como excepcion por el Flow y los
 * ViewModels lo muestran como estado de error en lugar de ocultarlo con un valor
 * por defecto que falsearia el dato.
 */
fun <T : Any> exigir(valor: T?, columna: String, textoLeido: String?): T =
    valor ?: error("Valor no reconocido en la columna $columna: $textoLeido")
