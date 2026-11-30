package com.example.taurus.core.util

import kotlin.math.roundToInt

/** Redondea a [decimales] posiciones, evitando ruido de punto flotante en la UI. */
fun Double.redondear(decimales: Int = 2): Double {
    var factor = 1.0
    repeat(decimales) { factor *= 10 }
    return (this * factor).roundToInt() / factor
}

/*
 * Aqui habia `Double.kg()` y `Double.kgPorDia()`, que escribian "kg" a la fuerza.
 *
 * Se quitaron al poder elegir arrobas: con ellas vivas, cualquier pantalla
 * podia seguir mostrando kilos por descuido y nadie lo habria notado -- "340 kg"
 * se lee igual de bien que "30 @", solo que es falso. Ahora el formateo pasa por
 * [com.example.taurus.domain.model.UnidadPeso], que recibe la unidad elegida, y
 * borrarlas de aqui hizo que el compilador senalara los 21 sitios que habia que
 * cablear.
 */

fun Double.moneda(): String = "$ ${redondear(2)}"
