package com.example.taurus.ui.feature.bajas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.domain.model.MotivoBaja
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones

/**
 * Baja de un animal por muerte, robo o descarte.
 *
 * El matiz del caso -- "sacrificio de emergencia", "se extravio en el monte" --
 * va en la causa probable, que es texto libre. El motivo se queda en los cuatro
 * valores del esquema porque es el que decide el estado final del animal.
 */
@Composable
fun RegistroBajaScreen(
    uiState: RegistroBajaUiState,
    onAnimalSeleccionado: (String) -> Unit,
    onMotivoCambiado: (MotivoBaja) -> Unit,
    onCausaCambiada: (String) -> Unit,
    onPesoCambiado: (String) -> Unit,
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
        textoAccion = if (uiState.guardando) "Guardando..." else "Dar de baja",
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

        Text(
            text = "Motivo de la baja",
            style = MaterialTheme.typography.titleLarge,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(top = Dimensiones.espacioXS)
        )
        Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
            MotivoBaja.entries.forEach { motivo ->
                ChipFiltro(
                    texto = motivo.etiqueta,
                    seleccionado = uiState.motivo == motivo,
                    onClick = { onMotivoCambiado(motivo) },
                    acento = ColoresOperativos.peligro,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        CampoTaurus(
            valor = uiState.causaProbable,
            onValorChange = onCausaCambiada,
            rotulo = "Causa probable",
            marcador = "Complicacion respiratoria"
        )
        CampoTaurus(
            valor = uiState.pesoEstimado,
            onValorChange = onPesoCambiado,
            rotulo = uiState.unidad.rotuloCon("Peso estimado"),
            numerico = true,
            soporte = "Para saber cuanto se perdio"
        )
        CampoTaurus(
            valor = uiState.observaciones,
            onValorChange = onObservacionesCambiadas,
            rotulo = "Observaciones"
        )

        Text(
            text = "Un animal se da de baja una sola vez. Al guardar sale del " +
                "inventario y se le cierra el potrero.",
            style = MaterialTheme.typography.bodySmall,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(top = Dimensiones.espacioXS)
        )
    }
}
