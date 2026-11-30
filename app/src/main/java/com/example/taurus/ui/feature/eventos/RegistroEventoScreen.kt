package com.example.taurus.ui.feature.eventos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus

/**
 * Registro de un evento de manejo.
 *
 * Tres campos y nada mas: que animal, que paso y una nota. Es una bitacora, no
 * un formulario -- si pedir el evento cuesta mas que lo que vale anotarlo,
 * nadie lo anota.
 */
@Composable
fun RegistroEventoScreen(
    uiState: RegistroEventoUiState,
    onAnimalSeleccionado: (String) -> Unit,
    onTipoCambiado: (String) -> Unit,
    onObservacionesCambiadas: (String) -> Unit,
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
        textoAccion = if (uiState.guardando) "Guardando..." else "Guardar evento",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        SelectorTaurus(
            rotulo = "Animal",
            opciones = uiState.animales,
            seleccionada = uiState.animalSeleccionado,
            onSeleccion = { onAnimalSeleccionado(it.id) },
            textoDe = { "${it.etiquetaVisible} · ${it.codigoInterno}" }
        )
        SelectorTaurus(
            rotulo = "Tipo de evento",
            opciones = uiState.tipos,
            seleccionada = uiState.tipos.firstOrNull { it.id == uiState.idTipoEvento },
            onSeleccion = { onTipoCambiado(it.id) },
            textoDe = { it.nombre }
        )
        CampoTaurus(
            valor = uiState.observaciones,
            onValorChange = onObservacionesCambiadas,
            rotulo = "Observaciones",
            marcador = "Que se hizo y por que"
        )
    }
}
