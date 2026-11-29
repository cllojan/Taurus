package com.example.taurus.ui.feature.animales.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taurus.core.util.kg
import com.example.taurus.core.util.kgPorDia
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.IndicadorCarga

@Composable
fun AnimalesScreen(
    uiState: AnimalesUiState,
    onBusquedaCambiada: (String) -> Unit,
    onFiltroCambiado: (FiltroAnimales?) -> Unit,
    onAnimalSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.busqueda,
            onValueChange = onBusquedaCambiada,
            label = { Text("Buscar por codigo, arete, apodo o chip") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.filtro == null,
                    onClick = { onFiltroCambiado(null) },
                    label = { Text("Todos") }
                )
            }
            items(FiltroAnimales.entries.toList()) { chip ->
                FilterChip(
                    selected = uiState.filtro == chip,
                    onClick = { onFiltroCambiado(chip) },
                    label = { Text(chip.etiqueta) }
                )
            }
        }

        when {
            uiState.cargando -> IndicadorCarga()
            uiState.animales.isEmpty() -> PantallaVacia(
                titulo = "Sin animales",
                descripcion = "Todavía no hay ningún animal registrado. " +
                    "Agrega el primero para empezar a medir la ceba."
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.animales, key = { it.animal.id }) { item ->
                    TarjetaAnimal(item, onClick = { onAnimalSeleccionado(item.animal.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaAnimal(item: AnimalConMetricas, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = item.animal.etiquetaVisible, style = MaterialTheme.typography.titleSmall)
                Text(text = item.pesoActualKg.kg(), style = MaterialTheme.typography.titleSmall)
            }
            Text(
                text = "${item.nombreRaza} - ${item.animal.sexo.etiqueta} - ${item.animal.estado.etiqueta}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "GDP ${item.gdpKgDia.kgPorDia()} - ${item.diasEnFinca} dias en finca " +
                    "- ${item.nombrePotrero}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
