package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Codigo de estado operativo. Es el unico semaforo de la app y se usa igual
 * en sanidad, en inventario y en sincronizacion para que el usuario no tenga
 * que aprender dos lenguajes de color.
 */
enum class NivelEstado { OK, ADVERTENCIA, PELIGRO }

val NivelEstado.color: Color
    get() = when (this) {
        NivelEstado.OK -> ColoresOperativos.ok
        NivelEstado.ADVERTENCIA -> ColoresOperativos.advertencia
        NivelEstado.PELIGRO -> ColoresOperativos.peligro
    }

/** Tinta legible sobre el color del nivel (ambar pide texto oscuro). */
val NivelEstado.tinta: Color
    get() = if (this == NivelEstado.ADVERTENCIA) ColoresOperativos.tinta else Color.White

/**
 * Etiqueta de estado: rectangulo de esquina corta, texto en mayusculas.
 * Para marcar "EN RETIRO", "BAJO MÍNIMO", "LISTO PARA VENTA".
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
            .background(nivel.color, RoundedCornerShape(4.dp))
            .padding(horizontal = Dimensiones.espacioXS, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = nivel.tinta
        )
        if (detalle != null) {
            Text(
                text = detalle,
                style = MaterialTheme.typography.labelSmall,
                color = nivel.tinta
            )
        }
    }
}

/**
 * Franja de ancho completo al pie de una tarjeta, para la condicion que
 * bloquea la venta del animal ("EN RETIRO SANITARIO — Hasta 28 mar").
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
            .background(nivel.color)
            .padding(horizontal = Dimensiones.espacioSM, vertical = Dimensiones.espacioXS),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = nivel.tinta
        )
        if (detalle != null) {
            Text(
                text = detalle,
                style = MaterialTheme.typography.labelSmall,
                color = nivel.tinta
            )
        }
    }
}

/**
 * Barra de nivel de insumo respecto a su minimo.
 *
 * @param proporcion existencia actual sobre el nivel objetivo, de 0f a 1f.
 */
@Composable
fun BarraNivel(
    proporcion: Float,
    nivel: NivelEstado,
    modifier: Modifier = Modifier
) {
    val fraccion = proporcion.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(ColoresOperativos.lienzoApoyo, RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraccion)
                .fillMaxHeight()
                .background(nivel.color, RoundedCornerShape(2.dp))
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaEstados() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                EtiquetaEstado("Listo para venta", NivelEstado.OK)
                EtiquetaEstado("En retiro", NivelEstado.ADVERTENCIA)
                EtiquetaEstado("Bajo mínimo", NivelEstado.PELIGRO)
            }
            FranjaCondicion("En retiro sanitario", NivelEstado.ADVERTENCIA, detalle = "Hasta 28 mar")
            BarraNivel(proporcion = 0.8f, nivel = NivelEstado.OK)
            BarraNivel(proporcion = 0.15f, nivel = NivelEstado.PELIGRO)
        }
    }
}
