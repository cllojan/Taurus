package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Fila con casilla de verificacion para apartar animales (mover de potrero,
 * armar una venta).
 *
 * Toda la fila es el blanco tactil, no solo la casilla: con guante no se
 * acierta a un cuadro de 28dp, pero si a una banda de 56dp de alto.
 *
 * @param bloqueado la fila se ve atenuada y no se puede marcar; se usa para
 *   el animal en retiro sanitario que todavia no puede venderse.
 */
@Composable
fun FilaSeleccionable(
    titulo: String,
    marcada: Boolean,
    onMarcarChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    valor: String? = null,
    bloqueado: Boolean = false,
    etiqueta: String? = null,
    nivelEtiqueta: NivelEstado = NivelEstado.ADVERTENCIA,
    avatar: Boolean = true
) {
    val tinta = if (bloqueado) ColoresOperativos.bordeFuerte else ColoresOperativos.tinta
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Dimensiones.filaControlAlto)
            .toggleable(
                value = marcada,
                enabled = !bloqueado,
                role = Role.Checkbox,
                onValueChange = onMarcarChange
            )
            .padding(horizontal = Dimensiones.espacioSM, vertical = Dimensiones.espacioXS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        CasillaTaurus(marcada = marcada, bloqueada = bloqueado)
        if (avatar) {
            AvatarAnimal(apodo = titulo)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                color = tinta,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (detalle != null) {
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tinta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (etiqueta != null) {
                EtiquetaEstado(
                    texto = etiqueta,
                    nivel = nivelEtiqueta,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        if (valor != null) {
            Text(
                text = valor,
                style = TipografiaTaurus.valorDato,
                color = tinta
            )
        }
    }
}

/**
 * Casilla de 28dp con borde de 2dp. Marcada: relleno verde con tilde blanca,
 * sin degradado ni animacion de rebote.
 */
@Composable
fun CasillaTaurus(
    marcada: Boolean,
    modifier: Modifier = Modifier,
    bloqueada: Boolean = false
) {
    val forma = RoundedCornerShape(2.dp)
    val borde = if (bloqueada) ColoresOperativos.bordeSuave else ColoresOperativos.tinta
    Box(
        modifier = modifier
            .size(Dimensiones.controlLado)
            .background(
                if (marcada && !bloqueada) ColoresOperativos.ok else Color.Transparent,
                forma
            )
            // Marcada: contenedor primario. Sin marcar: contenedor neutro.
            // El estado se ve por el relleno, no por un recuadro de color.
            .background(
                if (marcada && !bloqueada) {
                    ColoresOperativos.okContenedor
                } else {
                    ColoresOperativos.lienzoApoyo
                },
                forma
            ),
        contentAlignment = Alignment.Center
    ) {
        if (marcada && !bloqueada) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaFilasSeleccionables() {
    TaurusTheme {
        Column(modifier = Modifier.padding(vertical = Dimensiones.espacioSM)) {
            FilaSeleccionable(
                titulo = "El Sultán",
                marcada = true,
                onMarcarChange = {},
                detalle = "Arete #204",
                valor = "485 kg"
            )
            FilaSeleccionable(
                titulo = "Centinela",
                marcada = false,
                onMarcarChange = {},
                detalle = "Arete #214",
                valor = "415 kg",
                bloqueado = true,
                etiqueta = "En retiro hasta 8 dic"
            )
        }
    }
}
