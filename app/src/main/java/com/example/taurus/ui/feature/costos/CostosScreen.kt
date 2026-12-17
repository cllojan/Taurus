package com.example.taurus.ui.feature.costos

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TipografiaTaurus
import java.time.format.DateTimeFormatter

/**
 * Gastos generales: lo que cuesta la operacion y no un animal.
 *
 * Alta e historial en la misma pantalla, porque se usan juntos: se registra el
 * jornal del mes mirando el del mes anterior. El total del mes va arriba.
 */
@Composable
fun CostosScreen(
    uiState: CostosUiState,
    onCategoriaCambiada: (String) -> Unit,
    onFincaCambiada: (String?) -> Unit,
    onMontoCambiado: (String) -> Unit,
    onDescripcionCambiada: (String) -> Unit,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    val formato = DateTimeFormatter.ofPattern("d MMM")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColoresOperativos.lienzoApoyo)
                .padding(Dimensiones.margen)
        ) {
            Text(
                text = "Gastado este mes",
                style = TipografiaTaurus.rotuloDato,
                color = ColoresOperativos.tintaSuave
            )
            Text(
                text = "$${"%.2f".format(uiState.totalDelMes)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ColoresOperativos.tinta
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            item {
                SelectorTaurus(
                    rotulo = "Categoria",
                    opciones = uiState.categorias,
                    seleccionada = uiState.categorias.firstOrNull { it.id == uiState.idCategoria },
                    onSeleccion = { onCategoriaCambiada(it.id) },
                    textoDe = { "${it.nombre} (${it.tipo?.etiqueta ?: "sin tipo"})" }
                )
            }
            item {
                // Opcional a proposito: un jornal es de una finca, pero un
                // flete al matadero puede ser de la explotacion entera.
                SelectorTaurus(
                    rotulo = "Finca",
                    opciones = uiState.fincas,
                    seleccionada = uiState.fincas.firstOrNull { it.id == uiState.idFinca },
                    onSeleccion = { onFincaCambiada(it.id) },
                    textoDe = { it.nombre },
                    marcador = "Toda la explotacion"
                )
            }
            item {
                CampoTaurus(
                    valor = uiState.monto,
                    onValorChange = onMontoCambiado,
                    rotulo = "Monto",
                    numerico = true
                )
            }
            item {
                CampoTaurus(
                    valor = uiState.descripcion,
                    onValorChange = onDescripcionCambiada,
                    rotulo = "Descripcion",
                    marcador = "Jornal mensual"
                )
            }
            item {
                BotonTactico(
                    texto = if (uiState.guardando) "Guardando..." else "Registrar gasto",
                    onClick = onGuardar,
                    habilitado = uiState.puedeGuardar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.costos.isNotEmpty()) {
                item {
                    Text(
                        text = "Historial",
                        style = MaterialTheme.typography.titleLarge,
                        color = ColoresOperativos.tinta,
                        modifier = Modifier.padding(top = Dimensiones.espacioMD)
                    )
                }
                items(uiState.costos, key = { it.costo.id }) { item ->
                    FilaDato(
                        etiqueta = buildString {
                            append(item.costo.fecha.format(formato))
                            append(" · ")
                            append(item.costo.descripcion ?: item.nombreCategoria)
                            item.nombreFinca?.let { append(" · $it") }
                        },
                        valor = "$${"%.2f".format(item.costo.monto)}"
                    )
                }
            }
        }
    }
}
