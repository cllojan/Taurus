package com.example.taurus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape

/**
 * Tema de la app, a partir del sistema de diseño de `design/`.
 *
 * Decision deliberada: **no se usa color dinamico** (Material You). El verde,
 * el ambar y el rojo son codigos operativos que se interpretan a un metro de
 * distancia; si el sistema los repinta segun el fondo de pantalla del telefono,
 * se pierde la lectura de estado.
 *
 * El ambar y el rojo ocupan los papeles de `secondary` y `error` de Material
 * porque es donde los componentes de la libreria los buscan. No son "colores de
 * marca": son advertencia y bloqueo. `tertiary` repite el ambar en vez de
 * inventar un cuarto acento, que es justo lo que el sistema de diseño prohibe.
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

    tertiary = Ambar,
    onTertiary = SobreVerde,
    tertiaryContainer = AmbarContenedor,
    onTertiaryContainer = SobreAmbarContenedor,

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
    // `surfaceContainerLowest` es la superficie **mas alta** del sistema, no la
    // mas baja: el nombre viene de Material, donde cuenta elevacion al reves.
    // Aqui es el blanco de la tarjeta montada y de la barra inferior.
    surfaceContainerLowest = ContenedorAlto,
    surfaceContainerLow = Contenedor,
    surfaceContainer = Contenedor,
    surfaceContainerHigh = Contenedor,
    surfaceContainerHighest = Contenedor,
    surfaceBright = ContenedorAlto,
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
    onSecondary = SobreAmbarOscuro,
    secondaryContainer = AmbarContenedorOscuro,
    onSecondaryContainer = SobreAmbarContenedorOscuro,

    tertiary = AmbarOscuro,
    onTertiary = SobreAmbarOscuro,
    tertiaryContainer = AmbarContenedorOscuro,
    onTertiaryContainer = SobreAmbarContenedorOscuro,

    error = RojoOscuro,
    onError = SobreRojoOscuro,
    errorContainer = RojoContenedorOscuro,
    onErrorContainer = SobreRojoContenedorOscuro,

    background = FondoOscuro,
    onBackground = TintaOscuro,
    surface = FondoOscuro,
    onSurface = TintaOscuro,
    surfaceVariant = ContenedorOscuro,
    onSurfaceVariant = TintaSuaveOscuro,
    surfaceContainerLowest = ContenedorAltoOscuro,
    surfaceContainerLow = ContenedorOscuro,
    surfaceContainer = ContenedorOscuro,
    surfaceContainerHigh = ContenedorOscuro,
    surfaceContainerHighest = ContenedorOscuro,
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
 * sistema de diseño prohibe 4dp y 8dp por nombre.
 */
private val FormasTaurus = Shapes(
    extraSmall = RoundedCornerShape(Dimensiones.radioCampo),
    small = RoundedCornerShape(Dimensiones.radioCampo),
    medium = RoundedCornerShape(Dimensiones.radioTarjeta),
    large = RoundedCornerShape(Dimensiones.radioTarjeta),
    extraLarge = RoundedCornerShape(Dimensiones.radioHoja)
)

/** Capsula completa: botones, chips, segmentos y franjas de alerta. */
val FormaCapsula = RoundedCornerShape(Dimensiones.radioCapsula)

/** Tarjeta, tile del bento y fila de lista: radio grande, sin borde. */
val FormaTarjeta = RoundedCornerShape(Dimensiones.radioTarjeta)

/** Campo de texto, selector y tecla. */
val FormaCampo = RoundedCornerShape(Dimensiones.radioCampo)

/** Tecla del teclado numerico. */
val FormaTecla = RoundedCornerShape(Dimensiones.radioTecla)

/** Cabecera verde: solo las esquinas de abajo. */
val FormaCabecera = RoundedCornerShape(
    bottomStart = Dimensiones.radioCabecera,
    bottomEnd = Dimensiones.radioCabecera
)

/** Hoja de contenido montada sobre una foto: solo las esquinas de arriba. */
val FormaHoja = RoundedCornerShape(
    topStart = Dimensiones.radioCabecera,
    topEnd = Dimensiones.radioCabecera
)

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
