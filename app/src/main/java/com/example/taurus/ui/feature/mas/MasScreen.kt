package com.example.taurus.ui.feature.mas

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.example.taurus.ui.components.IconoTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/** Una entrada del menu "Mas". */
data class OpcionMas(
    val titulo: String,
    val descripcion: String,
    @param:DrawableRes val icono: Int,
    val ruta: String
)

/**
 * Menu de las secciones que no caben en la barra inferior.
 *
 * La barra solo lleva cinco destinos porque se pulsa con guante; lo que se usa
 * pocas veces al mes vive aqui, en filas de 72dp que se leen de corrido.
 */
@Composable
fun MasScreen(
    opciones: List<OpcionMas>,
    onOpcionSeleccionada: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimensiones.margen,
            end = Dimensiones.margen,
            top = Dimensiones.espacioLG,
            bottom = Dimensiones.zonaPulgar
        ),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
    ) {
        items(opciones, key = { it.ruta }) { opcion ->
            FilaOpcion(opcion = opcion, onClick = { onOpcionSeleccionada(opcion.ruta) })
        }
    }
}

@Composable
private fun FilaOpcion(opcion: OpcionMas, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Dimensiones.filaAlto)
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimensiones.espacioLG,
                vertical = Dimensiones.espacioMD
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
    ) {
        IconoTaurus(
            icono = opcion.icono,
            contentDescription = null,
            tinte = ColoresOperativos.ok,
            lado = Dimensiones.iconoGrande
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = opcion.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = ColoresOperativos.tinta
            )
            Text(
                text = opcion.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave
            )
        }
        IconoTaurus(
            icono = IconosTaurus.avanzar,
            contentDescription = null,
            tinte = ColoresOperativos.tintaSuave
        )
    }
}

@Preview(widthDp = 412, backgroundColor = 0xFFFAF9F6, showBackground = true)
@Composable
private fun VistaMas() {
    TaurusTheme {
        MasScreen(
            opciones = listOf(
                OpcionMas(
                    "Pesajes", "Báscula, cinta y ganancia diaria",
                    IconosTaurus.pesaje, "pesajes"
                ),
                OpcionMas(
                    "Sanidad", "Tratamientos y días de retiro",
                    IconosTaurus.sanidad, "sanidad"
                ),
                OpcionMas(
                    "Alimentación", "Entregas de alimento por potrero",
                    IconosTaurus.alimentacion, "alimentacion"
                )
            ),
            onOpcionSeleccionada = {}
        )
    }
}
