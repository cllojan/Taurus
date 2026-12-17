package com.example.taurus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/*
 * Paleta del sistema de diseño de Taurus (design/taurus_sistema_de_diseno.md).
 *
 * Superficies calidas y neutras: **nunca blanco puro de fondo ni negro puro de
 * texto**. El blanco puro encandila bajo sol directo, y ademas delata una app
 * vieja. Todas las combinaciones estan verificadas a 7:1 para texto y 3:1 para
 * bordes, en los dos modos.
 *
 * El blanco si aparece, pero como *superficie mas alta*: es el relleno de la
 * tarjeta montada sobre la cabecera verde, que es justamente lo que la levanta
 * del fondo. Fondo nunca; tarjeta destacada si.
 *
 * El color SIGNIFICA algo y no se usa de adorno:
 *  - Verde: la accion principal, la cabecera y los valores en orden.
 *  - Ambar: algo que condiciona lo que se puede hacer -- un animal en periodo
 *    de retiro, un insumo cerca del minimo.
 *  - Rojo: algo bloqueado o ya roto -- stock agotado, un registro rechazado.
 *
 * Fuera de eso todo es neutro. Nada de un color por categoria ni acentos
 * nuevos inventados por pantalla.
 *
 * **Prohibido un verde palido o salvia** para texto o para rellenos con texto
 * encima: queda en 2,9:1 y es ilegible al sol. Cuando hace falta un verde
 * suave se usa `VerdeContenedor` con `SobreVerdeContenedor` encima.
 */

/*
 * ## Los cuatro tonos que no son los del documento, y por que
 *
 * El sistema de diseño dice dos cosas que no pueden ser ciertas a la vez: que
 * **el contraste minimo es 7:1 y no se negocia**, y que los valores de su tabla
 * ya estan verificados a 7:1 en los dos modos. Medidos uno por uno, cuatro
 * pares se quedan cortos:
 *
 *  - `primary` #00623A sobre el contenedor: 6,61:1
 *  - `warning` #92400E sobre el fondo: 6,73:1
 *  - `header-muted` #CFE3D7 sobre la cabecera: 5,56:1
 *  - `on-surface-variant` oscuro #A3A39C sobre su contenedor: 6,29:1
 *
 * Manda la regla, no la tabla: la regla tiene un motivo -- se lee de pie con el
 * sol de frente -- y el valor solo tiene una afirmacion. Asi que cada uno se
 * movio **un paso de luminosidad**, el minimo que cruza el 7:1, sin tocar el
 * tono: el verde sigue siendo ese verde. Los demas pares del documento quedan
 * tal cual, y los que tocan al verde y al ambar mejoran de paso (blanco sobre
 * verde pasa de 7,48:1 a 8,01:1).
 */

// --- Modo claro ---

val Fondo = Color(0xFFFAF9F6)
val Contenedor = Color(0xFFF2F1EC)

/** Superficie mas alta: la tarjeta montada y la barra inferior. */
val ContenedorAlto = Color(0xFFFFFFFF)

val Tinta = Color(0xFF1D1D1D)
val TintaSuave = Color(0xFF50504A)

val Verde = Color(0xFF005D37)
val SobreVerde = Color(0xFFFFFFFF)
val VerdeContenedor = Color(0xFFD6EADD)
val SobreVerdeContenedor = Color(0xFF06351F)

/**
 * Texto secundario **sobre la cabecera verde**: la fecha bajo el saludo.
 *
 * No sirve para nada mas. Sobre fondo claro no llega al contraste minimo, y es
 * exactamente el verde palido que el sistema de diseño prohibe para texto.
 */
val VerdeCabeceraSuave = Color(0xFFECF4EF)

val Ambar = Color(0xFF893C0D)
val AmbarContenedor = Color(0xFFFEF3C7)
val SobreAmbarContenedor = Color(0xFF7C2D12)

val Rojo = Color(0xFFA4161A)
val RojoContenedor = Color(0xFFFDE4E4)
val SobreRojoContenedor = Color(0xFF7F1D1D)

val BordeCampo = Color(0xFF8C8C84)

// --- Modo oscuro ---

val FondoOscuro = Color(0xFF15171A)
val ContenedorOscuro = Color(0xFF1F2227)

/**
 * En oscuro la superficie mas alta **no** sube de tono.
 *
 * Es lo que pide el sistema de diseño (`surface-container-lowest` repite el
 * valor de `surface-container`): de noche la jerarquia la hace la sombra y el
 * espacio, no un gris mas claro, que en pantalla oscura se lee como mancha.
 */
