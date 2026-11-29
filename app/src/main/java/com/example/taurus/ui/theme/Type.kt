package com.example.taurus.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Escala tipografica de "Taurus Field OS" (Stitch).
 *
 * Dos reglas del manual de campo que explican los valores:
 *  - Piso minimo operativo: nada por debajo de 14sp, y la informacion que se
 *    lee de lejos (peso, arete, lote) nunca baja de 18sp.
 *  - Pesos solidos (500 a 800) para que el glifo no se adelgace con el brillo
 *    del sol ni se pierda en una pantalla polvorienta.
 *
 * La familia del design system es Inter. Mientras no se agregue el recurso de
 * fuente, se usa la sans-serif del sistema, que conserva metricas parecidas.
 */
private val FamiliaTaurus = FontFamily.SansSerif

val Typography = Typography(
    // headline-xl: 32/40 w800 — cifras de tablero y totales de hato
    displayLarge = TextStyle(fontFamily = FamiliaTaurus, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold),
    displayMedium = TextStyle(fontFamily = FamiliaTaurus, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold),
    displaySmall = TextStyle(fontFamily = FamiliaTaurus, fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold),
    // headline-xl-mobile: 28/36 w800
    headlineLarge = TextStyle(fontFamily = FamiliaTaurus, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold),
    // headline-lg: 24/32 w700
    headlineMedium = TextStyle(fontFamily = FamiliaTaurus, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    // headline-md: 20/28 w700
    headlineSmall = TextStyle(fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = FamiliaTaurus, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = FamiliaTaurus, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
    // body-xl / body-lg / body-md
    bodyLarge = TextStyle(fontFamily = FamiliaTaurus, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontFamily = FamiliaTaurus, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = FamiliaTaurus, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    // label-lg / label-md / label-sm
    labelLarge = TextStyle(fontFamily = FamiliaTaurus, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = FamiliaTaurus, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = FamiliaTaurus, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
)

/**
 * Estilos fuera de la escala Material, para los datos que se leen a un metro
 * de distancia mientras el operario maneja la puerta del cepo.
 */
object TipografiaTaurus {
    /** body-xl: entrada de datos en campos de arete y kilogramos. */
    val entrada = TextStyle(fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium)

    /** Numero de arete o lote dentro de una tarjeta o fila de lista. */
    val identificador = TextStyle(fontFamily = FamiliaTaurus, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)

    /** Lectura de balanza a pantalla completa. */
    val balanza = TextStyle(fontFamily = FamiliaTaurus, fontSize = 56.sp, lineHeight = 64.sp, fontWeight = FontWeight.ExtraBold)

    /** Rotulo superior de dato en reticula ("PESO ACTUAL", "GANANCIA DIARIA"). */
    val rotuloDato = TextStyle(fontFamily = FamiliaTaurus, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)

    /** Valor de dato en reticula de tarjeta. */
    val valorDato = TextStyle(fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
}
