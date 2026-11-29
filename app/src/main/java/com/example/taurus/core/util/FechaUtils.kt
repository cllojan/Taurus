package com.example.taurus.core.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val FORMATO_CORTO: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun LocalDate.formatoCorto(): String = format(FORMATO_CORTO)

fun LocalDate?.formatoCortoOGuion(): String = this?.formatoCorto() ?: "-"

/** Dias transcurridos entre dos fechas, nunca negativo. */
fun diasEntre(desde: LocalDate, hasta: LocalDate): Long =
    ChronoUnit.DAYS.between(desde, hasta).coerceAtLeast(0)

/** Edad en meses, util para clasificar animales de engorde. */
fun edadEnMeses(fechaNacimiento: LocalDate?, hoy: LocalDate = LocalDate.now()): Long? =
    fechaNacimiento?.let { ChronoUnit.MONTHS.between(it, hoy).coerceAtLeast(0) }