val ContenedorAltoOscuro = Color(0xFF1F2227)

val TintaOscuro = Color(0xFFF2F1EC)
val TintaSuaveOscuro = Color(0xFFADADA7)

val VerdeOscuro = Color(0xFF6FD39A)
val SobreVerdeOscuro = Color(0xFF06200F)
val VerdeContenedorOscuro = Color(0xFF0E3322)
val SobreVerdeContenedorOscuro = Color(0xFF6FD39A)

val AmbarOscuro = Color(0xFFFCD34D)
val SobreAmbarOscuro = Color(0xFF15171A)
val AmbarContenedorOscuro = Color(0xFF3A2A08)
val SobreAmbarContenedorOscuro = Color(0xFFFCD34D)

val RojoOscuro = Color(0xFFFCA5A5)
val SobreRojoOscuro = Color(0xFF15171A)
val RojoContenedorOscuro = Color(0xFF3A1414)
val SobreRojoContenedorOscuro = Color(0xFFFCA5A5)

val BordeCampoOscuro = Color(0xFF6C6F78)

/**
 * Los colores por su papel en el campo, no por su tono.
 *
 * Las pantallas piden "el color de advertencia" y no "ambar": el dia que el
 * ambar cambie, cambia aqui y no en veinte sitios.
 *
 * **Cada propiedad se lee del esquema activo**, no de una constante. Antes era
 * un objeto plano con los valores del modo claro incrustados, asi que en modo
 * oscuro la app pintaba texto casi negro sobre fondo casi negro en todo lo que
 * no pasara por `MaterialTheme`. Ahora la misma linea de siempre --
 * `ColoresOperativos.tinta` -- devuelve el tono que corresponde al modo, y las
 * doscientas llamadas que ya existen no cambian.
 *
 * Por eso son `@Composable`: hay que estar dentro de un `@Composable` para
 * saber en que modo se esta pintando.
 */
object ColoresOperativos {

    /** Accion principal, cabecera y valores en orden. */
    val ok: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary

    /** Texto y iconos sobre el verde: cabecera y boton principal. */
    val sobreOk: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary

    /** Condiciona lo que se puede hacer: retiro vigente, insumo bajo minimo. */
    val advertencia: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondary

    /** Bloqueado o roto: stock agotado, registro rechazado. */
    val peligro: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.error

    /** Texto principal. Nunca negro puro. */
    val tinta: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface

    /**
     * Texto secundario.
     *
     * Lo secundario se distingue por el **color**, no por achicar la letra ni
     * por gritar en mayuscula sostenida. Pasa 7:1 igual que el principal.
     */
    val tintaSuave: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

    /** Fondo de pantalla. */
    val lienzo: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface

    /** Relleno de tarjeta o contenedor. Es lo que separa, en vez de un borde. */
    val lienzoApoyo: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer

    /**
     * Superficie mas alta: la tarjeta montada sobre la cabecera y la barra
     * inferior. En claro es blanco; en oscuro repite el contenedor.
     */
    val lienzoAlto: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerLowest

    /** Fondo de lo seleccionado y de los avisos en verde. */
    val okContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primaryContainer
    val sobreOkContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimaryContainer

    val advertenciaContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondaryContainer
    val sobreAdvertenciaContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondaryContainer

    val peligroContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.errorContainer
    val sobrePeligroContenedor: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onErrorContainer

    /**
     * Texto secundario sobre la cabecera verde. Solo ahi.
     *
     * No cambia con el modo: la cabecera es verde oscuro en los dos, asi que
     * el tono que la acompaña tambien es el mismo.
     */
    val sobreOkSuave: Color
        @Composable @ReadOnlyComposable get() = VerdeCabeceraSuave

    /**
     * Borde de campo de texto. **El unico borde del sistema.**
     *
     * Las tarjetas no llevan borde: se separan por el relleno del contenedor y
     * por el espacio. Un recuadro gris alrededor de todo es de las cosas que
     * mas envejecen una interfaz.
     */
    val bordeCampo: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline

    @Deprecated(
        "Las tarjetas ya no llevan borde: se separan por relleno y espacio.",
        ReplaceWith("ColoresOperativos.bordeCampo")
    )
    val bordeSuave: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline

    @Deprecated(
        "Las tarjetas ya no llevan borde: se separan por relleno y espacio.",
        ReplaceWith("ColoresOperativos.bordeCampo")
    )
    val bordeFuerte: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
}
