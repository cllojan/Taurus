package com.example.taurus.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Conmutador segmentado: dos o tres opciones dentro de una capsula.
 *
 * La activa es una **capsula verde solida con texto blanco**; las demas van sin
 * relleno sobre el contenedor. Es el control para una eleccion de la que no se
 * sale: Sanidad o Alimentacion, Compras o Ventas, bascula / cinta / ojo.
 *
 * No es lo mismo que [ChipFiltro], y conviene no confundirlos:
 *
 *  - **Segmentado**: siempre hay exactamente una activa, y se ven todas las
 *    opciones. Cambia *que* se esta mirando.
 *  - **Chip**: puede no haber ninguna, la fila se desplaza, y se usa para
 *    acotar una lista que ya se esta mirando.
 *
 * Mas de tres opciones no caben: a la cuarta el texto se parte y deja de
 * leerse. Para eso estan los chips.
 */
@Composable
fun <T> ConmutadorSegmentado(
    opciones: List<T>,
    seleccionada: T,
    onSeleccionar: (T) -> Unit,
    etiquetaDe: (T) -> String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FormaCapsula)
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.espacioXS)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        opciones.forEach { opcion ->
            val activa = opcion == seleccionada
            // Animar el relleno y no el tamaño: 150ms, que es lo que el sistema
            // de diseño da para un cambio de estado. Nada de rebotes.
            val fondo by animateColorAsState(
                targetValue = if (activa) {
                    ColoresOperativos.ok
                } else {
                    ColoresOperativos.lienzoApoyo
                },
                label = "fondoSegmento"
            )
            val tinta by animateColorAsState(
                targetValue = if (activa) {
                    ColoresOperativos.sobreOk
                } else {
                    ColoresOperativos.tintaSuave
                },
                label = "tintaSegmento"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Dimensiones.segmentoAlto)
                    .clip(FormaCapsula)
                    .background(fondo)
                    .selectable(
                        selected = activa,
                        role = Role.RadioButton,
                        onClick = { onSeleccionar(opcion) }
                    )
                    .padding(horizontal = Dimensiones.espacioSM),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = etiquetaDe(opcion),
                    style = MaterialTheme.typography.labelMedium,
                    color = tinta,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Pestañas de una ficha: capsulas que se desplazan en horizontal.
 *
 * Igual que el segmentado pero sin capsula que las envuelva y sin repartir el
 * ancho: Resumen, Pesajes, Sanidad y Movimientos no caben a partes iguales en
 * un telefono, asi que cada una ocupa lo suyo y la fila se desplaza.
 */
@Composable
fun <T> PestanasTaurus(
    opciones: List<T>,
    seleccionada: T,
    onSeleccionar: (T) -> Unit,
    etiquetaDe: (T) -> String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        opciones.forEach { opcion ->
            val activa = opcion == seleccionada
            Box(
                modifier = Modifier
                    .heightIn(min = Dimensiones.pestanaAlto)
                    .clip(FormaCapsula)
                    .background(
                        if (activa) ColoresOperativos.ok else ColoresOperativos.lienzoApoyo
                    )
                    .selectable(
                        selected = activa,
                        role = Role.Tab,
                        onClick = { onSeleccionar(opcion) }
                    )
                    .padding(horizontal = Dimensiones.espacioLG),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = etiquetaDe(opcion),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (activa) {
                        ColoresOperativos.sobreOk
                    } else {
                        ColoresOperativos.tintaSuave
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaConmutador() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ConmutadorSegmentado(
                opciones = listOf("Sanidad", "Alimentación"),
                seleccionada = "Sanidad",
                onSeleccionar = {},
                etiquetaDe = { it }
            )
            ConmutadorSegmentado(
                opciones = listOf("Báscula", "Cinta", "Ojo"),
                seleccionada = "Báscula",
                onSeleccionar = {},
                etiquetaDe = { it }
            )
            PestanasTaurus(
                opciones = listOf("Resumen", "Pesajes", "Sanidad", "Movimientos"),
                seleccionada = "Resumen",
                onSeleccionar = {},
                etiquetaDe = { it }
            )
        }
    }
}
