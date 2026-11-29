package com.example.taurus.ui.feature.alimentacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taurus.core.util.formatoCorto
import com.example.taurus.core.util.moneda
import com.example.taurus.core.util.redondear
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.TarjetaMetrica

/**
 * Alimentacion: lo que ha salido del almacen hacia cada potrero.
 *
 * La cantidad se muestra con la unidad de medida del insumo (kg de concentrado,
 * ml de un producto liquido) y no en kilos fijos, porque en el modelo cada
 * insumo define su propia unidad.
 */
@Composable
fun AlimentacionScreen(
    uiState: AlimentacionUiState,
    modifier: Modifier = Modifier
) {
    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.suministros.isEmpty() -> PantallaVacia(
            titulo = "Sin suministros",
            descripcion = "Todavía no se ha registrado ninguna entrega de alimento. " +
                "Anota lo que sale del almacén hacia cada potrero para costear la ceba.",
            modifier = modifier
        )
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(
                        titulo = "Entregas",
                        valor = uiState.suministros.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    TarjetaMetrica(
                        titulo = "Costo acumulado",
                        valor = uiState.costoTotal.moneda(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(uiState.suministros, key = { it.suministro.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.nombreInsumo,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = item.nombrePotrero,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.suministro.fecha.formatoCorto()} - " +
                                "${item.suministro.cantidad.redondear(1)} ${item.unidad} - " +
                                item.costo.moneda(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        item.suministro.observaciones?.let { nota ->
                            Text(
                                text = nota,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
