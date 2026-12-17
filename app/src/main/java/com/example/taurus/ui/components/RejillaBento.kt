package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/** Un acceso de la rejilla bento. */
data class AccesoBento(
    val etiqueta: String,
    @param:DrawableRes val icono: Int,
    val onClick: () -> Unit
)

/**
 * Rejilla bento: los accesos de la pantalla de inicio, tres por fila.
 *
 * Reemplaza a la lista de enlaces en texto. La diferencia practica es el blanco
 * tactil: un tile de 96dp se acierta con el pulgar sin mirar, y una fila de
 * texto de 48dp no.
 *
 * Se construye por filas de tres en vez de con `LazyVerticalGrid` porque va
 * dentro de una pantalla que ya se desplaza, y anidar dos contenedores que
 * hacen scroll en el mismo eje revienta en tiempo de ejecucion.
 *
 * @param columnas tres en telefono. En tableta el sistema de diseño pide seis,
 *   que es lo mismo con otro numero aqui.
 */
@Composable
fun RejillaBento(
    accesos: List<AccesoBento>,
    modifier: Modifier = Modifier,
    columnas: Int = 3
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
    ) {
        accesos.chunked(columnas).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                fila.forEach { acceso ->
                    TileBento(acceso = acceso, modifier = Modifier.weight(1f))
                }
                // Rellena la ultima fila incompleta para que los tiles no se
                // estiren: tres de 1/3 y no dos de 1/2.
                repeat(columnas - fila.size) {
                    Column(modifier = Modifier.weight(1f)) {}
                }
            }
        }
    }
}

/**
 * Tile de la rejilla: icono de 32dp arriba, etiqueta debajo.
 *
 * El icono lleva el color de lo que abre -- verde lo corriente, ambar la
 * sanidad -- y nunca un color inventado para la ocasion.
 */
@Composable
fun TileBento(
    acceso: AccesoBento,
    modifier: Modifier = Modifier,
    tinteIcono: Color = ColoresOperativos.ok
) {
    Column(
        modifier = modifier
            .heightIn(min = Dimensiones.tileAlto)
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = acceso.onClick)
            .padding(Dimensiones.espacioMD),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconoTaurus(
            icono = acceso.icono,
            contentDescription = null,
            tinte = tinteIcono,
            lado = Dimensiones.iconoGrande
        )
        Text(
            text = acceso.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = ColoresOperativos.tinta,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = Dimensiones.espacioSM)
        )
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaBento() {
    TaurusTheme {
        RejillaBento(
            modifier = Modifier.padding(Dimensiones.margen),
            accesos = listOf(
                AccesoBento("Animales", IconosTaurus.animales) {},
                AccesoBento("Pesaje", IconosTaurus.pesaje) {},
                AccesoBento("Mover", IconosTaurus.mover) {},
                AccesoBento("Sanidad", IconosTaurus.sanidad) {},
                AccesoBento("Insumos", IconosTaurus.insumos) {},
                AccesoBento("Compra y venta", IconosTaurus.dinero) {}
            )
        )
    }
}
