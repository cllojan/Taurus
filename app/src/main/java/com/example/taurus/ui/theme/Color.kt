package com.example.taurus.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta del design system "Taurus Field OS", exportado desde Stitch
 * (proyecto "App UI Interface Generator").
 *
 * Criterio de origen: la app se usa de pie en el potrero, bajo sol directo.
 * Por eso la paleta es de choque (contraste > 7:1 en todo elemento critico),
 * sin pasteles ni tonos deslavados, y el color de marca no se negocia con
 * el color dinamico del sistema.
 */

// --- Esquema claro: el operativo, el unico que se usa en campo ---
val VerdePrimario = Color(0xFF00450D)
val SobreVerdePrimario = Color(0xFFFFFFFF)
val VerdeContenedor = Color(0xFF1B5E20)
val SobreVerdeContenedor = Color(0xFF90D689)

val AmbarSecundario = Color(0xFF964900)
val SobreAmbarSecundario = Color(0xFFFFFFFF)
val AmbarContenedor = Color(0xFFFE851F)
val SobreAmbarContenedor = Color(0xFF612D00)

val RojoTerciario = Color(0xFF7C000A)
val SobreRojoTerciario = Color(0xFFFFFFFF)
val RojoContenedor = Color(0xFFA60A15)
val SobreRojoContenedor = Color(0xFFFFB2AA)

val ErrorClaro = Color(0xFFBA1A1A)
val SobreErrorClaro = Color(0xFFFFFFFF)
val ErrorContenedorClaro = Color(0xFFFFDAD6)
val SobreErrorContenedorClaro = Color(0xFF93000A)

val Superficie = Color(0xFFF9F9FF)
val SuperficieTenue = Color(0xFFD3DAEF)
val SuperficieBrillante = Color(0xFFF9F9FF)
val SuperficieMinima = Color(0xFFFFFFFF)
val SuperficieBaja = Color(0xFFF1F3FF)
val SuperficieMedia = Color(0xFFE9EDFF)
val SuperficieAlta = Color(0xFFE1E8FD)
val SuperficieMaxima = Color(0xFFDCE2F7)
val SobreSuperficie = Color(0xFF141B2B)
val SobreSuperficieVariante = Color(0xFF41493E)
val SuperficieVariante = Color(0xFFDCE2F7)
val Contorno = Color(0xFF717A6D)
val ContornoVariante = Color(0xFFC0C9BB)
val SuperficieInversa = Color(0xFF293040)
val SobreSuperficieInversa = Color(0xFFEDF0FF)
val VerdeInverso = Color(0xFF91D78A)
val TinteSuperficie = Color(0xFF2A6B2C)

// --- Tokens "fixed": no cambian entre claro y oscuro ---
val VerdeFijo = Color(0xFFACF4A4)
val VerdeFijoTenue = Color(0xFF91D78A)
val SobreVerdeFijo = Color(0xFF002203)
val SobreVerdeFijoVariante = Color(0xFF0C5216)
val AmbarFijo = Color(0xFFFFDCC7)
val AmbarFijoTenue = Color(0xFFFFB787)
val SobreAmbarFijo = Color(0xFF311300)
val SobreAmbarFijoVariante = Color(0xFF723600)
val RojoFijo = Color(0xFFFFDAD6)
val RojoFijoTenue = Color(0xFFFFB4AC)
val SobreRojoFijo = Color(0xFF410003)
val SobreRojoFijoVariante = Color(0xFF93000E)

// --- Esquema oscuro: derivado de los tokens inversos y fijos ---
val VerdePrimarioOscuro = VerdeFijoTenue
val SobreVerdePrimarioOscuro = SobreVerdeFijo
val VerdeContenedorOscuro = SobreVerdeFijoVariante
val SobreVerdeContenedorOscuro = VerdeFijo
val AmbarSecundarioOscuro = AmbarFijoTenue
val SobreAmbarSecundarioOscuro = SobreAmbarFijo
val AmbarContenedorOscuro = SobreAmbarFijoVariante
val SobreAmbarContenedorOscuro = AmbarFijo
val RojoTerciarioOscuro = RojoFijoTenue
val SobreRojoTerciarioOscuro = SobreRojoFijo
val RojoContenedorOscuro = SobreRojoFijoVariante
val SobreRojoContenedorOscuro = RojoFijo
val ErrorOscuro = Color(0xFFFFB4AB)
val SobreErrorOscuro = Color(0xFF690005)
val ErrorContenedorOscuro = Color(0xFF93000A)
val SobreErrorContenedorOscuro = Color(0xFFFFDAD6)
val SuperficieOscura = Color(0xFF111827)
val SuperficieMinimaOscura = Color(0xFF0B1018)
val SuperficieBajaOscura = Color(0xFF1A2130)
val SuperficieMediaOscura = Color(0xFF1E2636)
val SuperficieAltaOscura = Color(0xFF293040)
val SuperficieMaximaOscura = Color(0xFF343C4C)
val SobreSuperficieOscura = SobreSuperficieInversa
val SobreSuperficieVarianteOscura = Color(0xFFC0C9BB)
val ContornoOscuro = Color(0xFF8B938A)
val ContornoVarianteOscuro = Color(0xFF41493E)

/**
 * Colores operativos del manual de campo. No forman parte del esquema
 * Material: son codigos fijos de estado (franja de sincronizacion, franja
 * lateral de condicion sanitaria, barras de nivel de insumo) y deben verse
 * igual en cualquier terminal, sin reinterpretacion tonal.
 */
object ColoresOperativos {
    val ok = Color(0xFF1B5E20)
    val advertencia = Color(0xFFF57F17)
    val peligro = Color(0xFFC62828)
    val tinta = Color(0xFF111827)
    val lienzo = Color(0xFFFFFFFF)
    val lienzoApoyo = Color(0xFFF8F9FA)
    val bordeFuerte = Color(0xFF9CA3AF)
    val bordeSuave = Color(0xFFD1D5DB)
}
