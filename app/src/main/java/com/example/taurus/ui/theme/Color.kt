package com.example.taurus.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * Paleta del sistema de diseño de Taurus (design/design.md).
 *
 * Superficies calidas y neutras: **nunca blanco puro ni negro puro**. El blanco
 * puro encandila bajo sol directo, y ademas delata una app vieja. Todas las
 * combinaciones estan verificadas a 7:1 para texto y 3:1 para bordes, en los
 * dos modos.
 *
 * El color SIGNIFICA algo y no se usa de adorno:
 *  - Verde: la accion principal y los valores en orden.
 *  - Ambar: algo que condiciona lo que se puede hacer -- un animal en periodo
 *    de retiro, un insumo cerca del minimo.
 *  - Rojo: algo bloqueado o ya roto -- stock agotado, un registro rechazado.
 *
 * Fuera de eso todo es neutro. Nada de un color por categoria ni acentos
 * nuevos inventados por pantalla.
 */

// --- Modo claro ---

val Fondo = Color(0xFFFAFAF9)
val Contenedor = Color(0xFFF4F4F2)
val ContenedorAlto = Color(0xFFE8E8E7)
val Tinta = Color(0xFF18181B)
val TintaSuave = Color(0xFF52525B)

val Verde = Color(0xFF115E33)
val SobreVerde = Color(0xFFFFFFFF)
val VerdeContenedor = Color(0xFFD7F0DF)
val SobreVerdeContenedor = Color(0xFF0A3D1F)

val Ambar = Color(0xFF92400E)
val AmbarContenedor = Color(0xFFFEF3C7)
val SobreAmbarContenedor = Color(0xFF7C2D12)

val Rojo = Color(0xFF991B1B)
val RojoContenedor = Color(0xFFFEE2E2)
val SobreRojoContenedor = Color(0xFF7F1D1D)

val BordeCampo = Color(0xFF8F8F87)

// --- Modo oscuro ---

val FondoOscuro = Color(0xFF14151A)
val ContenedorOscuro = Color(0xFF1E2026)
val ContenedorAltoOscuro = Color(0xFF2A2D35)
val TintaOscuro = Color(0xFFF4F4F2)
val TintaSuaveOscuro = Color(0xFFA1A1AA)

val VerdeOscuro = Color(0xFF7BD69B)
val SobreVerdeOscuro = Color(0xFF0A1F11)
val VerdeContenedorOscuro = Color(0xFF17331F)
val SobreVerdeContenedorOscuro = Color(0xFF7BD69B)

val AmbarOscuro = Color(0xFFFCD34D)
val AmbarContenedorOscuro = Color(0xFF3A2A08)
val SobreAmbarContenedorOscuro = Color(0xFFFCD34D)

val RojoOscuro = Color(0xFFFCA5A5)
val RojoContenedorOscuro = Color(0xFF3A1414)
val SobreRojoContenedorOscuro = Color(0xFFFCA5A5)

val BordeCampoOscuro = Color(0xFF6B6E78)

/**
 * Los colores por su papel en el campo, no por su tono.
 *
 * Las pantallas piden "el color de advertencia" y no "ambar": el dia que el
 * ambar cambie, cambia aqui y no en veinte sitios. Los nombres se conservan
 * desde la version anterior del tema para no tocar las veintiocho pantallas de
 * golpe; lo que cambio son los valores, que ahora salen del sistema de diseño.
 *
 * Es deliberadamente plano -- sin modo oscuro propio -- porque hoy la app se
 * usa de dia en el potrero. El esquema de Material si trae los dos modos, y
 * cuando toque, estos valores pasan a leerse de ahi.
 */
object ColoresOperativos {
    /** Accion principal y valores en orden. */
    val ok = Verde

    /** Condiciona lo que se puede hacer: retiro vigente, insumo bajo minimo. */
    val advertencia = Ambar

    /** Bloqueado o roto: stock agotado, registro rechazado. */
    val peligro = Rojo

    /** Texto principal. Nunca negro puro. */
    val tinta = Tinta

    /**
     * Texto secundario.
     *
     * Existe por primera vez: el tema anterior no tenia un tono secundario y
     * todo el texto salia con el mismo peso visual, asi que nada era
     * secundario de verdad. Pasa 7:1 igual que el principal.
     */
    val tintaSuave = TintaSuave

    /** Fondo de pantalla. */
    val lienzo = Fondo

    /** Relleno de tarjeta o contenedor. Es lo que separa, en vez de un borde. */
    val lienzoApoyo = Contenedor

    /** Un escalon mas de contraste, para una superficie sobre otra. */
    val lienzoAlto = ContenedorAlto

    /** Fondo de lo seleccionado y de los avisos en verde. */
    val okContenedor = VerdeContenedor
    val sobreOkContenedor = SobreVerdeContenedor

    val advertenciaContenedor = AmbarContenedor
    val sobreAdvertenciaContenedor = SobreAmbarContenedor

    val peligroContenedor = RojoContenedor
    val sobrePeligroContenedor = SobreRojoContenedor

    /**
     * Borde de campo de texto. **El unico borde del sistema.**
     *
     * Las tarjetas no llevan borde: se separan por el relleno del contenedor y
     * por el espacio. Un recuadro gris alrededor de todo es de las cosas que
     * mas envejecen una interfaz.
     */
    val bordeCampo = BordeCampo

    @Deprecated(
        "Las tarjetas ya no llevan borde: se separan por relleno y espacio.",
        ReplaceWith("ColoresOperativos.bordeCampo")
    )
    val bordeSuave = BordeCampo

    @Deprecated(
        "Las tarjetas ya no llevan borde: se separan por relleno y espacio.",
        ReplaceWith("ColoresOperativos.bordeCampo")
    )
    val bordeFuerte = BordeCampo
}
