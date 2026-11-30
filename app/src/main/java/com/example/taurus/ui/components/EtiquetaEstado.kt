package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Los tres estados que el color puede significar. No hay un cuarto: el sistema
 * de diseño prohibe inventar un acento por pantalla.
 */
enum class NivelEstado { OK, ADVERTENCIA, PELIGRO }

/** Color fuerte del nivel: para iconos y texto sobre el fondo de la pantalla. */
val NivelEstado.color: Color
    get() = when (this) {
        NivelEstado.OK -> ColoresOperativos.ok
        NivelEstado.ADVERTENCIA -> ColoresOperativos.advertencia
        NivelEstado.PELIGRO -> ColoresOperativos.peligro
    }

/** Relleno suave del nivel: el fondo de la etiqueta. */
val NivelEstado.contenedor: Color
    get() = when (this) {
        NivelEstado.OK -> ColoresOperativos.okContenedor
        NivelEstado.ADVERTENCIA -> ColoresOperativos.advertenciaContenedor
        NivelEstado.PELIGRO -> ColoresOperativos.peligroContenedor
    }

/** Tinta legible sobre [contenedor]. Verificada a 7:1. */
val NivelEstado.tinta: Color
    get() = when (this) {
        NivelEstado.OK -> ColoresOperativos.sobreOkContenedor
        NivelEstado.ADVERTENCIA -> ColoresOperativos.sobreAdvertenciaContenedor
        NivelEstado.PELIGRO -> ColoresOperativos.sobrePeligroContenedor
    }

private val NivelEstado.icono
    get() = when (this) {
        NivelEstado.OK -> Icons.Filled.CheckCircle
        NivelEstado.ADVERTENCIA -> Icons.Filled.Info
        NivelEstado.PELIGRO -> Icons.Filled.Warning
    }

/**
 * Etiqueta de estado: capsula de 28dp con icono.
 *
 * Relleno del contenedor del color que corresponde y texto del tono oscuro de
 * ese color — "En retiro hasta 8 dic" en ambar. Ya no va en mayuscula
 * sostenida ni sobre relleno solido: una etiqueta gritada compite con el dato
 * al que acompaña, que es lo contrario de lo que debe hacer.
 */
@Composable
fun EtiquetaEstado(
    texto: String,
    nivel: NivelEstado,
    modifier: Modifier = Modifier,
    detalle: String? = null
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = Dimensiones.etiquetaAlto)
            .background(nivel.contenedor, FormaCapsula)
            .padding(horizontal = Dimensiones.espacioMD, vertical = Dimensiones.espacioXS),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = nivel.icono,
            contentDescription = null,
            tint = nivel.tinta,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = if (detalle != null) "$texto · $detalle" else texto,
            style = MaterialTheme.typography.labelMedium,
            color = nivel.tinta
        )
    }
}

/**
 * Franja de condicion: el aviso de ancho completo dentro de una ficha.
 *
 * Mismo lenguaje que [EtiquetaEstado] pero ocupando la linea entera, para lo
 * que condiciona al animal y hay que leer si o si: "En periodo de retiro ·
 * hasta el 8 de diciembre". Relleno del contenedor del color, radio grande y
 * sin borde.
 */
@Composable
fun FranjaCondicion(
    texto: String,
    nivel: NivelEstado,
    modifier: Modifier = Modifier,
    detalle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(nivel.contenedor, FormaTarjeta)
            .padding(Dimensiones.espacioLG),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = nivel.icono,
            contentDescription = null,
            tint = nivel.tinta,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = texto,
                style = MaterialTheme.typography.titleMedium,
                color = nivel.tinta
            )
            if (detalle != null) {
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = nivel.tinta
                )
            }
        }
    }
}

/**
 * Barra de nivel de un insumo: cuanto queda contra el minimo.
 *
 * Puntas redondeadas y sin borde, igual que todo lo demas. El color lo decide
 * el nivel, que ya trae el significado: verde en orden, ambar cerca del
 * minimo, rojo agotado.
 */
@Composable
fun BarraNivel(
    proporcion: Float,
    nivel: NivelEstado,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensiones.espacioSM)
            .background(ColoresOperativos.lienzoAlto, FormaCapsula)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(proporcion.coerceIn(0f, 1f))
                .height(Dimensiones.espacioSM)
                .background(nivel.color, FormaCapsula)
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFAFAF9, showBackground = true)
@Composable
private fun VistaEtiquetas() {
    TaurusTheme {
        Row(
            modifier = Modifier.padding(Dimensiones.margen),
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            EtiquetaEstado("Listo", NivelEstado.OK)
            EtiquetaEstado("En retiro", NivelEstado.ADVERTENCIA, detalle = "hasta 8 dic")
            EtiquetaEstado("Sin stock", NivelEstado.PELIGRO)
        }
    }
}
