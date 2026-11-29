package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.domain.model.Pesaje

/**
 * Pesajes de un animal que cuentan para un calculo, del mas antiguo al mas
 * reciente.
 *
 * Define en un solo sitio dos reglas que se usan en todos los calculos de
 * engorde: **un pesaje anulado no cuenta** (la regla del proyecto es no borrar
 * con DELETE, asi que la fila sigue ahi) y **el orden es por fecha**, no por
 * orden de insercion -- en el campo se corrige un peso del dia anterior y se
 * sincroniza despues, asi que el orden de llegada no es el orden real.
 *
 * Estaba escrita por duplicado, en [CalcularMetricasAnimalUseCase] y dentro de
 * un ViewModel. Dos copias de la misma regla divergen en cuanto una cambie.
 */
internal fun List<Pesaje>.vigentesDe(idAnimal: String): List<Pesaje> =
    filter { it.idAnimal == idAnimal && !it.anulado }.sortedBy { it.fecha }

/** El ultimo pesaje vigente: el que define el peso actual del animal. */
internal fun List<Pesaje>.ultimoVigenteDe(idAnimal: String): Pesaje? =
    vigentesDe(idAnimal).lastOrNull()
