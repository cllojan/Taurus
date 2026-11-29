package com.example.taurus.core.util

import kotlin.math.roundToInt

/** Redondea a [decimales] posiciones, evitando ruido de punto flotante en la UI. */
fun Double.redondear(decimales: Int = 2): Double {
    var factor = 1.0
    repeat(decimales) { factor *= 10 }
    return (this * factor).roundToInt() / factor
}

fun Double.kg(decimales: Int = 1): String = "${redondear(decimales)} kg"

fun Double.kgPorDia(): String = "${redondear(2)} kg/dia"

fun Double.moneda(): String = "$ ${redondear(2)}"
