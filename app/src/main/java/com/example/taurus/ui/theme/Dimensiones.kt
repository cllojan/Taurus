package com.example.taurus.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Medidas de "Taurus Field OS" (Stitch).
 *
 * Son el lado ergonomico del design system: la app se maneja con una sola
 * mano, con guante de vaqueria o con la mano sucia, por lo que los blancos
 * tactiles estan sobredimensionados y las filas bien separadas para que no se
 * pulse el registro vecino.
 */
object Dimensiones {
    // Ritmo espacial (spacing scale del design system)
    val espacioXS = 8.dp
    val espacioSM = 12.dp
    val espacioMD = 16.dp
    val espacioLG = 24.dp
    val espacioXL = 32.dp

    /** Margen exterior fijo de pantalla y medianil de la grilla de 4 columnas. */
    val margen = 16.dp
    val margenCorto = 12.dp
    val medianil = 16.dp

    // Blancos tactiles
    /** Altura obligatoria del boton de accion. */
    val botonAlto = 56.dp

    /** Boton principal al pie, ancho completo. */
    val botonAltoDestacado = 64.dp

    /** Campo de entrada de teclado o escaneo. */
    val campoAlto = 60.dp

    /** Boton de captura RFID o codigo de barras dentro del campo de arete. */
    val botonEscanerLado = 56.dp

    /** Fila de lista de corral o lote. */
    val filaAlto = 72.dp

    /** Fila de casilla de verificacion u opcion rapida. */
    val filaControlAlto = 56.dp

    /** Caja visual del checkbox o radio dentro de la fila. */
    val controlLado = 28.dp

    /** Chip de filtro de manga. */
    val chipAlto = 44.dp

    /** Franja superior de estado de conexion y registros pendientes. */
    val franjaEstadoAlto = 40.dp

    /** Zona de pulgar: las acciones permanentes se anclan aqui. */
    val zonaPulgar = 140.dp

    // Jerarquia por bordes: este sistema no usa sombras difusas
    val bordeFino = 1.5.dp
    val borde = 2.dp
    val bordeFoco = 3.dp

    /** Franja lateral de la tarjeta de bovino que codifica el estado sanitario. */
    val franjaCondicion = 6.dp

    /** Foto circular de la fila de animal. */
    val avatarLado = 56.dp
}
