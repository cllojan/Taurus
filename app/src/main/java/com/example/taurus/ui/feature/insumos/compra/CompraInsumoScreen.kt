package com.example.taurus.ui.feature.insumos.compra

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta

/**
 * Compra de insumos: la reposicion de bodega.
 *
 * Lo primero que se ve es qué está bajo mínimo, porque es lo que se vino a
 * comprar. Cada linea suma al inventario al guardar.
 */
@Composable
fun CompraInsumoScreen(
    uiState: CompraInsumoUiState,
    onProveedorCambiado: (String) -> Unit,
    onFacturaCambiada: (String) -> Unit,
    onLineaCambiada: (Int, LineaFormulario) -> Unit,
    onAgregarLinea: () -> Unit,
    onQuitarLinea: (Int) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    PantallaFormulario(
        textoAccion = if (uiState.guardando) "Guardando..." else "Registrar compra",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        if (uiState.bajoMinimo.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ColoresOperativos.advertencia)
                    .padding(Dimensiones.espacioSM)
            ) {
                Text(
                    text = "BAJO MINIMO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ColoresOperativos.tinta
                )
                uiState.bajoMinimo.forEach { item ->
                    Text(
                        text = "${item.nombre}: ${item.stock.toInt()} ${item.unidad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColoresOperativos.tinta
                    )
                }
            }
        }

        SelectorTaurus(
            rotulo = "Proveedor",
            opciones = uiState.proveedores,
            seleccionada = uiState.proveedores.firstOrNull { it.id == uiState.idProveedor },
            onSeleccion = { onProveedorCambiado(it.id) },
            textoDe = { it.nombre }
        )
        CampoTaurus(
            valor = uiState.numeroFactura,
            onValorChange = onFacturaCambiada,
            rotulo = "Numero de factura",
            marcador = "001-001-0001234"
        )

        Text(
            text = "PRODUCTOS",
            style = MaterialTheme.typography.labelSmall,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(top = Dimensiones.espacioSM)
        )

        uiState.lineas.forEachIndexed { indice, linea ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FormaTarjeta)
                    .background(ColoresOperativos.lienzoApoyo)
                    .padding(Dimensiones.rellenoTarjeta),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
            ) {
                SelectorTaurus(
                    rotulo = "Producto",
                    opciones = uiState.insumos,
                    seleccionada = uiState.insumos.firstOrNull { it.insumo.id == linea.idInsumo },
                    onSeleccion = { onLineaCambiada(indice, linea.copy(idInsumo = it.insumo.id)) },
                    textoDe = { "${it.nombre} · ${it.stock.toInt()} ${it.unidad}" }
                )
                CampoTaurus(
                    valor = linea.cantidad,
                    onValorChange = { onLineaCambiada(indice, linea.copy(cantidad = it)) },
                    rotulo = "Cantidad" + uiState.unidadDe(linea.idInsumo)
                        .takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty(),
                    numerico = true
                )
                CampoTaurus(
                    valor = linea.costoUnitario,
                    onValorChange = { onLineaCambiada(indice, linea.copy(costoUnitario = it)) },
                    rotulo = "Costo unitario",
                    numerico = true,
                    soporte = linea.subtotal?.let { "Subtotal: $${"%.2f".format(it)}" }
                )
                CampoTaurus(
                    valor = linea.loteFabricante,
                    onValorChange = { onLineaCambiada(indice, linea.copy(loteFabricante = it)) },
                    rotulo = "Lote del fabricante"
                )
                if (uiState.lineas.size > 1) {
                    TextButton(onClick = { onQuitarLinea(indice) }) {
                        Text("Quitar producto", color = ColoresOperativos.peligro)
                    }
                }
            }
        }

        OutlinedButton(onClick = onAgregarLinea, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar otro producto")
        }

        if (uiState.total > 0) {
            Text(
                text = "Total: $${"%.2f".format(uiState.total)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ColoresOperativos.tinta,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
        }
    }
}
