package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Fila de animal para listas de corral y lote.
 *
 * Alto minimo de 72dp y separacion generosa: se recorre con el pulgar
 * mientras se apartan animales en la manga, y una fila apretada se traduce
 * en abrir la ficha equivocada.
 *
 * @param nivel condicion sanitaria, pintada como franja lateral de 6dp.
 * @param condicion si se indica, agrega al pie la franja que bloquea la venta.
 */
@Composable
fun FilaAnimal(
    apodo: String,
    identificacion: String,
    ubicacion: String,
    peso: String,
    /**
     * Abreviatura de la unidad: "kg", "@".
     *
     * Sin valor por defecto a proposito. Este componente todavia no lo usa
     * ninguna pantalla, y con `= "kg"` quien lo conecte heredaria kilos
     * incrustados sin que nada protestara.
     */
    unidad: String,
    modifier: Modifier = Modifier,
    ganancia: String? = null,
    nivel: NivelEstado = NivelEstado.OK,
    condicion: String? = null,
    detalleCondicion: String? = null,
    onClick: (() -> Unit)? = null
) {
    val forma = MaterialTheme.shapes.large
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            // Sin borde: la tarjeta se distingue por su relleno y el aire que
            // la rodea, no por una linea gris alrededor.
            .background(ColoresOperativos.lienzoApoyo)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Dimensiones.filaAlto),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(Dimensiones.franjaCondicion)
                    .height(Dimensiones.filaAlto)
                    .background(nivel.color)
            )
            AvatarAnimal(
                apodo = apodo,
                modifier = Modifier.padding(start = Dimensiones.espacioSM)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensiones.espacioSM, vertical = Dimensiones.espacioXS)
            ) {
                Text(
                    text = apodo,
                    style = TipografiaTaurus.identificador,
                    color = ColoresOperativos.tinta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = identificacion,
                    style = MaterialTheme.typography.labelLarge,
                    color = ColoresOperativos.tinta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = ColoresOperativos.bordeFuerte,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = ubicacion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColoresOperativos.tinta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(
                modifier = Modifier.padding(vertical = Dimensiones.espacioXS),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = peso,
                        style = TipografiaTaurus.identificador,
                        color = ColoresOperativos.tinta
                    )
                    Text(
                        text = " " + unidad,
                        style = MaterialTheme.typography.labelMedium,
                        color = ColoresOperativos.tinta
                    )
                }
                if (ganancia != null) {
                    Box(
                        modifier = Modifier
                            .background(
                                ColoresOperativos.lienzoApoyo,
                                RoundedCornerShape(2.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = ganancia,
                            style = MaterialTheme.typography.labelSmall,
                            color = ColoresOperativos.ok
                        )
                    }
                }
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ColoresOperativos.tinta,
                    modifier = Modifier
                        .padding(horizontal = Dimensiones.espacioXS)
                        .size(28.dp)
                )
            }
        }
        if (condicion != null) {
            FranjaCondicion(texto = condicion, nivel = nivel, detalle = detalleCondicion)
        }
    }
}

/**
 * Tarjeta de bovino con reticula de datos rapidos.
 *
 * @param datos pares rotulo/valor, en el orden en que se leen en campo:
 *   peso actual, ganancia diaria, dias en el hato, potrero.
 */
@Composable
fun TarjetaBovino(
    apodo: String,
    identificacion: String,
    datos: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    nivel: NivelEstado = NivelEstado.OK,
    condicion: String? = null,
    detalleCondicion: String? = null
) {
    val forma = MaterialTheme.shapes.large
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            // Sin borde: la tarjeta se distingue por su relleno y el aire que
            // la rodea, no por una linea gris alrededor.
            .background(ColoresOperativos.lienzoApoyo)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(Dimensiones.franjaCondicion)
                    .fillMaxHeight()
                    .background(nivel.color)
            )
            Column(modifier = Modifier.padding(Dimensiones.espacioSM)) {
                Text(
                    text = apodo,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = identificacion,
                    style = MaterialTheme.typography.labelLarge,
                    color = ColoresOperativos.tinta
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimensiones.espacioSM),
                    horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
                ) {
                    datos.take(3).forEach { (rotulo, valor) ->
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rotulo.uppercase(),
                                style = TipografiaTaurus.rotuloDato,
                                color = ColoresOperativos.bordeFuerte
                            )
                            Text(
                                text = valor,
                                style = TipografiaTaurus.valorDato,
                                color = ColoresOperativos.tinta
                            )
                        }
                    }
                }
            }
        }
        if (condicion != null) {
            FranjaCondicion(texto = condicion, nivel = nivel, detalle = detalleCondicion)
        }
    }
}

/**
 * Marca del animal cuando no hay foto descargada: iniciales del apodo en un
 * circulo de 48dp. Evita depender de la red, que en potrero no existe.
 */
@Composable
fun AvatarAnimal(
    apodo: String,
    modifier: Modifier = Modifier,
    fondo: Color = ColoresOperativos.lienzoApoyo
) {
    val iniciales = apodo
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

    Box(
        modifier = modifier
            .size(Dimensiones.avatarLado)
            // Circulo, no cuadro con marco: es como se ve una foto de animal
            // en la lista, y de ahi crece a la ficha.
            .clip(CircleShape)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales.ifEmpty { "?" },
            style = MaterialTheme.typography.titleMedium,
            color = ColoresOperativos.tinta
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaFilasAnimal() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            FilaAnimal(
                unidad = "kg",
                apodo = "El Sultán",
                identificacion = "Arete #204 · DIN-88",
                ubicacion = "Potrero 4 - Las Palmas",
                peso = "485",
                ganancia = "+1.2 kg/d",
                onClick = {}
            )
            FilaAnimal(
                unidad = "kg",
                apodo = "Centinela",
                identificacion = "Arete #214 · SIN-12",
                ubicacion = "Corral de ceba 1",
                peso = "415",
                ganancia = "+0.9 kg/d",
                nivel = NivelEstado.ADVERTENCIA,
                condicion = "En retiro sanitario",
                detalleCondicion = "Hasta 28 mar",
                onClick = {}
            )
            TarjetaBovino(
                apodo = "Barcino 104",
                identificacion = "Arete #108 · DIN-45",
                datos = listOf(
                    "Peso actual" to "392 kg",
                    "Ganancia diaria" to "1.4 kg",
                    "Días en hato" to "128"
                )
            )
        }
    }
}
