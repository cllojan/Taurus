package com.example.taurus.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Escala tipografica del sistema de diseño de Taurus (design/design.md).
 *
 * Dos reglas mandan sobre el resto:
 *
 *  - **Nada por debajo de 15sp, y el cuerpo nunca por debajo de 17sp.** Se lee
 *    de pie, bajo sol directo. Texto de 12 o 13sp es de las cosas que hacen
 *    inservible una app de campo.
 *  - **Cifras tabulares siempre.** Una columna de pesos tiene que alinearse: si
 *    el "1" ocupa menos que el "8", los kilos bailan de fila en fila y la lista
 *    deja de leerse de un vistazo.
 *
 * La familia es Inter, o Roboto Flex si no esta. Mientras no se agregue el
 * recurso de fuente se usa la sans del sistema, que en Android es Roboto: es
 * justamente la alternativa que el sistema de diseño admite.
 */
private val FamiliaTaurus = FontFamily.SansSerif

/** Cifras de ancho fijo. Se aplica a todo lo que muestre numeros en columna. */
private const val CIFRAS_TABULARES = "tnum"

val Typography = Typography(
    // Numero protagonista: el peso en la balanza, el total de una venta.
    displayLarge = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 44.sp, lineHeight = 52.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),
    displayMedium = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 44.sp, lineHeight = 52.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),
    displaySmall = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 32.sp, lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold
    ),

    // Titulo de pantalla, grande; se contrae al desplazar.
    headlineLarge = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 32.sp, lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold
    ),
    headlineMedium = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 24.sp, lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),
    // Titulo de pantalla contraido.
    headlineSmall = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold
    ),

    titleLarge = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 20.sp, lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold
    ),
    // Titulo de tarjeta o fila, y el dato numerico de la derecha.
    titleMedium = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),
    titleSmall = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),

    // Cuerpo. Interlineado 1.4 en texto corrido.
    bodyLarge = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    // Secundario. El piso del sistema: por debajo de esto no hay nada.
    bodySmall = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 15.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),

    // Etiqueta de boton.
    labelLarge = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    ),
    // Etiqueta de chip o pestaña.
    labelMedium = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 15.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 15.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    )
)

/**
 * Estilos fuera de la escala de Material.
 *
 * Son los del dato protagonista, que es el principio del sistema: **el dato
 * manda y la interfaz desaparece**.
 */
object TipografiaTaurus {
    /** Lectura de balanza a pantalla completa: 44sp, el numero mas grande. */
    val balanza = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 44.sp, lineHeight = 52.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Cifra de una tarjeta de total. */
    val cifra = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 44.sp, lineHeight = 52.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Identificador dentro de una fila: apodo, codigo, arete. */
    val identificador = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    )

    /** Entrada de datos en campos de arete y kilogramos. */
    val entrada = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal, fontFeatureSettings = CIFRAS_TABULARES
    )

    /**
     * Rotulo de un dato.
     *
     * Ya no va en mayusculas ni en negrita: en el sistema nuevo lo secundario
     * se distingue por el **color**, no por gritar. Un rotulo en mayuscula
     * sostenida compite con el dato que esta rotulando.
     */
    val rotuloDato = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 15.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    )

    /** Valor de dato dentro de una tarjeta. */
    val valorDato = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Tecla del teclado numerico propio. */
    val tecla = TextStyle(
        fontFamily = FamiliaTaurus, fontSize = 24.sp, lineHeight = 32.sp,
        fontWeight = FontWeight.Medium, fontFeatureSettings = CIFRAS_TABULARES
    )
}
