package com.example.taurus.ui.feature.animales.alta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Sexo
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorFecha
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones

/**
 * Alta de animal.
 *
 * El orden de los campos sigue al de la mano en el corral: primero lo que se
 * lee en la caravana, despues lo que se observa y al final lo que viene del
 * papel de la compra.
 */
@Composable
fun NuevoAnimalScreen(
    uiState: NuevoAnimalUiState,
    onFormularioCambiado: (FormularioAnimal) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    val datos = uiState.formulario

    PantallaFormulario(
        textoAccion = "Registrar animal",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        CampoTaurus(
            valor = datos.codigoInterno,
            onValorChange = { onFormularioCambiado(datos.copy(codigoInterno = it)) },
            rotulo = "Código interno",
            marcador = "Se genera solo",
            soporte = "Déjalo vacío y sigue la numeración (A-2026-0007)"
        )

        CampoTaurus(
            valor = datos.arete,
            onValorChange = { onFormularioCambiado(datos.copy(arete = it)) },
            rotulo = "Arete",
            marcador = "204",
            onEscanear = { /* Lector RFID: pendiente de hardware */ }
        )

        CampoTaurus(
            valor = datos.apodo,
            onValorChange = { onFormularioCambiado(datos.copy(apodo = it)) },
            rotulo = "Apodo",
            marcador = "El Sultán"
        )

        GrupoChips(rotulo = "Sexo") {
            Sexo.entries.forEach { sexo ->
                ChipFiltro(
                    texto = sexo.etiqueta,
                    seleccionado = datos.sexo == sexo,
                    onClick = { onFormularioCambiado(datos.copy(sexo = sexo)) }
                )
            }
        }

        GrupoChips(rotulo = "Origen") {
            OrigenAnimal.entries.forEach { origen ->
                ChipFiltro(
                    texto = origen.etiqueta,
                    seleccionado = datos.origen == origen,
                    onClick = { onFormularioCambiado(datos.copy(origen = origen)) }
                )
            }
        }

        SelectorTaurus(
            rotulo = "Raza",
            opciones = uiState.razas,
            seleccionada = uiState.razas.firstOrNull { it.id == datos.idRaza },
            onSeleccion = { onFormularioCambiado(datos.copy(idRaza = it.id)) },
            textoDe = { it.nombre }
        )

        SelectorTaurus(
            rotulo = "Potrero de destino",
            opciones = uiState.potreros,
            seleccionada = uiState.potreros.firstOrNull { it.id == datos.idPotrero },
            onSeleccion = { onFormularioCambiado(datos.copy(idPotrero = it.id)) },
            textoDe = { it.nombre },
            marcador = "Sin ubicar todavía"
        )

        SelectorFecha(
            fecha = datos.fechaIngreso,
            onFechaCambiada = { onFormularioCambiado(datos.copy(fechaIngreso = it)) },
            rotulo = "Fecha de ingreso"
        )

        CampoTaurus(
            valor = datos.peso,
            onValorChange = { onFormularioCambiado(datos.copy(peso = it)) },
            rotulo = "Peso de ingreso (kg)",
            marcador = "0",
            numerico = true,
            soporte = "Queda como primer pesaje y marca el punto de partida de la ceba"
        )

        CampoTaurus(
            valor = datos.pesoMeta,
            onValorChange = { onFormularioCambiado(datos.copy(pesoMeta = it)) },
            rotulo = "Peso meta (kg)",
            marcador = "0",
            numerico = true,
            soporte = "Con el que se decide vender. Sin meta, el animal nunca " +
                "aparece como listo para venta"
        )

        CampoTaurus(
            valor = datos.precio,
            onValorChange = { onFormularioCambiado(datos.copy(precio = it)) },
            rotulo = "Precio de compra",
            marcador = "0",
            numerico = true
        )
    }
}

@Composable
private fun GrupoChips(rotulo: String, contenido: @Composable () -> Unit) {
    Text(
        text = rotulo.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = ColoresOperativos.tinta
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
        contenido()
    }
}
