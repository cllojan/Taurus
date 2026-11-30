package com.example.taurus.ui.feature.alimentacion.registro

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorFecha
import com.example.taurus.ui.components.SelectorTaurus

/** Registro de entrega de alimento a un potrero. */
@Composable
fun NuevoSuministroScreen(
    uiState: NuevoSuministroUiState,
    onFormularioCambiado: (FormularioSuministro) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    val datos = uiState.formulario

    PantallaFormulario(
        textoAccion = "Registrar entrega",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        SelectorTaurus(
            rotulo = "Insumo *",
            opciones = uiState.insumos,
            seleccionada = uiState.insumo,
            onSeleccion = { onFormularioCambiado(datos.copy(idInsumo = it.id)) },
            textoDe = { it.nombre + " (" + it.unidadMedida + ")" },
            marcador = "Elige el alimento entregado"
        )

        SelectorTaurus(
            rotulo = "Potrero *",
            opciones = uiState.potreros,
            seleccionada = uiState.potreros.firstOrNull { it.id == datos.idPotrero },
            onSeleccion = { onFormularioCambiado(datos.copy(idPotrero = it.id)) },
            textoDe = { it.etiqueta }
        )

        SelectorFecha(
            fecha = datos.fecha,
            onFechaCambiada = { onFormularioCambiado(datos.copy(fecha = it)) },
            rotulo = "Fecha de entrega"
        )

        CampoTaurus(
            valor = datos.cantidad,
            onValorChange = { onFormularioCambiado(datos.copy(cantidad = it)) },
            rotulo = "Cantidad en " + uiState.unidad + " *",
            marcador = "0",
            numerico = true,
            soporte = "Si supera el stock calculado se registra igual, con aviso"
        )

        CampoTaurus(
            valor = datos.observaciones,
            onValorChange = { onFormularioCambiado(datos.copy(observaciones = it)) },
            rotulo = "Observaciones",
            marcador = "Reparto de la tarde"
        )
    }
}
