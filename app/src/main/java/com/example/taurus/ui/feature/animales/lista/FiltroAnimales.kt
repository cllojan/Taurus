package com.example.taurus.ui.feature.animales.lista

import com.example.taurus.domain.model.AnimalConMetricas

/**
 * Chips de filtro de la lista de animales.
 *
 * Es un concepto de **presentacion**, no de persistencia, y por eso vive en la
 * capa de UI. Antes los chips se generaban iterando `EstadoAnimal`, el tipo
 * enumerado de la columna `animal.estado`, con dos consecuencias:
 *
 * - La pantalla ofrecia los valores del ciclo de vida de la fila ("Vendido",
 *   "Muerto", "Descartado"), que no son las preguntas que alguien se hace en el
 *   corral.
 * - Cualquier cambio en el vocabulario de la base de datos cambiaba la
 *   interfaz, y al reves: el esquema quedaba atado a lo que la pantalla quiere
 *   mostrar.
 *
 * Lo que el operario pregunta son las cuatro de abajo, y ninguna coincide con
 * un valor de `estado`: dos son datos derivados ([EN_RETIRO], [LISTOS]) y las
 * otras dos son agrupaciones de varios estados.
 *
 * Cada filtro se define por un predicado sobre el modelo de dominio: la UI
 * decide QUE preguntar, el dominio sabe COMO responderlo.
 */
enum class FiltroAnimales(val etiqueta: String) {
    EN_EL_HATO("En el hato") {
        override fun aplica(item: AnimalConMetricas) = item.animal.sigueEnFinca
    },
    EN_RETIRO("En retiro") {
        override fun aplica(item: AnimalConMetricas) = item.enPeriodoRetiro
    },
    LISTOS("Listos para venta") {
        override fun aplica(item: AnimalConMetricas) = item.listoParaVenta
    },
    YA_SALIERON("Ya salieron") {
        override fun aplica(item: AnimalConMetricas) = !item.animal.sigueEnFinca
    };

    abstract fun aplica(item: AnimalConMetricas): Boolean
}
