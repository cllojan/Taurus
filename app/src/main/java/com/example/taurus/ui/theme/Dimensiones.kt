package com.example.taurus.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Medidas del sistema de diseño de Taurus (design/design.md).
 *
 * Dos cosas mandan, y en este orden:
 *
 *  1. **Se toca con el pulgar de una mano, a veces con guante.** Objetivos de
 *     56dp separados 12dp. Donde el estilo pelea con el dedo, gana el dedo.
 *  2. **La geometria es lo que decide si la app parece nueva o vieja.** Radios
 *     grandes, aire generoso, y **ningun borde** salvo en los campos de texto.
 *     Las tarjetas se separan por el relleno del contenedor y por el espacio.
 *
 * Nada de sombras ni degradados: la jerarquia se arma con el tono de la
 * superficie.
 */
object Dimensiones {

    // --- Ritmo espacial: multiplos de 4 ---

    val espacioXS = 4.dp
    val espacioSM = 8.dp
    val espacioMD = 12.dp
    val espacioLG = 16.dp
    val espacioXL = 24.dp
    val espacio2XL = 32.dp

    /** Margen lateral de pantalla. */
    val margen = 20.dp
    val margenCorto = 12.dp

    /** Separacion entre tarjetas. */
    val medianil = 12.dp

    /** Separacion entre secciones. Aire de verdad, no un respiro. */
    val entreSecciones = 32.dp

    /** Relleno interior de una tarjeta. */
    val rellenoTarjeta = 20.dp

    // --- Radios. Grandes a proposito: 4dp y 8dp envejecen una interfaz ---

    /** Tarjetas y contenedores. */
    val radioTarjeta = 20.dp

    /** Campos de texto. */
    val radioCampo = 12.dp

    /** Teclas y superficies pequeñas. */
    val radioTecla = 16.dp

    /** Hojas inferiores, solo arriba. */
    val radioHoja = 32.dp

    /**
     * Capsula completa.
     *
     * Botones y chips van con el radio a la mitad de su alto. Un numero grande
     * basta: `RoundedCornerShape` lo recorta al maximo posible.
     */
    val radioCapsula = 999.dp

    // --- Blancos tactiles ---

    /** Altura de boton, de campo y de fila de control. El minimo del sistema. */
    val botonAlto = 56.dp

    /** Accion principal al pie, de ancho completo. */
    val botonAltoDestacado = 56.dp

    /** Campo de texto. */
    val campoAlto = 56.dp

    /** Boton de captura de arete dentro del campo. */
    val botonEscanerLado = 56.dp

    /** Fila de lista con foto y dos lineas de texto. */
    val filaAlto = 80.dp

    /** Fila de casilla de verificacion u opcion rapida. */
    val filaControlAlto = 56.dp

    /** Caja visual del checkbox o radio dentro de la fila. */
    val controlLado = 24.dp

    /** Chip de filtro. */
    val chipAlto = 40.dp

    /** Etiqueta de estado: "En retiro hasta 8 dic". */
    val etiquetaAlto = 28.dp

    /** Tecla del teclado numerico propio. */
    val teclaAlto = 64.dp

    /** Foto circular de la fila de animal. */
    val avatarLado = 48.dp

    /** Franja de estado de sincronizacion, cuando hay algo pendiente. */
    val franjaEstadoAlto = 40.dp

    /** Zona de pulgar: las acciones permanentes se anclan aqui. */
    val zonaPulgar = 140.dp

    // --- Bordes ---

    /**
     * Borde de campo de texto. **El unico borde del sistema**, y solo cuando el
     * campo esta enfocado o con error.
     *
     * El tema anterior dibujaba un recuadro de 2dp alrededor de cada tarjeta.
     * Eso es exactamente lo que el sistema de diseño prohibe: las tarjetas se
     * separan por relleno y espacio.
     */
    val borde = 1.dp
    val bordeFoco = 2.dp

    @Deprecated("Las tarjetas ya no llevan borde.", ReplaceWith("Dimensiones.borde"))
    val bordeFino = 1.dp

    /** Franja lateral que codifica el estado sanitario en la ficha. */
    val franjaCondicion = 4.dp
}
