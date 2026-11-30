package com.example.taurus.ui.feature.pesajes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.components.TarjetaTaurus

@Composable
fun PesajesScreen(
    uiState: PesajesUiState,
    modifier: Modifier = Modifier
) {
    // Kilogramos o arrobas, segun configuracion. Los pesos llegan siempre
    // en kilogramos y se escriben en la unidad que eligio la finca.
    val unidad = LocalUnidadPeso.current
    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.pesajes.isEmpty() -> PantallaVacia(
            titulo = "Sin pesajes",
            descripcion = "Todavía no hay ningún pesaje registrado. " +
                "Anota la báscula de cada jornada para calcular la ganancia diaria.",
            modifier = modifier
        )
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.pesajes, key = { it.pesaje.id }) { item ->
                TarjetaTaurus {
                    Text(
                        text = item.animal?.etiquetaVisible ?: "Animal eliminado",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${item.pesaje.fecha.formatoCorto()} - ${unidad.formatear(item.pesaje.pesoKg)}" +
                            (item.pesaje.metodo?.let { " - ${it.etiqueta}" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    item.responsable?.let { responsable ->
                        Text(
                            text = "Registro: ${responsable.nombreCompleto}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item.pesaje.observaciones?.let { nota ->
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
