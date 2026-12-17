package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCampo
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/** Un dato de solo lectura: como se llama y cuanto vale. */
data class Dato(val etiqueta: String, val valor: String)

/**
 * Rejilla de datos de solo lectura: dos columnas, sin lineas entre celdas.
 *
 * Para la informacion basica de una ficha -- raza, sexo, ingreso, origen,
 * arete, categoria. Cada celda lleva el rotulo arriba en 13sp secundario y el
 * valor debajo en 16sp.
 *
 * Sustituye a la pila de [FilaDato] con etiqueta a la izquierda y valor a la
 * derecha. En una fila de ancho completo el ojo tiene que cruzar la pantalla
 * entera para emparejar rotulo con valor, y con seis datos seguidos se pierde
 * la cuenta. En dos columnas el par esta junto.
 *
 * Sin lineas y sin recuadros: el agrupamiento lo hace el espacio.
 */
@Composable
fun RejillaCampos(
    datos: List<Dato>,
    modifier: Modifier = Modifier,
    columnas: Int = 2
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
    ) {
        datos.chunked(columnas).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)) {
                fila.forEach { dato ->
                    CeldaDato(dato = dato, modifier = Modifier.weight(1f))
                }
                repeat(columnas - fila.size) {
                    Column(modifier = Modifier.weight(1f)) {}
                }
            }
        }
    }
}

/** Una celda de [RejillaCampos]: rotulo arriba, valor debajo. */
@Composable
fun CeldaDato(dato: Dato, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(
            text = dato.etiqueta,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave
        )
        Text(
            text = dato.valor,
            style = TipografiaTaurus.valorDato,
            color = ColoresOperativos.tinta
        )
    }
}

/**
 * Selector con forma de campo: rotulo arriba, valor elegido debajo, chevron.
 *
 * Es un boton que *parece* un campo relleno, y es deliberado: en un formulario
 * el usuario no distingue entre lo que se escribe y lo que se elige de una
 * lista, y no deberia tener que hacerlo. Proveedor, fecha, potrero destino y
 * raza se eligen; se ven igual que lo que se teclea.
 *
 * Radio de campo (12dp) y no de tarjeta (20dp): es un control de entrada, y los
 * controles de entrada del sistema llevan ese radio.
 *
 * @param valor lo elegido. Cuando no hay nada elegido todavia va el texto de
 *   ayuda, que se pinta en tinta suave para que se lea como hueco y no como
 *   dato.
 */
@Composable
fun SelectorCampo(
    etiqueta: String,
    valor: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textoVacio: String = "Elegir",
    habilitado: Boolean = true
) {
    Column(
        modifier = modifier
            .clip(FormaCampo)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(enabled = habilitado, onClick = onClick)
            .padding(horizontal = Dimensiones.espacioMD, vertical = Dimensiones.espacioSM),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(
            text = etiqueta,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            Text(
                text = valor ?: textoVacio,
                style = TipografiaTaurus.valorDato,
                color = if (valor != null) {
                    ColoresOperativos.tinta
                } else {
                    ColoresOperativos.tintaSuave
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconoTaurus(
                icono = IconosTaurus.desplegar,
                contentDescription = null,
                tinte = ColoresOperativos.tintaSuave,
                lado = 20.dp
            )
        }
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaRejilla() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.entreSecciones)
        ) {
            RejillaCampos(
                datos = listOf(
                    Dato("Raza", "Brahman"),
                    Dato("Sexo", "Macho"),
                    Dato("Ingreso", "05/02/2026"),
                    Dato("Origen", "Comprado"),
                    Dato("Arete", "EC-4417"),
                    Dato("Categoría", "Novillo")
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)) {
                SelectorCampo(
                    etiqueta = "Potrero destino",
                    valor = "Potrero 1",
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                SelectorCampo(
                    etiqueta = "Raza",
                    valor = null,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
