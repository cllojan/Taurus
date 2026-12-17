package com.example.taurus.ui.feature.sanidad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.taurus.core.util.formatoCorto
import com.example.taurus.core.util.formatoCortoOGuion
import com.example.taurus.domain.usecase.sanidad.TratamientoDetallado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.TarjetaMetrica
import com.example.taurus.ui.components.TarjetaTaurus
import com.example.taurus.ui.theme.Dimensiones

@Composable
fun SanidadScreen(
    uiState: SanidadUiState,
    modifier: Modifier = Modifier
) {
    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.tratamientos.isEmpty() -> PantallaVacia(
            titulo = "Sin tratamientos",
            descripcion = "Todavía no hay ningún tratamiento registrado. " +
                "Agrega vacunas, desparasitaciones y curaciones para controlar los días de retiro.",
            modifier = modifier
        )
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimensiones.margen,
                end = Dimensiones.margen,
                top = Dimensiones.espacioLG,
                bottom = Dimensiones.zonaPulgar
            ),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
        ) {
            val enRetiro = uiState.enRetiro()

            item {
                TarjetaMetrica(
                    titulo = "Animales en retiro",
                    valor = enRetiro.map { it.tratamiento.idAnimal }.distinct().size.toString(),
                    detalle = "No pueden destinarse a consumo"
                )
            }

            items(uiState.tratamientos, key = { it.tratamiento.id }) { item ->
                TarjetaTratamiento(item)
            }
        }
    }
}

@Composable
private fun TarjetaTratamiento(item: TratamientoDetallado) {
    val tratamiento = item.tratamiento

    TarjetaTaurus {
        Text(
            text = item.nombreEnfermedad,
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = item.animal?.etiquetaVisible ?: "Animal eliminado",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FilaDato("Fecha", tratamiento.fecha.formatoCorto())
        FilaDato("Estado", tratamiento.estado.etiqueta)
        FilaDato("Sintomas", tratamiento.sintomas ?: "-")
        FilaDato("Fin de retiro", tratamiento.fechaFinRetiroCarne.formatoCortoOGuion())

        if (item.insumosAplicados.isNotEmpty()) {
            Text(
                text = "Insumos aplicados",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
            item.insumosAplicados.forEach { aplicado ->
                FilaDato(
                    aplicado.nombreInsumo,
                    listOfNotNull(
                        aplicado.detalle.dosis?.let { dosis ->
                            "$dosis ${aplicado.detalle.unidad.orEmpty()}".trim()
                        },
                        aplicado.detalle.viaAplicacion?.etiqueta
                    ).joinToString(" - ").ifBlank { "-" }
                )
            }
        }

        if (item.enRetiro()) {
            Text(
                text = "En periodo de retiro",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
        }
    }
}
