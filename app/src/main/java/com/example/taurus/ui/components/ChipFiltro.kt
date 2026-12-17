package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Chip de filtro: capsula de 40dp.
 *
 * Inactivo va con relleno de contenedor y texto principal; activo, con **verde
 * solido y texto blanco**. El salto de un relleno claro a uno solido se ve a un
 * metro y con el sol de frente, que es la unica prueba que cuenta.
 *
 * No lleva marca de verificacion. La llevaba, y sobra: con relleno solido la
 * diferencia ya es inequivoca, y el icono empujaba el texto hasta partir la
 * fila de chips en pantallas estrechas.
 *
 * Acota una lista que ya se esta mirando, y puede no haber ninguno activo. Para
 * una eleccion de la que no se sale -- Sanidad o Alimentacion -- va
 * `ConmutadorSegmentado`.
 */
@Composable
fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    conteo: Int? = null,
    /**
     * Acento del chip activo.
     *
     * Se conserva por compatibilidad con las pantallas que lo pasan, pero el
     * sistema de diseño dice que **no hay un color por categoria**: el chip
     * activo siempre es contenedor primario. El parametro se ignora salvo que
     * se pida advertencia o peligro, que si significan algo.
     */
    acento: Color = ColoresOperativos.ok
) {
    val fondo = when {
        !seleccionado -> ColoresOperativos.lienzoApoyo
        acento == ColoresOperativos.advertencia -> ColoresOperativos.advertencia
        acento == ColoresOperativos.peligro -> ColoresOperativos.peligro
        else -> ColoresOperativos.ok
    }
    val tinta = if (seleccionado) ColoresOperativos.sobreOk else ColoresOperativos.tinta

    Row(
        modifier = modifier
            .height(Dimensiones.chipAlto)
            .background(fondo, FormaCapsula)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensiones.espacioLG)
            .semantics {
                role = Role.Tab
                selected = seleccionado
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = tinta
        )
        if (conteo != null) {
            Text(
                text = conteo.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = tinta
            )
        }
    }
}

/** Fila de chips que se desplaza en horizontal sin cortarse. */
@Composable
fun FilaChipsFiltro(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimensiones.margen),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        contenido()
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFAF9F6, showBackground = true)
@Composable
private fun VistaChips() {
    TaurusTheme {
        FilaChipsFiltro {
            ChipFiltro("Todos", seleccionado = true, onClick = {}, conteo = 36)
            ChipFiltro("Desarrollo", seleccionado = false, onClick = {}, conteo = 24)
            ChipFiltro("Engorde", seleccionado = false, onClick = {}, conteo = 12)
            ChipFiltro(
                "En retiro",
                seleccionado = false,
                onClick = {},
                acento = ColoresOperativos.advertencia
            )
        }
    }
}
