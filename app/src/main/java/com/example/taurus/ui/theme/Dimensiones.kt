package com.example.taurus.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Medidas del sistema de diseño de Taurus.
 *
 * Dos cosas mandan, y en este orden:
 *
 *  1. **Se toca con el pulgar de una mano, a veces con guante.** Objetivos de
 *     56dp separados 12dp. Donde el estilo pelea con el dedo, gana el dedo.
 *  2. **La geometria es lo que decide si la app parece nueva o vieja.** Radios
 *     grandes, aire generoso, y **ningun borde** salvo en los campos de texto.
 *     Las tarjetas se separan por el relleno del contenedor y por el espacio.
 *
 * Nada de degradados. Sombra solo en dos sitios -- la tarjeta montada sobre la
 * cabecera y el boton flotante -- y apenas perceptible: el resto de la
 * jerarquia se arma con el tono de la superficie.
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
    val entreSecciones = 28.dp

    /** Relleno interior de una tarjeta. */
    val rellenoTarjeta = 20.dp

    // --- Radios. Grandes a proposito: 4dp y 8dp envejecen una interfaz ---

    /** Tarjetas, tiles del bento y filas de lista. */
    val radioTarjeta = 20.dp

    /** Campos de texto, selectores y teclas. */
    val radioCampo = 12.dp

    /** Teclas del teclado numerico. */
    val radioTecla = 12.dp

    /** Esquinas inferiores de la cabecera verde, y superiores de la hoja. */
    val radioCabecera = 28.dp

    /** Hojas inferiores, solo arriba. */
    val radioHoja = 32.dp

    /**
     * Capsula completa.
     *
     * Botones y chips van con el radio a la mitad de su alto. Un numero grande
     * basta: `RoundedCornerShape` lo recorta al maximo posible.
     */
    val radioCapsula = 999.dp

    // --- Cabecera verde ---

    /**
     * Cabecera de pantalla principal: saludo, fecha y pildora de sincronizacion.
     *
     * Es alta a proposito. La tarjeta montada se le sube 60dp, asi que de los
     * 190dp se ven unos 130: el verde enmarca la cifra que mas importa en vez
     * de ocupar media pantalla.
     */
    val cabeceraAlta = 190.dp

    /** Cabecera de vista intermedia: un resumen corto bajo el titulo. */
    val cabeceraMedia = 150.dp

    /** Cabecera de vista secundaria: volver, titulo y poco mas. */
    val cabeceraBaja = 120.dp

    /** Cuanto se monta la tarjeta sobre la cabecera alta. */
    val montaje = 60.dp

    /** Cuanto se monta un buscador o una tarjeta compacta sobre la cabecera baja. */
    val montajeCorto = 28.dp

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
    val controlLado = 28.dp

    /** Chip de filtro. */
    val chipAlto = 40.dp

    /** Opcion dentro de un conmutador segmentado. */
    val segmentoAlto = 48.dp

    /** Pestaña dentro de una ficha. */
    val pestanaAlto = 44.dp

    /** Etiqueta de estado: "En retiro". */
    val etiquetaAlto = 28.dp

    /** Tecla del teclado numerico propio. */
    val teclaAlto = 64.dp

    /** Foto circular de la fila de animal. */
    val avatarLado = 48.dp

    /** Icono de un tile del bento o de un estado vacio. */
    val iconoGrande = 32.dp

    /** Tile de la rejilla bento: tres por fila. */
    val tileAlto = 96.dp

    /** Franja de alerta: ancho completo, radio capsula. Es un boton. */
    val franjaAlertaAlto = 56.dp

    /** Franja de estado de sincronizacion, cuando hay algo pendiente. */
    val franjaEstadoAlto = 40.dp

    /** Barra de nivel de existencias. */
    val barraNivelAlto = 8.dp

    /** Punto de la linea de tiempo, y grosor de su hilo. */
    val puntoLinea = 12.dp
    val hiloLinea = 2.dp

    /** Foto a sangre de la ficha del animal. */
    val fotoFicha = 240.dp

    /** Zona de pulgar: las acciones permanentes se anclan aqui. */
    val zonaPulgar = 140.dp

    // --- Bordes y sombra ---

    /**
     * Borde de campo de texto. **El unico borde del sistema**, y solo cuando el
     * campo esta enfocado o con error.
     *
     * Las tarjetas se separan por relleno y espacio. Un recuadro gris de 1dp
     * alrededor de todo es exactamente lo que el sistema de diseño prohibe.
     */
    val borde = 1.dp
    val bordeFoco = 2.dp

    @Deprecated("Las tarjetas ya no llevan borde.", ReplaceWith("Dimensiones.borde"))
    val bordeFino = 1.dp

    /**
     * Sombra de la tarjeta montada. Apenas perceptible.
     *
     * Solo la llevan la tarjeta que se monta sobre la cabecera y el boton
     * flotante: son los dos elementos que tienen que leerse *por encima* de
     * otra cosa. Cualquier otra sombra esta prohibida.
     */
    val sombraMontada = 4.dp
    val sombraFlotante = 8.dp

    /** Franja lateral que codifica el estado sanitario en la ficha. */
    val franjaCondicion = 4.dp
}
