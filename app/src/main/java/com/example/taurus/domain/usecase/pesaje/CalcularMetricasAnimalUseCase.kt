package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.core.util.diasEntre
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Raza
import java.time.LocalDate

/**
 * Deriva las metricas de engorde de un animal a partir de sus pesajes.
 *
 * El punto de partida es el peso de ingreso en la fecha de ingreso. En el modelo
 * relacional `animal.peso_ingreso` es opcional (un animal nacido en la finca no
 * tiene peso de compra), asi que cuando falta se toma el primer pesaje como
 * medicion inicial. Si no hay ninguno de los dos, no hay ganancia que medir y
 * las metricas quedan en cero en lugar de inventar un valor.
 *
 * La GDP se divide por los dias realmente medidos (del ingreso al ultimo
 * pesaje), no por los dias en finca: dividir por dias sin bascula subestimaria
 * la ganancia.
 */
class CalcularMetricasAnimalUseCase {

    /**
     * @param animalesEnRetiro ids de los animales con un periodo de retiro en
     *   carne vigente. Llega como conjunto y no como booleano porque quien
     *   llama suele calcular el hato entero de una vez: la consulta de retiro
     *   se hace una sola vez y se reparte, en vez de una por animal.
     */
    operator fun invoke(
        animal: Animal,
        pesajes: List<Pesaje>,
        hoy: LocalDate = LocalDate.now(),
        raza: Raza? = null,
        potreroActual: Potrero? = null,
        animalesEnRetiro: Set<String> = emptySet(),
        /*
         * Meta de kilos de la explotacion: una sola para todos los animales.
         *
         * Viaja como parametro porque no es un dato del animal. **No tiene
         * valor por defecto a proposito**: con un `= null` quien llamara sin
         * pasarla compilaria igual y `listoParaVenta` saldria false para todo
         * el hato, sin un solo error. Obligarla hace que el compilador encuentre
         * cada sitio que tiene que resolver la meta.
         */
        pesoMetaKg: Double?
    ): AnimalConMetricas {
        val delAnimal = pesajes.vigentesDe(animal.id)

        val primero = delAnimal.firstOrNull()
        val ultimo = delAnimal.lastOrNull()

        val pesoBase: Double
        val fechaBase: LocalDate
        when {
            animal.pesoIngreso != null -> {
                pesoBase = animal.pesoIngreso
                fechaBase = animal.fechaIngreso
            }
            primero != null -> {
                pesoBase = primero.pesoKg
                fechaBase = primero.fecha
            }
            else -> {
                pesoBase = 0.0
                fechaBase = animal.fechaIngreso
            }
        }

        val pesoActual = ultimo?.pesoKg ?: pesoBase
        val ganancia = if (pesoBase > 0.0) pesoActual - pesoBase else 0.0
        val diasMedidos = ultimo?.let { diasEntre(fechaBase, it.fecha) } ?: 0L
        val gdp = if (diasMedidos > 0) ganancia / diasMedidos else 0.0

        // Un animal que ya salio cuenta los dias hasta su salida, no hasta hoy.
        val hasta = animal.fechaSalida ?: hoy

        return AnimalConMetricas(
            animal = animal,
            raza = raza,
            potreroActual = potreroActual,
            pesoBaseKg = pesoBase,
            pesoActualKg = pesoActual,
            fechaUltimoPesaje = ultimo?.fecha,
            gananciaTotalKg = ganancia,
            gdpKgDia = gdp,
            diasEnFinca = diasEntre(animal.fechaIngreso, hasta),
            enPeriodoRetiro = animal.id in animalesEnRetiro,
            pesoMetaKg = pesoMetaKg
        )
    }
}
