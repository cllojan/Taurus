package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Chip de filtro de manga: 44dp de alto y esquina de 4dp.
 *
 * El design system descarta la pastilla completa a proposito; con el borde
 * recto se gana area de contacto en las esquinas, que es justo donde cae el
 * pulgar cuando se filtra sin mirar.
 *
 * @param conteo numero de animales que quedan bajo el filtro, opcional.
 * @param acento color de fondo cuando el chip esta seleccionado y representa
 *   un estado operativo (por ejemplo, ambar para "En retiro").
 */
@Composable
fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    conteo: Int? = null,
    acento: Color = ColoresOperativos.tinta
) {
    val forma = RoundedCornerShape(4.dp)
    val fondo = if (seleccionado) acento else ColoresOperativos.lienzo
    val tinta = if (seleccionado) Color.White else ColoresOperativos.tinta
    val borde = if (seleccionado) acento else ColoresOperativos.bordeFuerte

    Row(
        modifier = modifier
            .height(Dimensiones.chipAlto)
            .background(fondo, forma)
            .border(Dimensiones.borde, borde, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensiones.espacioSM)
            .semantics {
                role = Role.Tab
                selected = seleccionado
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelMedium, color = tinta)
        if (conteo != null) {
            Box(
                modifier = Modifier
                    .background(
                        if (seleccionado) Color.White.copy(alpha = 0.22f)
                        else ColoresOperativos.lienzoApoyo,
                        RoundedCornerShape(2.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = conteo.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = tinta
                )
            }
        }
    }
}

/** Fila deslizable de chips, con el margen de pantalla ya aplicado. */
@Composable
fun FilaChipsFiltro(
    modifier: Modifier = Modifier,
    contenido: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioXS),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS),
        verticalAlignment = Alignment.CenterVertically,
        content = contenido
    )
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaChips() {
    TaurusTheme {
        FilaChipsFiltro {
            ChipFiltro("Todos", seleccionado = true, onClick = {}, conteo = 36)
            ChipFiltro("Desarrollo", seleccionado = false, onClick = {}, conteo = 24)
            ChipFiltro("Engorde", seleccionado = false, onClick = {}, conteo = 12)
            ChipFiltro(
                texto = "En retiro",
                seleccionado = true,
                onClick = {},
                conteo = 3,
                acento = ColoresOperativos.advertencia
            )
        }
    }
}
