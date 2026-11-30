package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.core.util.formatoCorto
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus
import com.example.taurus.ui.theme.FormaCampo
import java.time.LocalDate

/**
 * Selector de una lista cerrada (potrero, raza, insumo...).
 *
 * Usa el mismo bloque de 60dp que [CampoTaurus] para que un formulario se lea
 * como una sola columna de cajas, y despliega opciones de 56dp de alto: el
 * menu tambien se toca con guante.
 */
@Composable
fun <T> SelectorTaurus(
    rotulo: String,
    opciones: List<T>,
    seleccionada: T?,
    onSeleccion: (T) -> Unit,
    textoDe: (T) -> String,
    modifier: Modifier = Modifier,
    marcador: String = "Sin seleccionar",
    habilitado: Boolean = true
) {
    var abierto by remember { mutableStateOf(false) }
    val vacio = opciones.isEmpty()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = rotulo.uppercase(),
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(bottom = Dimensiones.espacioXS)
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimensiones.campoAlto)
                    .clip(FormaCampo)
                    .background(ColoresOperativos.lienzoApoyo)
                    // Borde solo cuando esta abierto, igual que un campo
                    // enfocado. Cerrado se distingue por su relleno.
                    .then(
                        if (abierto) {
                            Modifier.border(Dimensiones.bordeFoco, ColoresOperativos.ok, FormaCampo)
                        } else {
                            Modifier
                        }
                    )
                    .clickable(enabled = habilitado && !vacio) { abierto = true }
                    .padding(horizontal = Dimensiones.espacioLG),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        vacio -> "No hay opciones todavía"
                        seleccionada != null -> textoDe(seleccionada)
                        else -> marcador
                    },
                    style = TipografiaTaurus.entrada,
                    color = if (seleccionada != null) {
                        ColoresOperativos.tinta
                    } else {
                        ColoresOperativos.bordeFuerte
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = ColoresOperativos.tinta,
                    modifier = Modifier.size(28.dp)
                )
            }

            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = textoDe(opcion),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        onClick = {
                            onSeleccion(opcion)
                            abierto = false
                        },
                        modifier = Modifier.defaultMinSize(minHeight = Dimensiones.filaControlAlto)
                    )
                }
            }
        }
    }
}

/**
 * Selector de fecha sin calendario: hoy, ayer y un paso de un dia hacia atras
 * o adelante.
 *
 * En la manga no se abre un calendario con el pulgar sucio; lo que se registra
 * es de hoy o, como mucho, de la jornada anterior que quedo sin anotar.
 */
@Composable
fun SelectorFecha(
    fecha: LocalDate,
    onFechaCambiada: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    rotulo: String = "Fecha",
    hoy: LocalDate = LocalDate.now()
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = rotulo.uppercase(),
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(bottom = Dimensiones.espacioXS)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimensiones.campoAlto)
                .clip(FormaCampo)
                .background(ColoresOperativos.lienzoApoyo)
                .padding(horizontal = Dimensiones.espacioLG),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = null,
                tint = ColoresOperativos.tinta,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = fecha.formatoCorto() + if (fecha == hoy) " · hoy" else "",
                style = TipografiaTaurus.entrada,
                color = ColoresOperativos.tinta,
                modifier = Modifier.weight(1f)
            )
            PasoFecha(texto = "−1", onClick = { onFechaCambiada(fecha.minusDays(1)) })
            PasoFecha(
                texto = "+1",
                onClick = { if (fecha.isBefore(hoy)) onFechaCambiada(fecha.plusDays(1)) },
                habilitado = fecha.isBefore(hoy)
            )
        }
    }
}

@Composable
private fun PasoFecha(texto: String, onClick: () -> Unit, habilitado: Boolean = true) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(MaterialTheme.shapes.small)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            color = if (habilitado) ColoresOperativos.tinta else ColoresOperativos.bordeSuave
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaSelectores() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
        ) {
            SelectorTaurus(
                rotulo = "Potrero de destino",
                opciones = listOf("Potrero 1 - Bajío", "Potrero 4 - Las Palmas"),
                seleccionada = "Potrero 4 - Las Palmas",
                onSeleccion = {},
                textoDe = { it }
            )
            SelectorFecha(fecha = LocalDate.now(), onFechaCambiada = {})
        }
    }
}
