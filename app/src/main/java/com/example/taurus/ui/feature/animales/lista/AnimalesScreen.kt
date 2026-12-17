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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.components.AvatarAnimal
import com.example.taurus.ui.components.BuscadorTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.FilaChipsFiltro
import com.example.taurus.ui.components.EtiquetaEstado
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TipografiaTaurus
import com.example.taurus.ui.theme.ColoresOperativos

@Composable
fun AnimalesScreen(
    uiState: AnimalesUiState,
    onBusquedaCambiada: (String) -> Unit,
    onFiltroCambiado: (FiltroAnimales?) -> Unit,
    onAnimalSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
    ) {
        // El buscador va montado sobre la cabecera verde: por eso es opaco y
        // lleva sombra. Es lo primero que dibuja la pantalla, y tiene que
        // taparle al verde los 28dp que la cabecera no reserva.
        BuscadorTaurus(
            valor = uiState.busqueda,
            onValorCambiado = onBusquedaCambiada,
            textoAyuda = "Buscar por arete, código o apodo",
            montado = true,
            modifier = Modifier.padding(horizontal = Dimensiones.margen)
        )

        FilaChipsFiltro {
            ChipFiltro(
                texto = "Todos",
                seleccionado = uiState.filtro == null,
                onClick = { onFiltroCambiado(null) }
            )
            FiltroAnimales.entries.forEach { chip ->
                ChipFiltro(
                    texto = chip.etiqueta,
                    seleccionado = uiState.filtro == chip,
                    onClick = { onFiltroCambiado(chip) }
                )
            }
        }

        when {
            uiState.cargando -> IndicadorCarga()
            uiState.animales.isEmpty() -> PantallaVacia(
                titulo = if (uiState.busqueda.isBlank() && uiState.filtro == null) {
                    "Todavía no hay animales"
                } else {
                    "Ningún animal coincide"
                },
                descripcion = if (uiState.busqueda.isBlank() && uiState.filtro == null) {
                    "Agrega el primer lote o animal para empezar a registrar " +
                        "pesajes y ganancias diarias."
                } else {
                    "Prueba con otro arete, otro código, o quita el filtro."
                }
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = Dimensiones.margen,
                    end = Dimensiones.margen,
                    bottom = Dimensiones.zonaPulgar
                ),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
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
    // Kilogramos o arrobas, segun lo elegido en configuracion. Los pesos
    // llegan siempre en kilogramos y se escriben en la unidad de la finca.
    val unidad = LocalUnidadPeso.current

    // Fila de 80dp: foto circular, dos lineas a la izquierda y el dato
    // numerico a la derecha. Sin separadores -- el espacio alcanza -- y sin
    // recuadro: se distingue por el relleno del contenedor.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimensiones.filaAlto)
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensiones.rellenoTarjeta),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
    ) {
        AvatarAnimal(apodo = item.animal.etiquetaVisible, fondo = ColoresOperativos.lienzoAlto)

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
            ) {
                Text(
                    text = item.animal.etiquetaVisible,
                    style = TipografiaTaurus.identificador,
                    color = ColoresOperativos.tinta
                )
                // El retiro condiciona la venta: va junto al nombre, no
                // escondido en la tercera linea.
                if (item.enPeriodoRetiro) {
                    EtiquetaEstado("En retiro", NivelEstado.ADVERTENCIA)
                }
            }
            Text(
                text = "${item.animal.codigoInterno} · ${item.nombreRaza}",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = unidad.formatear(item.pesoActualKg),
                style = MaterialTheme.typography.titleLarge,
                color = ColoresOperativos.tinta
            )
            Text(
                text = item.nombrePotrero,
                style = MaterialTheme.typography.labelSmall,
                color = ColoresOperativos.tintaSuave
            )
        }
    }
}
