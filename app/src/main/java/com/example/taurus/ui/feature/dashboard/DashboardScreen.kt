package com.example.taurus.ui.feature.dashboard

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
import com.example.taurus.core.util.moneda
import com.example.taurus.domain.model.ResumenPotrero
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.TarjetaMetrica
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.components.TarjetaTaurus

/**
 * Tablero de la explotacion. Solo renderiza [DashboardUiState]; no calcula nada.
 */
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier
) {
    // Kilogramos o arrobas, segun configuracion. Los pesos llegan siempre
    // en kilogramos y se escriben en la unidad que eligio la finca.
    val unidad = LocalUnidadPeso.current

    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    val resumen = uiState.resumen

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.error != null) {
            item {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(
                    titulo = "Animales en finca",
                    valor = resumen.totalAnimalesActivos.toString(),
                    detalle = "${resumen.potrerosOcupados} potreros ocupados",
                    modifier = Modifier.weight(1f)
                )
                TarjetaMetrica(
                    titulo = "Peso promedio",
                    valor = unidad.formatear(resumen.pesoPromedioKg),
                    detalle = "Total ${unidad.formatear(resumen.pesoTotalKg, decimales = 0)}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(
                    titulo = "GDP promedio",
                    valor = unidad.formatearPorDia(resumen.gdpPromedioKgDia),
                    detalle = "Ganancia diaria del hato",
                    modifier = Modifier.weight(1f)
                )
                TarjetaMetrica(
                    titulo = "Listos para venta",
                    valor = resumen.animalesListosParaVenta.toString(),
                    detalle = "Revisar precios",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(
                    titulo = "Alimento del mes",
                    valor = resumen.costoSuministrosMes.moneda(),
                    detalle = "Salidas de almacen a potrero",
                    modifier = Modifier.weight(1f)
                )
                TarjetaMetrica(
                    titulo = "En retiro",
                    valor = resumen.animalesEnRetiro.toString(),
                    detalle = "No pueden ir a faena",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Potreros ocupados",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(uiState.potrerosConAnimales, key = { it.potrero.id }) { resumenPotrero ->
            TarjetaResumenPotrero(resumenPotrero)
        }
    }
}

@Composable
private fun TarjetaResumenPotrero(resumen: ResumenPotrero) {
    val unidad = LocalUnidadPeso.current
    TarjetaTaurus {
        Text(text = resumen.potrero.nombre, style = MaterialTheme.typography.titleSmall)
        Text(
            text = resumen.finca?.nombre ?: "Sin finca asignada",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${resumen.totalAnimales} animales - " +
                "${unidad.formatear(resumen.pesoPromedioKg)} prom - ${unidad.formatearPorDia(resumen.gdpPromedioKgDia)}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (resumen.sobrecupo > 0) {
            Text(
                text = "Sobrecupo: ${resumen.sobrecupo} animales por encima de la capacidad",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
