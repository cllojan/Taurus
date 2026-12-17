package com.example.taurus.ui.feature.compras.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.example.taurus.domain.usecase.compra.CompraConAnimales
import com.example.taurus.ui.components.EtiquetaEstado
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.FranjaCondicion
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.LocalUnidadPeso
import java.time.format.DateTimeFormatter

/**
 * Historial de compras por lote.
 *
 * Los lotes a medio capturar van arriba y con etiqueta ambar: son trabajo
 * pendiente, no historial. Tocar uno vuelve a la captura de pesos y precios
 * exactamente donde se dejo.
 */
@Composable
fun ComprasScreen(
    uiState: ComprasUiState,
    onCompraSeleccionada: (String) -> Unit,
    onNuevaCompra: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        uiState.cargando -> IndicadorCarga()

        uiState.compras.isEmpty() -> PantallaVacia(
            titulo = "Sin compras",
            descripcion = "Todavía no hay ningún lote registrado. " +
                "Registra una compra y se crean las fichas de sus animales.",
            textoAccion = "Nueva compra",
            onAccion = onNuevaCompra
        )

        else -> Column(
            modifier = modifier
                .fillMaxSize()
                .background(ColoresOperativos.lienzo)
        ) {
            if (uiState.hayPendientes) {
                FranjaPendientes(cantidad = uiState.incompletas.size)
            }

            LazyColumn(
                contentPadding = PaddingValues(Dimensiones.margen),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
            ) {
                // Primero lo que falta terminar; el resto, lo más reciente arriba.
                val ordenadas = uiState.compras.sortedByDescending { it.incompleta }
                items(ordenadas, key = { it.compra.id }) { lote ->
                    TarjetaCompra(
                        lote = lote,
                        onClick = { onCompraSeleccionada(lote.compra.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FranjaPendientes(cantidad: Int) {
    // Relleno del contenedor ambar y su tinta, no ambar solido con texto casi
    // negro encima: eso no llegaba al contraste minimo, y encima iba en
    // mayuscula sostenida, que el sistema de diseño prohibe.
    FranjaCondicion(
        texto = if (cantidad == 1) {
            "1 lote sin terminar de capturar"
        } else {
            "$cantidad lotes sin terminar de capturar"
        },
        nivel = NivelEstado.ADVERTENCIA,
        detalle = "Les faltan los pesos y los precios de cada animal"
    )
}

@Composable
private fun TarjetaCompra(lote: CompraConAnimales, onClick: () -> Unit) {
    val unidad = LocalUnidadPeso.current
    val formato = DateTimeFormatter.ofPattern("d MMM yyyy")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = onClick)
            .padding(Dimensiones.rellenoTarjeta)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = lote.nombreProveedor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = lote.compra.fecha.format(formato),
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tinta
                )
            }
            if (lote.incompleta) {
                EtiquetaEstado(
                    texto = "Falta capturar",
                    nivel = NivelEstado.ADVERTENCIA,
                    detalle = "${lote.conPeso} de ${lote.total} pesados"
                )
            } else {
                EtiquetaEstado(texto = "Completo", nivel = NivelEstado.OK)
            }
        }

        FilaDato(etiqueta = "Animales", valor = lote.total.toString())
        if (lote.pesoTotalKg > 0) {
            FilaDato(etiqueta = "Peso total", valor = unidad.formatear(lote.pesoTotalKg))
        }
        if (lote.montoCapturado > 0) {
            FilaDato(
                etiqueta = "Monto capturado",
                valor = "$${"%.2f".format(lote.montoCapturado)}"
            )
        }
        lote.precioPorKgEfectivo?.let {
            // La cifra con la que se compara una compra contra otra.
            FilaDato(etiqueta = "Precio por kg", valor = "$${"%.2f".format(it)}")
        }
        lote.compra.modalidadPrecio?.let {
            FilaDato(etiqueta = "Modalidad", valor = it.etiqueta)
        }
    }
}
