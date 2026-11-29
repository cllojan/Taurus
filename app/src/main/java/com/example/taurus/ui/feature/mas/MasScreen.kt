package com.example.taurus.ui.feature.mas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme

/** Una entrada del menu "Mas". */
data class OpcionMas(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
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
        contentPadding = PaddingValues(Dimensiones.margen),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        items(opciones, key = { it.ruta }) { opcion ->
            FilaOpcion(opcion = opcion, onClick = { onOpcionSeleccionada(opcion.ruta) })
        }
    }
}

@Composable
private fun FilaOpcion(opcion: OpcionMas, onClick: () -> Unit) {
    val forma = MaterialTheme.shapes.large
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Dimensiones.filaAlto)
            .clip(forma)
            .background(ColoresOperativos.lienzo)
            .border(Dimensiones.borde, ColoresOperativos.bordeSuave, forma)
            .clickable(onClick = onClick)
            .padding(Dimensiones.espacioSM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        Icon(
            imageVector = opcion.icono,
            contentDescription = null,
            tint = ColoresOperativos.ok,
            modifier = Modifier.size(32.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = opcion.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = ColoresOperativos.tinta
            )
            Text(
                text = opcion.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = ColoresOperativos.tinta
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ColoresOperativos.tinta,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaMas() {
    TaurusTheme {
        MasScreen(
            opciones = listOf(
                OpcionMas("Pesajes", "Báscula, cinta y ganancia diaria", Icons.Filled.DateRange, "pesajes"),
                OpcionMas("Sanidad", "Tratamientos y días de retiro", Icons.Filled.Favorite, "sanidad"),
                OpcionMas("Alimentación", "Entregas de alimento por potrero", Icons.Filled.ShoppingCart, "alimentacion")
            ),
            onOpcionSeleccionada = {}
        )
    }
}
