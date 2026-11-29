package com.example.taurus.data.local.room

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate

/**
 * Conversores de los tipos de java.time que usan las entidades.
 *
 * - [LocalDate] se guarda como dia epoch (INTEGER): ordena y compara en SQL
 *   igual que la fecha, sin depender del formato de texto.
 * - [Instant] se guarda como milisegundos epoch (INTEGER), que es lo que
 *   corresponde a un `timestamp` de PostgreSQL.
 *
 * Las enumeraciones NO se convierten aqui a proposito: las entidades guardan el
 * texto tal cual lo tiene el esquema y la traduccion a enum ocurre en los
 * mapeadores, para que la capa de datos sea un reflejo literal de las tablas.
 */
class Conversores {

    @TypeConverter
    fun fechaDesdeEpoch(dias: Long?): LocalDate? = dias?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun fechaAEpoch(fecha: LocalDate?): Long? = fecha?.toEpochDay()

    @TypeConverter
    fun instanteDesdeMillis(millis: Long?): Instant? = millis?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun instanteAMillis(instante: Instant?): Long? = instante?.toEpochMilli()
}
