package com.example.taurus.ui.feature.animales.detalle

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
import com.example.taurus.core.util.formatoCortoOGuion
import com.example.taurus.core.util.kg
import com.example.taurus.core.util.kgPorDia
import com.example.taurus.core.util.moneda
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga

@Composable
fun DetalleAnimalScreen(
    uiState: DetalleAnimalUiState,
    modifier: Modifier = Modifier
) {
    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.noEncontrado -> PantallaVacia(
            titulo = "Animal no encontrado",
            descripcion = "Pudo haberse eliminado desde otra pantalla.",
            modifier = modifier
        )
        uiState.detalle == null -> PantallaVacia(
            titulo = "No se pudo cargar",
            descripcion = uiState.error,
            modifier = modifier
        )
        else -> {
            val detalle = uiState.detalle
            val metricas = detalle.metricas
            val animal = metricas.animal
            val enRetiro = detalle.tratamientosEnRetiro()

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Lo primero que debe verse: si el animal puede ir a faena.
                if (enRetiro.isNotEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "En periodo de retiro",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "No puede destinarse a consumo hasta el " +
                                        enRetiro.mapNotNull { it.fechaFinRetiroCarne }
                                            .max()
                                            .formatoCorto(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(animal.etiquetaVisible, style = MaterialTheme.typography.titleLarge)
                            FilaDato("Codigo interno", animal.codigoInterno)
                            FilaDato("Arete", animal.arete ?: "-")
                            FilaDato("Chip", animal.chip ?: "-")
                            FilaDato("Raza", metricas.nombreRaza)
                            FilaDato("Sexo", animal.sexo.etiqueta)
                            FilaDato("Estado", animal.estado.etiqueta)
                            FilaDato("Potrero", metricas.nombrePotrero)
                            FilaDato("Origen", animal.origen?.etiqueta ?: "-")
                            FilaDato("Nacimiento", animal.fechaNacimiento.formatoCortoOGuion())
                            FilaDato("Edad", animal.edadMeses()?.let { "$it meses" } ?: "-")
                            FilaDato("Ingreso", animal.fechaIngreso.formatoCorto())
                            FilaDato("Peso ingreso", animal.pesoIngreso?.kg() ?: "-")
                            FilaDato("Precio compra", animal.precioCompra?.moneda() ?: "-")
                        }
                    }
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Desempeno", style = MaterialTheme.typography.titleMedium)
                            FilaDato("Peso actual", metricas.pesoActualKg.kg())
                            FilaDato("Peso base", metricas.pesoBaseKg.kg())
                            FilaDato("Ganancia total", metricas.gananciaTotalKg.kg())
                            FilaDato("GDP", metricas.gdpKgDia.kgPorDia())
                            FilaDato("Dias en finca", metricas.diasEnFinca.toString())
                            FilaDato("Ultimo pesaje", metricas.fechaUltimoPesaje.formatoCortoOGuion())
                        }
                    }
                }

                item {
                    Text("Historial de pesajes", style = MaterialTheme.typography.titleMedium)
                }
                if (detalle.pesajes.isEmpty()) {
                    item { TextoVacio("Aun no hay pesajes registrados.") }
                }
                items(detalle.pesajes, key = { it.id }) { pesaje ->
                    FilaDato(pesaje.fecha.formatoCorto(), pesaje.pesoKg.kg())
                }

                item {
                    Text("Sanidad", style = MaterialTheme.typography.titleMedium)
                }
                if (detalle.tratamientos.isEmpty()) {
                    item { TextoVacio("Sin tratamientos registrados.") }
                }
                items(detalle.tratamientos, key = { it.id }) { tratamiento ->
                    FilaDato(
                        "${tratamiento.fecha.formatoCorto()} - ${tratamiento.estado.etiqueta}",
                        tratamiento.motivo ?: "Sin motivo"
                    )
                }

                item {
                    Text("Eventos de manejo", style = MaterialTheme.typography.titleMedium)
                }
                if (detalle.eventos.isEmpty()) {
                    item { TextoVacio("Sin eventos de manejo.") }
                }
                items(detalle.eventos, key = { it.id }) { evento ->
                    FilaDato(evento.fecha.formatoCorto(), evento.observaciones ?: "-")
                }

                item {
                    Text("Historial de potreros", style = MaterialTheme.typography.titleMedium)
                }
                if (detalle.estancias.isEmpty()) {
                    item { TextoVacio("Sin estancias registradas.") }
                }
                items(detalle.estancias, key = { it.id }) { estancia ->
                    FilaDato(
                        "${estancia.fechaEntrada.formatoCorto()} - " +
                            estancia.fechaSalida.formatoCortoOGuion(),
                        "${estancia.diasDeEstancia()} dias"
                    )
                }
            }
        }
    }
}

@Composable
private fun TextoVacio(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
