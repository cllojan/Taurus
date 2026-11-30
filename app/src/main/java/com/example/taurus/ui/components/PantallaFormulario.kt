package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones

/**
 * Armazon de los formularios de alta: campos que se desplazan y accion
 * principal anclada al pie.
 *
 * El boton no viaja con el scroll a proposito. Quien registra en el corral
 * llena dos campos, levanta la vista al animal y vuelve; si el boton se
 * hubiera ido hacia arriba, la captura se abandona a medias.
 */
@Composable
fun PantallaFormulario(
    textoAccion: String,
    onAccion: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    campos: @Composable ColumnScope.() -> Unit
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
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG),
            content = campos
        )
        BarraAccionPie {
            BotonTactico(
                texto = textoAccion,
                onClick = onAccion,
                modifier = Modifier.fillMaxWidth(),
                icono = Icons.Filled.Check,
                habilitado = habilitado
            )
        }
    }
}
