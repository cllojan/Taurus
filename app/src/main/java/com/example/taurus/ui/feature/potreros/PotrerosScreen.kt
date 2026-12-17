package com.example.taurus.ui.feature.potreros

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
import com.example.taurus.core.util.moneda
import com.example.taurus.core.util.redondear
import com.example.taurus.domain.model.ResumenPotrero
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.components.TarjetaTaurus
import com.example.taurus.ui.theme.Dimensiones

@Composable
fun PotrerosScreen(
    uiState: PotrerosUiState,
    modifier: Modifier = Modifier
) {
    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.potreros.isEmpty() -> PantallaVacia(
            titulo = "Sin potreros",
            descripcion = "Todavía no hay ningún potrero creado. " +
                "Agrega los de la finca para ubicar a los animales y comparar su rendimiento.",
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
            items(uiState.potreros, key = { it.potrero.id }) { resumen ->
                TarjetaPotrero(resumen)
            }
        }
    }
}

@Composable
private fun TarjetaPotrero(resumen: ResumenPotrero) {
    val unidad = LocalUnidadPeso.current
    val potrero = resumen.potrero

    TarjetaTaurus {
        Text(potrero.nombre, style = MaterialTheme.typography.titleMedium)
        Text(
            text = listOfNotNull(
                resumen.finca?.nombre,
                potrero.tipoPasto,
                potrero.areaHa?.let { "${it.redondear(1)} ha" }
            ).joinToString(" - ").ifBlank { "Sin datos del potrero" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = Dimensiones.espacioSM)
        )

        FilaDato("Animales", resumen.totalAnimales.toString())
        potrero.capacidadAnimales?.let { FilaDato("Capacidad", it.toString()) }
        resumen.cargaAnimalPorHa?.let {
            FilaDato("Carga animal", "${it.redondear(2)} cab/ha")
        }
        FilaDato("Peso promedio", unidad.formatear(resumen.pesoPromedioKg))
        FilaDato("GDP promedio", unidad.formatearPorDia(resumen.gdpPromedioKgDia))
        FilaDato(
            "Ganancia del grupo",
            unidad.formatear(resumen.kgGanadosTotal)
        )
        FilaDato("Alimento entregado", resumen.cantidadSuministrada.redondear(1).toString())
        FilaDato("Costo alimento", resumen.costoSuministros.moneda())
        FilaDato("Costo por kilo ganado", resumen.costoPorKgGanado?.moneda() ?: "-")

        if (resumen.sobrecupo > 0) {
            Text(
                text = "Sobrecupo: ${resumen.sobrecupo} animales por encima de la capacidad",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
        }
    }
}
