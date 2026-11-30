package com.example.taurus.ui.feature.insumos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taurus.core.util.redondear
import com.example.taurus.domain.usecase.inventario.InsumoConStock
import com.example.taurus.ui.components.BarraNivel
import com.example.taurus.ui.components.EtiquetaEstado
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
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
 */
@Composable
fun InsumosScreen(
    uiState: InsumosUiState,
    onFamiliaCambiada: (FamiliaInsumo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = uiState.familia.ordinal) {
            FamiliaInsumo.entries.forEach { familia ->
                Tab(
                    selected = familia == uiState.familia,
                    onClick = { onFamiliaCambiada(familia) },
                    text = {
                        Text(
                            text = familia.titulo,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }

        when {
            uiState.cargando -> IndicadorCarga()
            uiState.visibles.isEmpty() -> PantallaVacia(
                titulo = "Sin insumos de " + uiState.familia.titulo.lowercase(),
                descripcion = "Todavía no hay ningún producto de esta familia en el almacén. " +
                    "Agrégalo al registrar una compra de insumos."
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(Dimensiones.margen),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
            ) {
                if (uiState.bajoMinimo > 0) {
                    item {
                        EtiquetaEstado(
                            texto = if (uiState.bajoMinimo == 1) {
                                "1 insumo bajo mínimo"
                            } else {
                                "${uiState.bajoMinimo} insumos bajo mínimo"
                            },
                            nivel = NivelEstado.PELIGRO
                        )
                    }
                }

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
    val forma = MaterialTheme.shapes.large

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(ColoresOperativos.lienzo)
            .background(ColoresOperativos.lienzoApoyo, forma)
            .padding(Dimensiones.espacioSM)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = ColoresOperativos.tinta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.insumo.principioActivo
                        ?: item.insumo.presentacion
                        ?: item.tipo?.nombre
                        ?: "Sin principio activo",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColoresOperativos.bordeFuerte,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = item.stock.redondear(1).toString(),
                    style = TipografiaTaurus.identificador,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = " " + item.unidad,
                    style = MaterialTheme.typography.labelMedium,
                    color = ColoresOperativos.tinta
                )
            }
        }

        BarraNivel(
            proporcion = item.proporcion,
            nivel = nivel,
            modifier = Modifier.padding(top = Dimensiones.espacioXS)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.insumo.stockMinimo
                    ?.let { "Mínimo " + it.redondear(1) + " " + item.unidad }
                    ?: "Sin mínimo definido",
                style = MaterialTheme.typography.labelSmall,
                color = ColoresOperativos.bordeFuerte
            )
            if (item.bajoMinimo) {
                EtiquetaEstado(texto = "Bajo mínimo", nivel = NivelEstado.PELIGRO)
            } else if (item.cercaDelMinimo) {
                EtiquetaEstado(texto = "Por reponer", nivel = NivelEstado.ADVERTENCIA)
            }
        }
    }
}
