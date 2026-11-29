package com.example.taurus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Tema de la app, generado a partir del design system "Taurus Field OS"
 * (proyecto de Stitch "App UI Interface Generator").
 *
 * Decision deliberada: no se usa color dinamico (Material You). El verde, el
 * ambar y el rojo son codigos operativos que el usuario interpreta a un metro
 * de distancia; si el sistema los repinta segun el fondo de pantalla del
 * telefono, se pierde la lectura de estado sanitario.
 */

private val EsquemaClaro = lightColorScheme(
    primary = VerdePrimario,
    onPrimary = SobreVerdePrimario,
    primaryContainer = VerdeContenedor,
    onPrimaryContainer = SobreVerdeContenedor,
    inversePrimary = VerdeInverso,
    secondary = AmbarSecundario,
    onSecondary = SobreAmbarSecundario,
    secondaryContainer = AmbarContenedor,
    onSecondaryContainer = SobreAmbarContenedor,
    tertiary = RojoTerciario,
    onTertiary = SobreRojoTerciario,
    tertiaryContainer = RojoContenedor,
    onTertiaryContainer = SobreRojoContenedor,
    error = ErrorClaro,
    onError = SobreErrorClaro,
    errorContainer = ErrorContenedorClaro,
    onErrorContainer = SobreErrorContenedorClaro,
    background = Superficie,
    onBackground = SobreSuperficie,
    surface = Superficie,
    onSurface = SobreSuperficie,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = SobreSuperficieVariante,
    surfaceTint = TinteSuperficie,
    inverseSurface = SuperficieInversa,
    inverseOnSurface = SobreSuperficieInversa,
    outline = Contorno,
    outlineVariant = ContornoVariante,
    surfaceBright = SuperficieBrillante,
    surfaceDim = SuperficieTenue,
    surfaceContainerLowest = SuperficieMinima,
    surfaceContainerLow = SuperficieBaja,
    surfaceContainer = SuperficieMedia,
    surfaceContainerHigh = SuperficieAlta,
    surfaceContainerHighest = SuperficieMaxima,
    primaryFixed = VerdeFijo,
    primaryFixedDim = VerdeFijoTenue,
    onPrimaryFixed = SobreVerdeFijo,
    onPrimaryFixedVariant = SobreVerdeFijoVariante,
    secondaryFixed = AmbarFijo,
    secondaryFixedDim = AmbarFijoTenue,
    onSecondaryFixed = SobreAmbarFijo,
    onSecondaryFixedVariant = SobreAmbarFijoVariante,
    tertiaryFixed = RojoFijo,
    tertiaryFixedDim = RojoFijoTenue,
    onTertiaryFixed = SobreRojoFijo,
    onTertiaryFixedVariant = SobreRojoFijoVariante
)

private val EsquemaOscuro = darkColorScheme(
    primary = VerdePrimarioOscuro,
    onPrimary = SobreVerdePrimarioOscuro,
    primaryContainer = VerdeContenedorOscuro,
    onPrimaryContainer = SobreVerdeContenedorOscuro,
    inversePrimary = VerdePrimario,
    secondary = AmbarSecundarioOscuro,
    onSecondary = SobreAmbarSecundarioOscuro,
    secondaryContainer = AmbarContenedorOscuro,
    onSecondaryContainer = SobreAmbarContenedorOscuro,
    tertiary = RojoTerciarioOscuro,
    onTertiary = SobreRojoTerciarioOscuro,
    tertiaryContainer = RojoContenedorOscuro,
    onTertiaryContainer = SobreRojoContenedorOscuro,
    error = ErrorOscuro,
    onError = SobreErrorOscuro,
    errorContainer = ErrorContenedorOscuro,
    onErrorContainer = SobreErrorContenedorOscuro,
    background = SuperficieOscura,
    onBackground = SobreSuperficieOscura,
    surface = SuperficieOscura,
    onSurface = SobreSuperficieOscura,
    surfaceVariant = SuperficieAltaOscura,
    onSurfaceVariant = SobreSuperficieVarianteOscura,
    surfaceTint = VerdeFijoTenue,
    inverseSurface = Superficie,
    inverseOnSurface = SobreSuperficie,
    outline = ContornoOscuro,
    outlineVariant = ContornoVarianteOscuro,
    surfaceBright = SuperficieMaximaOscura,
    surfaceDim = SuperficieMinimaOscura,
    surfaceContainerLowest = SuperficieMinimaOscura,
    surfaceContainerLow = SuperficieBajaOscura,
    surfaceContainer = SuperficieMediaOscura,
    surfaceContainerHigh = SuperficieAltaOscura,
    surfaceContainerHighest = SuperficieMaximaOscura,
    primaryFixed = VerdeFijo,
    primaryFixedDim = VerdeFijoTenue,
    onPrimaryFixed = SobreVerdeFijo,
    onPrimaryFixedVariant = SobreVerdeFijoVariante,
    secondaryFixed = AmbarFijo,
    secondaryFixedDim = AmbarFijoTenue,
    onSecondaryFixed = SobreAmbarFijo,
    onSecondaryFixedVariant = SobreAmbarFijoVariante,
    tertiaryFixed = RojoFijo,
    tertiaryFixedDim = RojoFijoTenue,
    onTertiaryFixed = SobreRojoFijo,
    onTertiaryFixedVariant = SobreRojoFijoVariante
)

/**
 * Geometria ortogonal y contenida: radios de 2dp a 12dp. El design system
 * descarta la pastilla completa (rounded-full) para no perder area util de
 * contacto en las esquinas del boton.
 */
private val FormasTaurus = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
)

@Composable
fun TaurusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        shapes = FormasTaurus,
        content = content
    )
}
