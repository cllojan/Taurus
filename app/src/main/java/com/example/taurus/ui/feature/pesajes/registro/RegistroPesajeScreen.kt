package com.example.taurus.ui.feature.pesajes.registro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.SelectorFecha
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.components.TecladoNumerico
import com.example.taurus.ui.components.VisorBalanza
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones

/**
 * Registrar pesaje.
 *
 * Usa teclado propio y no el del sistema: aqui la tecla no cambia de sitio
 * entre telefonos, mide 64dp y la cifra se confirma en el visor sin apartar
 * la vista del animal. Al guardar, la pantalla queda lista para el siguiente.
 */
@Composable
fun RegistroPesajeScreen(
    uiState: RegistroPesajeUiState,
    onAnimalSeleccionado: (String) -> Unit,
    onDigito: (Char) -> Unit,
    onBorrar: () -> Unit,
    onMetodoCambiado: (MetodoPeso) -> Unit,
    onFechaCambiada: (java.time.LocalDate) -> Unit,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
        ) {
            SelectorTaurus(
                rotulo = "Animal",
                opciones = uiState.animales,
                seleccionada = uiState.animal,
                onSeleccion = { onAnimalSeleccionado(it.id) },
                textoDe = { animal ->
                    animal.etiquetaVisible + " · " + animal.codigoInterno
                },
                marcador = "Elige el animal en el cepo"
            )

            VisorBalanza(
                valor = uiState.peso,
                unidad = uiState.unidad.abreviatura,
                referencia = uiState.referencia
            )

            Text(
                text = "MÉTODO",
                style = MaterialTheme.typography.labelSmall,
                color = ColoresOperativos.tinta
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                MetodoPeso.entries.forEach { metodo ->
                    ChipFiltro(
                        texto = metodo.etiqueta,
                        seleccionado = uiState.metodo == metodo,
                        onClick = { onMetodoCambiado(metodo) }
                    )
                }
            }

            SelectorFecha(
                fecha = uiState.fecha,
                onFechaCambiada = onFechaCambiada,
                rotulo = "Fecha del pesaje"
            )
        }

        TecladoNumerico(
            onDigito = onDigito,
            onBorrar = onBorrar,
            onTeclaAccion = if (uiState.puedeGuardar) onGuardar else null,
            textoAccion = "Guardar y siguiente animal"
        )
    }
}
