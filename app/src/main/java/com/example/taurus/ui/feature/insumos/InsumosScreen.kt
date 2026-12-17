package com.example.taurus.ui.feature.insumos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.example.taurus.core.util.redondear
import com.example.taurus.domain.usecase.inventario.InsumoConStock
import com.example.taurus.ui.components.BarraNivel
import com.example.taurus.ui.components.ConmutadorSegmentado
import com.example.taurus.ui.components.EtiquetaEstado
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.contenedor
import com.example.taurus.ui.components.tinta
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Insumos: lo que hay en el almacen, separado en sanidad y alimentacion.
 *
 * La cifra manda sobre el grafico: la existencia va grande a la derecha y la
 * barra solo sirve para ver de lejos si el producto esta por encima o por
 * debajo de su minimo.
 *
 * **La fila entera se tiñe cuando el insumo esta bajo minimo.** Es la unica
 * pantalla de la app donde pasa eso, y tiene su motivo: aqui el estado no es un
 * atributo del registro sino la razon de mirarlo. Una etiqueta pequeña en una
 * fila entre quince se pierde; una fila roja entre quince blancas, no.
 */
@Composable
fun InsumosScreen(
    uiState: InsumosUiState,
    onFamiliaCambiada: (FamiliaInsumo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
    ) {
        // Conmutador y no pestañas de Material: son dos opciones de las que no
        // se sale, y la capsula verde dice cual esta activa sin depender de una
        // raya de 3dp debajo del texto.
        ConmutadorSegmentado(
            opciones = FamiliaInsumo.entries.toList(),
            seleccionada = uiState.familia,
            onSeleccionar = onFamiliaCambiada,
            etiquetaDe = { it.titulo },
            modifier = Modifier.padding(
                start = Dimensiones.margen,
                end = Dimensiones.margen,
                top = Dimensiones.espacioLG
            )
        )

        when {
            uiState.cargando -> IndicadorCarga()
            uiState.visibles.isEmpty() -> PantallaVacia(
                titulo = "Sin insumos de " + uiState.familia.titulo.lowercase(),
                descripcion = "Todavía no hay ningún producto de esta familia en el almacén. " +
                    "Agrégalo al registrar una compra de insumos."
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Dimensiones.margen,
                    end = Dimensiones.margen,
                    bottom = Dimensiones.zonaPulgar
                ),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
            ) {
                items(uiState.visibles, key = { it.insumo.id }) { insumo ->
                    FilaInsumo(insumo)
                }
            }
        }
    }
}

@Composable
private fun FilaInsumo(item: InsumoConStock) {
    val nivel = when {
        item.bajoMinimo -> NivelEstado.PELIGRO
        item.cercaDelMinimo -> NivelEstado.ADVERTENCIA
        else -> NivelEstado.OK
    }

    // Solo el bajo minimo tiñe la fila. El "por reponer" se queda en el tono
    // normal y lo dice su cifra en ambar: si el ambar tambien pintara la fila,
    // en un almacen real media lista saldria de color y el rojo dejaria de
    // significar nada.
    val fondo = if (item.bajoMinimo) nivel.contenedor else ColoresOperativos.lienzoApoyo
    val tinta = if (item.bajoMinimo) nivel.tinta else ColoresOperativos.tinta
    val tintaSuave = if (item.bajoMinimo) nivel.tinta else ColoresOperativos.tintaSuave
    val tintaCifra: Color = when {
        item.bajoMinimo -> nivel.tinta
        item.cercaDelMinimo -> ColoresOperativos.advertencia
        else -> ColoresOperativos.tinta
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .background(fondo)
            .padding(Dimensiones.espacioLG),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
                ) {
                    Text(
                        text = item.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        color = tinta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.bajoMinimo) {
                        EtiquetaEstado(texto = "Bajo mínimo", nivel = NivelEstado.PELIGRO)
                    } else if (item.cercaDelMinimo) {
                        EtiquetaEstado(texto = "Por reponer", nivel = NivelEstado.ADVERTENCIA)
                    }
                }
                Text(
                    text = detalleDe(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = tintaSuave,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${item.stock.redondear(1)} ${item.unidad}",
                style = MaterialTheme.typography.titleLarge,
                color = tintaCifra
            )
        }

        BarraNivel(proporcion = item.proporcion, nivel = nivel)
    }
}

/** "Ivermectina · Mínimo 250 ml", en una linea. */
private fun detalleDe(item: InsumoConStock): String {
    val que = item.insumo.principioActivo
        ?: item.insumo.presentacion
        ?: item.tipo?.nombre
    val minimo = item.insumo.stockMinimo
        ?.let { "Mínimo " + it.redondear(1) + " " + item.unidad }
        ?: "Sin mínimo definido"
    return listOfNotNull(que, minimo).joinToString(" · ")
}
