package com.example.taurus.ui.feature.movimientos

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.FilaSeleccionable
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.LocalUnidadPeso

/**
 * Traslado masivo de animales de un potrero a otro.
 *
 * Mover veinte toros es esta pantalla, no veinte. El flujo es: "desde" para
 * acotar la lista, "hacia" para el destino, marcar (o "Seleccionar todos") y
 * un solo boton al pie que dice cuantos se mueven.
 */
@Composable
fun MoverAnimalesScreen(
    uiState: MoverAnimalesUiState,
    onOrigenCambiado: (String?) -> Unit,
    onDestinoCambiado: (String) -> Unit,
    onMarcar: (String, Boolean) -> Unit,
    onMarcarTodos: (Boolean) -> Unit,
    onMover: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Kilogramos o arrobas, segun configuracion. Los pesos llegan siempre
    // en kilogramos y se escriben en la unidad que eligio la finca.
    val unidad = LocalUnidadPeso.current
    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioXS),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            // "Todo el hato" como origen sirve para juntar animales dispersos
            // en un mismo potrero, que es lo que pasa al pasar a engorde.
            SelectorTaurus(
                rotulo = "Desde",
                opciones = uiState.potreros,
                seleccionada = uiState.potreros.firstOrNull { it.id == uiState.idOrigen },
                onSeleccion = { onOrigenCambiado(it.id) },
                textoDe = { it.etiqueta },
                marcador = "Todo el hato"
            )
            SelectorTaurus(
                rotulo = "Hacia",
                // El destino no puede ser el origen.
                opciones = uiState.potreros.filterNot { it.id == uiState.idOrigen },
                seleccionada = uiState.potreros.firstOrNull { it.id == uiState.idDestino },
                onSeleccion = { onDestinoCambiado(it.id) },
                textoDe = { it.etiqueta }
            )
        }

        if (uiState.candidatos.isEmpty()) {
            PantallaVacia(
                titulo = "Sin animales",
                descripcion = "No hay animales en ${uiState.nombrePotrero(uiState.idOrigen)}."
            )
            return@Column
        }

        FranjaSeleccion(
            cantidad = uiState.candidatos.size,
            potrero = uiState.nombrePotrero(uiState.idOrigen),
            todosMarcados = uiState.todosMarcados,
            onMarcarTodos = onMarcarTodos
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            items(uiState.candidatos, key = { it.animal.id }) { item ->
                FilaSeleccionable(
                    titulo = item.animal.etiquetaVisible,
                    marcada = item.animal.id in uiState.seleccionados,
                    onMarcarChange = { onMarcar(item.animal.id, it) },
                    detalle = item.nombrePotrero,
                    valor = item.pesoActualKg.takeIf { it > 0 }?.let { unidad.formatear(it) },
                    // El retiro se muestra pero NO bloquea: impide vender, no
                    // cambiar de potrero.
                    etiqueta = "En retiro".takeIf { item.enPeriodoRetiro },
                    nivelEtiqueta = NivelEstado.ADVERTENCIA
                )
            }
        }

        BotonTactico(
            texto = if (uiState.moviendo) "Moviendo..." else uiState.textoAccion,
            onClick = onMover,
            habilitado = uiState.puedeMover,
            destacado = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensiones.margen)
        )
    }
}

@Composable
private fun FranjaSeleccion(
    cantidad: Int,
    potrero: String,
    todosMarcados: Boolean,
    onMarcarTodos: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.espacioSM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$cantidad animales en $potrero",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = ColoresOperativos.tinta
        )
        Text(
            text = if (todosMarcados) "Quitar todos" else "Seleccionar todos",
            style = MaterialTheme.typography.labelLarge,
            color = ColoresOperativos.ok,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable { onMarcarTodos(!todosMarcados) }
        )
    }
}
