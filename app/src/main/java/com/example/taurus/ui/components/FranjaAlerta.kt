package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Franja de alerta: capsula de ancho completo, 56dp de alto, con flecha.
 *
 * **Es un boton, no un aviso pasivo.** Esa es toda la idea: decirle al usuario
 * que hay un animal en periodo de retiro sin llevarlo a ese animal es hacerle
 * buscar a mano lo que la app ya sabe. Por eso lleva flecha a la derecha y por
 * eso [onClick] no es opcional.
 *
 * El relleno es el contenedor del nivel -- ambar o rojo -- y el texto, su tinta.
 * Nunca el color fuerte de fondo: a 56dp de alto y ancho completo, un bloque de
 * rojo saturado con texto blanco encima es una alarma de incendio, y lo que hay
 * es un insumo bajo minimo.
 */
@Composable
fun FranjaAlerta(
    texto: String,
    nivel: NivelEstado,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icono: Int? = null
) {
    val tinta = nivel.tinta

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimensiones.franjaAlertaAlto)
            .clip(FormaCapsula)
            .background(nivel.contenedor)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensiones.espacioLG, vertical = Dimensiones.espacioMD),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
    ) {
        IconoTaurus(
            icono = icono ?: when (nivel) {
                NivelEstado.PELIGRO -> IconosTaurus.problema
                else -> IconosTaurus.espera
            },
            contentDescription = null,
            tinte = tinta
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.titleMedium,
            color = tinta,
            modifier = Modifier.weight(1f)
        )
        IconoTaurus(
            icono = IconosTaurus.avanzar,
            contentDescription = null,
            tinte = tinta,
            lado = 20.dp
        )
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaFranjas() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
        ) {
            FranjaAlerta(
                texto = "1 animal en periodo de retiro hasta el 8 de enero",
                nivel = NivelEstado.ADVERTENCIA,
                onClick = {}
            )
            FranjaAlerta(
                texto = "Ivermectina bajo mínimo",
                nivel = NivelEstado.PELIGRO,
                onClick = {}
            )
        }
    }
}
