package com.example.taurus.ui.feature.potreros.alta

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus

/** Alta de potrero. */
@Composable
fun NuevoPotreroScreen(
    uiState: NuevoPotreroUiState,
    onFormularioCambiado: (FormularioPotrero) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    val datos = uiState.formulario

    PantallaFormulario(
        textoAccion = "Crear potrero",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        SelectorTaurus(
            rotulo = "Finca *",
            opciones = uiState.fincas,
            seleccionada = uiState.fincas.firstOrNull { it.id == datos.idFinca },
            onSeleccion = { onFormularioCambiado(datos.copy(idFinca = it.id)) },
            textoDe = { it.nombre }
        )

        CampoTaurus(
            valor = datos.nombre,
            onValorChange = { onFormularioCambiado(datos.copy(nombre = it)) },
            rotulo = "Nombre *",
            marcador = "Potrero 4 - Las Palmas",
            soporte = "No puede repetirse dentro de la misma finca"
        )

        CampoTaurus(
            valor = datos.areaHa,
            onValorChange = { onFormularioCambiado(datos.copy(areaHa = it)) },
            rotulo = "Área (hectáreas)",
            marcador = "0",
            numerico = true,
            soporte = "Sirve para calcular la carga animal por hectárea"
        )

        CampoTaurus(
            valor = datos.tipoPasto,
            onValorChange = { onFormularioCambiado(datos.copy(tipoPasto = it)) },
            rotulo = "Tipo de pasto",
            marcador = "Brizantha"
        )

        CampoTaurus(
            valor = datos.capacidad,
            onValorChange = { onFormularioCambiado(datos.copy(capacidad = it)) },
            rotulo = "Capacidad (cabezas)",
            marcador = "0",
            numerico = true
        )
    }
}
