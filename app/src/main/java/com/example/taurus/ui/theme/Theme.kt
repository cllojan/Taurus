package com.example.taurus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Tema de la app, a partir del sistema de diseño de `design/design.md`.
 *
 * Decision deliberada: **no se usa color dinamico** (Material You). El verde,
 * el ambar y el rojo son codigos operativos que se interpretan a un metro de
 * distancia; si el sistema los repinta segun el fondo de pantalla del telefono,
 * se pierde la lectura de estado.
 *
 * El ambar y el rojo ocupan los papeles de `secondary` y `tertiary` de Material
 * porque es donde los componentes de la libreria los buscan. No son "colores de
 * marca": son advertencia y bloqueo.
 */

private val EsquemaClaro = lightColorScheme(
    primary = Verde,
    onPrimary = SobreVerde,
    primaryContainer = VerdeContenedor,
    onPrimaryContainer = SobreVerdeContenedor,
    inversePrimary = VerdeOscuro,

    secondary = Ambar,
    onSecondary = SobreVerde,
    secondaryContainer = AmbarContenedor,
    onSecondaryContainer = SobreAmbarContenedor,

    tertiary = Rojo,
    onTertiary = SobreVerde,
    tertiaryContainer = RojoContenedor,
    onTertiaryContainer = SobreRojoContenedor,

    error = Rojo,
    onError = SobreVerde,
    errorContainer = RojoContenedor,
    onErrorContainer = SobreRojoContenedor,

    background = Fondo,
    onBackground = Tinta,
    surface = Fondo,
    onSurface = Tinta,
    surfaceVariant = Contenedor,
    onSurfaceVariant = TintaSuave,
    surfaceContainerLowest = Fondo,
    surfaceContainerLow = Contenedor,
    surfaceContainer = Contenedor,
    surfaceContainerHigh = ContenedorAlto,
    surfaceContainerHighest = ContenedorAlto,
    surfaceBright = Fondo,
    surfaceDim = Contenedor,

    outline = BordeCampo,
    outlineVariant = Contenedor,
    inverseSurface = Tinta,
    inverseOnSurface = Fondo
)

private val EsquemaOscuro = darkColorScheme(
    primary = VerdeOscuro,
    onPrimary = SobreVerdeOscuro,
    primaryContainer = VerdeContenedorOscuro,
    onPrimaryContainer = SobreVerdeContenedorOscuro,
    inversePrimary = Verde,

    secondary = AmbarOscuro,
    onSecondary = SobreVerdeOscuro,
    secondaryContainer = AmbarContenedorOscuro,
    onSecondaryContainer = SobreAmbarContenedorOscuro,

    tertiary = RojoOscuro,
    onTertiary = SobreVerdeOscuro,
    tertiaryContainer = RojoContenedorOscuro,
    onTertiaryContainer = SobreRojoContenedorOscuro,

    error = RojoOscuro,
    onError = SobreVerdeOscuro,
    errorContainer = RojoContenedorOscuro,
    onErrorContainer = SobreRojoContenedorOscuro,

    background = FondoOscuro,
    onBackground = TintaOscuro,
    surface = FondoOscuro,
    onSurface = TintaOscuro,
    surfaceVariant = ContenedorOscuro,
    onSurfaceVariant = TintaSuaveOscuro,
    surfaceContainerLowest = FondoOscuro,
    surfaceContainerLow = ContenedorOscuro,
    surfaceContainer = ContenedorOscuro,
    surfaceContainerHigh = ContenedorAltoOscuro,
    surfaceContainerHighest = ContenedorAltoOscuro,
    surfaceBright = ContenedorOscuro,
    surfaceDim = FondoOscuro,

    outline = BordeCampoOscuro,
    outlineVariant = ContenedorOscuro,
    inverseSurface = TintaOscuro,
    inverseOnSurface = FondoOscuro
)

/**
 * Formas del sistema.
 *
 * Radios grandes: es lo que mas decide si la app parece nueva o vieja. El
 * tema anterior usaba 4dp y 8dp, que el sistema de diseño prohibe por nombre.
 */
private val FormasTaurus = Shapes(
    extraSmall = RoundedCornerShape(Dimensiones.radioCampo),
    small = RoundedCornerShape(Dimensiones.radioCampo),
    medium = RoundedCornerShape(Dimensiones.radioTecla),
    large = RoundedCornerShape(Dimensiones.radioTarjeta),
    extraLarge = RoundedCornerShape(Dimensiones.radioHoja)
)

/** Capsula completa: botones y chips. */
val FormaCapsula = RoundedCornerShape(Dimensiones.radioCapsula)

/** Tarjeta: radio grande, sin borde y sin sombra. */
val FormaTarjeta = RoundedCornerShape(Dimensiones.radioTarjeta)

/** Campo de texto. */
val FormaCampo = RoundedCornerShape(Dimensiones.radioCampo)

/** Tecla del teclado numerico. */
val FormaTecla = RoundedCornerShape(Dimensiones.radioTecla)

/** Sin esquinas: solo para franjas que ocupan el ancho completo. */
val FormaFranja = RectangleShape

@Composable
fun TaurusTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        shapes = FormasTaurus,
        content = content
    )
}
