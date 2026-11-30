package com.example.taurus.ui.feature.animales.editar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus

/**
 * Edicion de la ficha de un animal.
 *
 * Es la pantalla con la que se completa lo que la captura rapida de un lote
 * dejo en blanco: el arete llega semanas despues de la compra, el apodo sale
 * cuando alguien lo reconoce, y el precio puede corregirse al revisar la hoja
 * del proveedor.
 */
@Composable
fun EditarAnimalScreen(
    uiState: EditarAnimalUiState,
    onFormularioCambiado: (FormularioEdicion) -> Unit,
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

    val form = uiState.formulario

    PantallaFormulario(
        textoAccion = "Guardar cambios",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        CampoTaurus(
            valor = form.arete,
            onValorChange = { onFormularioCambiado(form.copy(arete = it)) },
            rotulo = "Arete",
            marcador = "EC-1001",
            soporte = "Único entre los animales que siguen en el hato",
            onEscanear = { /* Lector RFID: pendiente de hardware */ }
        )
        CampoTaurus(
            valor = form.apodo,
            onValorChange = { onFormularioCambiado(form.copy(apodo = it)) },
            rotulo = "Apodo",
            marcador = "El Manchado"
        )
        CampoTaurus(
            valor = form.marca,
            onValorChange = { onFormularioCambiado(form.copy(marca = it)) },
            rotulo = "Marca"
        )
        CampoTaurus(
            valor = form.chip,
            onValorChange = { onFormularioCambiado(form.copy(chip = it)) },
            rotulo = "Chip"
        )

        SelectorTaurus(
            rotulo = "Raza",
            opciones = uiState.razas,
            seleccionada = uiState.razas.firstOrNull { it.id == form.idRaza },
            onSeleccion = { onFormularioCambiado(form.copy(idRaza = it.id)) },
            textoDe = { it.nombre }
        )

        CampoTaurus(
            valor = form.precioCompra,
            onValorChange = { onFormularioCambiado(form.copy(precioCompra = it)) },
            rotulo = "Precio de compra",
            numerico = true
        )
    }
}
