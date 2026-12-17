package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Un hito en la vida del animal.
 *
 * @param marca lo que cerro el hito, en una palabra: "+33 kg", "Movimiento",
 *   "Compra". Va en una etiqueta a la derecha y es opcional.
 */
data class HitoAnimal(
    val titulo: String,
    val fecha: String,
    val nivel: NivelEstado = NivelEstado.OK,
    val marca: String? = null,
    val onClick: (() -> Unit)? = null
)

/**
 * Linea de tiempo vertical: lo que le paso al animal, de lo mas nuevo a lo mas
 * viejo.
 *
 * El punto a la izquierda lleva el color del tipo de hito -- verde un pesaje o
 * un movimiento, ambar un tratamiento con retiro -- y el hilo lo une con el
 * siguiente. **El ultimo no lleva hilo**: la linea termina donde el animal
 * entro al hato, y un hilo que sigue hacia abajo promete un hito que no existe.
 *
 * Es la vista por defecto de la ficha porque responde la pregunta que de verdad
 * se hace en el potrero: no "cuanto pesa" -- eso ya esta arriba -- sino "que le
 * viene pasando".
 */
@Composable
fun LineaDeTiempo(
    hitos: List<HitoAnimal>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
    ) {
        hitos.forEachIndexed { indice, hito ->
            FilaHito(hito = hito, conHilo = indice < hitos.lastIndex)
        }
    }
}

@Composable
private fun FilaHito(hito: HitoAnimal, conHilo: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
    ) {
        Column(
            modifier = Modifier.padding(top = Dimensiones.espacioLG),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(Dimensiones.puntoLinea)
                    .background(hito.nivel.color, CircleShape)
            )
            if (conHilo) {
                Box(
                    modifier = Modifier
                        .padding(top = Dimensiones.espacioXS)
                        .width(Dimensiones.hiloLinea)
                        .height(40.dp)
                        .background(ColoresOperativos.lienzoApoyo)
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(FormaTarjeta)
                .background(ColoresOperativos.lienzoApoyo)
                .then(
                    if (hito.onClick != null) {
                        Modifier.clickable(onClick = hito.onClick)
                    } else {
                        Modifier
                    }
                )
                .padding(
                    horizontal = Dimensiones.espacioLG,
                    vertical = Dimensiones.espacioMD
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hito.titulo,
                    style = TipografiaTaurus.valorDato,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = hito.fecha,
                    style = TipografiaTaurus.rotuloDato,
                    color = ColoresOperativos.tintaSuave
                )
            }
            if (hito.marca != null) {
                Text(
                    text = hito.marca,
                    style = MaterialTheme.typography.labelSmall,
                    color = hito.nivel.tinta,
                    modifier = Modifier
                        .background(hito.nivel.contenedor, FormaCapsula)
                        .padding(
                            horizontal = Dimensiones.espacioSM,
                            vertical = Dimensiones.espacioXS
                        )
                )
            }
        }
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaLinea() {
    TaurusTheme {
        LineaDeTiempo(
            modifier = Modifier.padding(Dimensiones.margen),
            hitos = listOf(
                HitoAnimal("Pesaje en báscula · 331 kg", "16/12/2026", marca = "+33 kg"),
                HitoAnimal("Cambio a Engorde C", "02/11/2026", marca = "Movimiento"),
                HitoAnimal(
                    "Desparasitación · Albendazol",
                    "10/07/2026",
                    nivel = NivelEstado.ADVERTENCIA,
                    marca = "Retiro"
                ),
                HitoAnimal("Ingreso al hato · 219 kg", "05/02/2026", marca = "Compra")
            )
        )
    }
}
