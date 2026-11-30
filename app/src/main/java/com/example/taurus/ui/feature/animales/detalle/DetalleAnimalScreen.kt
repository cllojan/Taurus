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
import com.example.taurus.core.util.moneda
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.EstiloBoton
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.components.TarjetaTaurus

@Composable
fun DetalleAnimalScreen(
    uiState: DetalleAnimalUiState,
    onEditar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unidad = LocalUnidadPeso.current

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
                        TarjetaTaurus {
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

                item {
                    TarjetaTaurus {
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
                        FilaDato(
                            "Peso ingreso",
                            animal.pesoIngreso?.let { unidad.formatear(it) } ?: "-"
                        )
                        FilaDato("Precio compra", animal.precioCompra?.moneda() ?: "-")
                    }
                }

                item {
                    TarjetaTaurus {
                        Text("Desempeno", style = MaterialTheme.typography.titleMedium)
                        FilaDato("Peso actual", unidad.formatear(metricas.pesoActualKg))
                        FilaDato("Peso base", unidad.formatear(metricas.pesoBaseKg))
                        FilaDato("Ganancia total", unidad.formatear(metricas.gananciaTotalKg))
                        FilaDato("GDP", unidad.formatearPorDia(metricas.gdpKgDia))
                        FilaDato("Dias en finca", metricas.diasEnFinca.toString())
                        FilaDato("Ultimo pesaje", metricas.fechaUltimoPesaje.formatoCortoOGuion())
                    }
                }

                // Justo despues del desempeno y antes del historial: el peso
                // dice si esta listo, y esto dice a cuanto hay que venderlo.
                uiState.rentabilidad?.let { rentabilidad ->
                    item {
                        TarjetaTaurus {
                            Text("Plata", style = MaterialTheme.typography.titleMedium)
                            val costo = rentabilidad.costo
                            FilaDato("Costo de compra", costo.costoCompra.moneda())
                            FilaDato("Sanidad", costo.costoSanidad.moneda())
                            // Su parte del alimento echado en los potreros
                            // por los que paso, repartido entre los que
                            // estaban ahi cada dia.
                            FilaDato("Alimentacion", costo.costoAlimentacion.moneda())
                            FilaDato("Costo total", costo.costoTotal.moneda())

                            if (rentabilidad.vendido) {
                                FilaDato(
                                    "Ingreso de la venta",
                                    rentabilidad.ingresoVenta?.moneda() ?: "-"
                                )
                                FilaDato("Margen", rentabilidad.margen?.moneda() ?: "-")
                            } else {
                                // El numero que hace falta con el
                                // comerciante delante.
                                FilaDato(
                                    "Precio minimo por kilo",
                                    rentabilidad.precioMinimoKg?.moneda() ?: "-"
                                )
                                FilaDato(
                                    "Valor estimado hoy",
                                    rentabilidad.valorEstimado?.moneda()
                                        ?: "sin ventas para estimar"
                                )
                            }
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
                    FilaDato(pesaje.fecha.formatoCorto(), unidad.formatear(pesaje.pesoKg))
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

                // Antes del historial de potreros: primero la etapa, que es la
                // lectura gruesa, y despues el detalle de potreros.
                item {
                    Text("Etapas", style = MaterialTheme.typography.titleMedium)
                }
                if (detalle.etapas.isEmpty()) {
                    item { TextoVacio("Sin ubicación registrada.") }
                }
                items(detalle.etapas, key = { "${it.nombreFinca}-${it.desde}" }) { etapa ->
                    FilaDato(
                        etiqueta = buildString {
                            append(etapa.nombreFinca)
                            if (etapa.rotaciones > 1) append(" · ${etapa.rotaciones} potreros")
                            if (etapa.abierto) append(" · aquí ahora")
                        },
                        valor = "${etapa.desde.formatoCorto()} · ${etapa.dias} días"
                    )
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

                // Al pie y no arriba: la ficha se abre para consultar, y editar
                // es la excepcion. Es la via para completar el arete o el
                // precio que la captura rapida del lote dejo en blanco.
                item {
                    BotonTactico(
                        texto = "Editar ficha",
                        onClick = onEditar,
                        estilo = EstiloBoton.SECUNDARIO,
                        modifier = Modifier.fillMaxWidth()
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
