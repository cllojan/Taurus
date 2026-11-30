package com.example.taurus.domain.usecase.animal

import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.PasoPorEtapa
import com.example.taurus.domain.model.PotreroConFinca
import java.time.LocalDate

/**
 * Por que etapas paso un animal: Desarrollo, Engorde, y en que orden.
 *
 * ## Se DERIVA, no se registra
 *
 * No hay operacion de "pasar a engorde" ni columna que lo diga. Un potrero
 * pertenece a una finca y la finca es la etapa, asi que mover un animal a un
 * potrero de la otra finca **es** el pase a engorde. Toda la informacion ya
 * esta en `estancia`: potrero y fechas.
 *
 * Derivarlo en vez de escribir un evento tiene una ventaja que no es de estilo:
 * **funciona hacia atras**. Los animales que ya estan en la base -- incluido el
 * torete que debia estar en desarrollo y se paso toda su vida en engorde --
 * aparecen con su historial completo desde el primer dia. Un registro escrito
 * en el momento del traslado solo serviria para los traslados futuros, y
 * justamente los casos que interesa descubrir son los viejos.
 *
 * Ademas no puede desincronizarse: si una estancia se corrige o se anula, la
 * etapa se corrige con ella. Un evento escrito aparte seguiria diciendo lo que
 * dijo el dia que se escribio.
 *
 * ## Tramos, no estancias
 *
 * Las estancias seguidas en la misma finca se juntan en un tramo. Rotar entre
 * Potrero 1, 2 y 3 de Desarrollo no es cambiar de etapa tres veces: es seguir
 * en desarrollo. Lo que se quiere leer es "ocho meses en desarrollo, cuatro en
 * engorde", no la lista de potreros -- esa ya esta en el historial de potreros.
 */
internal fun historialDeEtapas(
    estancias: List<Estancia>,
    potreros: List<PotreroConFinca>,
    hoy: LocalDate = LocalDate.now()
): List<PasoPorEtapa> {
    val potreroPorId = potreros.associateBy { it.id }

    // En orden cronologico: el tramo se arma siguiendo la linea de tiempo.
    val enOrden = estancias
        .filterNot { it.anulado }
        .sortedBy { it.fechaEntrada }

    val tramos = mutableListOf<PasoPorEtapa>()
    enOrden.forEach { estancia ->
        val potrero = potreroPorId[estancia.idPotrero]
        // Un potrero borrado deja un hueco honesto en vez de inventar la finca.
        val finca = potrero?.nombreFinca ?: "Finca desconocida"
        val nombrePotrero = potrero?.nombre ?: "Potrero eliminado"

        val ultimo = tramos.lastOrNull()
        if (ultimo != null && ultimo.nombreFinca == finca) {
            // Sigue en la misma etapa: se estira el tramo y se suma el potrero.
            tramos[tramos.lastIndex] = ultimo.copy(
                hasta = estancia.fechaSalida,
                potreros = ultimo.potreros + nombrePotrero
            )
        } else {
            tramos += PasoPorEtapa(
                nombreFinca = finca,
                desde = estancia.fechaEntrada,
                hasta = estancia.fechaSalida,
                potreros = listOf(nombrePotrero),
                hoy = hoy
            )
        }
    }
    return tramos
}
