package com.example.taurus.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.taurus.R

/*
 * Escala tipografica del sistema de diseño de Taurus.
 *
 * Tres reglas mandan sobre el resto:
 *
 *  - **El cuerpo nunca baja de 17sp.** Se lee de pie, bajo sol directo. Solo
 *    los rotulos de campo llegan a 13sp, y son rotulos: nombran un dato, no
 *    son el dato.
 *  - **Cifras tabulares siempre.** Una columna de pesos tiene que alinearse: si
 *    el "1" ocupa menos que el "8", los kilos bailan de fila en fila y la lista
 *    deja de leerse de un vistazo.
 *  - **Interletraje negativo en los numeros grandes.** A 32sp y 44sp la fuente
 *    abre demasiado; sin apretarla un poco, "331 kg" parece deletreado.
 */

/**
 * Outfit, la familia del sistema de diseño: geometrica y de lineas limpias.
 *
 * Va empaquetada en `res/font`, no como fuente descargable. En el potrero no
 * hay señal, y una fuente que se baja por red es una fuente que un dia no
 * esta: la app apareceria con la sans del sistema justo donde mas se la usa.
 *
 * Los tres pesos son los tres que el sistema de diseño emplea -- 400, 500 y
 * 600 -- y ninguno mas. Pedir `Bold` devuelve el semibold: es deliberado, no
 * hay un peso 700 en la escala.
 */
private val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_semibold, FontWeight.Bold)
)

/** Cifras de ancho fijo. Se aplica a todo lo que muestre numeros en columna. */
private const val CIFRAS_TABULARES = "tnum"

val Typography = Typography(
    // Numero protagonista: la lectura de la balanza, el total de una venta.
    displayLarge = TextStyle(
        fontFamily = Outfit, fontSize = 44.sp, lineHeight = 48.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    ),
    displayMedium = TextStyle(
        fontFamily = Outfit, fontSize = 32.sp, lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    ),
    displaySmall = TextStyle(
        fontFamily = Outfit, fontSize = 32.sp, lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    ),

    // Titulo de ficha y cifra destacada dentro de ella.
    headlineLarge = TextStyle(
        fontFamily = Outfit, fontSize = 24.sp, lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp
    ),
    // Titulo de pantalla, el de la cabecera verde.
    headlineMedium = TextStyle(
        fontFamily = Outfit, fontSize = 22.sp, lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = Outfit, fontSize = 20.sp, lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp
    ),

    titleLarge = TextStyle(
        fontFamily = Outfit, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, fontFeatureSettings = CIFRAS_TABULARES
    ),
    // Titulo de fila y valor de un dato.
    titleMedium = TextStyle(
        fontFamily = Outfit, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Medium, fontFeatureSettings = CIFRAS_TABULARES
    ),
    titleSmall = TextStyle(
        fontFamily = Outfit, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Medium, fontFeatureSettings = CIFRAS_TABULARES
    ),

    // Cuerpo. El piso del sistema: por aqui no se baja.
    bodyLarge = TextStyle(
        fontFamily = Outfit, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontFamily = Outfit, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    // Secundario de una fila: el codigo bajo el apodo.
    bodySmall = TextStyle(
        fontFamily = Outfit, fontSize = 15.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),

    // Etiqueta de boton principal.
    labelLarge = TextStyle(
        fontFamily = Outfit, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    ),
    // Etiqueta de chip, pestaña y tile del bento.
    labelMedium = TextStyle(
        fontFamily = Outfit, fontSize = 14.sp, lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    ),
    // Rotulo de un dato. El unico sitio donde se baja de 14sp.
    labelSmall = TextStyle(
        fontFamily = Outfit, fontSize = 13.sp, lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    )
)

/**
 * Estilos fuera de la escala de Material.
 *
 * Son los del dato protagonista, que es el principio del sistema: **el dato
 * manda y la interfaz desaparece**.
 */
object TipografiaTaurus {
    /**
     * Lectura de balanza a pantalla completa.
     *
     * 72sp, el numero mas grande de la app, y el unico que se sale de la
     * escala: en la pantalla de pesaje el peso **es** la pantalla. Se lee con
     * el telefono en el suelo y el animal en la manga.
     */
    val balanza = TextStyle(
        fontFamily = Outfit, fontSize = 72.sp, lineHeight = 76.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Cifra de una tarjeta de total: el 44sp del resumen del hato. */
    val cifra = TextStyle(
        fontFamily = Outfit, fontSize = 44.sp, lineHeight = 48.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Cifra de una columna del resumen: tres por fila, 32sp. */
    val cifraColumna = TextStyle(
        fontFamily = Outfit, fontSize = 32.sp, lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Identificador dentro de una fila: apodo, codigo, arete. */
    val identificador = TextStyle(
        fontFamily = Outfit, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    )

    /** Entrada de datos en campos de arete y kilogramos. */
    val entrada = TextStyle(
        fontFamily = Outfit, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.Normal, fontFeatureSettings = CIFRAS_TABULARES
    )

    /**
     * Rotulo de un dato.
     *
     * Ni mayusculas ni negrita: lo secundario se distingue por el **color**, no
     * por gritar. Un rotulo en mayuscula sostenida compite con el dato que esta
     * rotulando.
     */
    val rotuloDato = TextStyle(
        fontFamily = Outfit, fontSize = 13.sp, lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    )

    /** Valor de dato dentro de una rejilla o una tarjeta. */
    val valorDato = TextStyle(
        fontFamily = Outfit, fontSize = 16.sp, lineHeight = 22.sp,
        fontWeight = FontWeight.Medium, fontFeatureSettings = CIFRAS_TABULARES
    )

    /** Tecla del teclado numerico propio. */
    val tecla = TextStyle(
        fontFamily = Outfit, fontSize = 24.sp, lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp,
        fontFeatureSettings = CIFRAS_TABULARES
    )
}
