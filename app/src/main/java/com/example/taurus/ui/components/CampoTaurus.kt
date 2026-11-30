package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCampo
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Campo de entrada de 60dp con borde solido de 2dp, que pasa a 3dp verde al
 * recibir el foco.
 *
 * Se escribe aqui con el telefono en una mano: el texto entra a 20sp para
 * revisar sin error un arete largo o un peso en kilogramos, y el campo lleva
 * su propio boton de escaneo de 56dp cuando se captura una caravana.
 *
 * @param rotulo etiqueta superior, siempre visible (no es un placeholder que
 *   desaparece al escribir: en campo se consulta mientras se teclea).
 * @param onEscanear si se indica, dibuja el boton de captura RFID o codigo de
 *   barras pegado al borde derecho del campo.
 */
@Composable
fun CampoTaurus(
    valor: String,
    onValorChange: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    marcador: String = "",
    numerico: Boolean = false,
    habilitado: Boolean = true,
    soporte: String? = null,
    onEscanear: (() -> Unit)? = null
) {
    val interacciones = remember { MutableInteractionSource() }
    val enfocado by interacciones.collectIsFocusedAsState()

    Column(modifier = modifier.fillMaxWidth()) {
        // El rotulo ya no va en mayuscula sostenida: en este sistema lo
        // secundario se distingue por el color, no por gritar.
        Text(
            text = rotulo,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave,
            modifier = Modifier.padding(bottom = Dimensiones.espacioSM)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimensiones.campoAlto)
                .clip(FormaCampo)
                // Campo RELLENO, no recuadrado: el borde aparece solo al
                // enfocar. Un recuadro permanente alrededor de cada campo es
                // de lo que mas envejece un formulario.
                .background(ColoresOperativos.lienzoApoyo)
                .then(
                    if (enfocado) {
                        Modifier.border(Dimensiones.bordeFoco, ColoresOperativos.ok, FormaCampo)
                    } else {
                        Modifier
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimensiones.espacioLG),
                contentAlignment = Alignment.CenterStart
            ) {
                if (valor.isEmpty() && marcador.isNotEmpty()) {
                    Text(
                        text = marcador,
                        style = TipografiaTaurus.entrada,
                        color = ColoresOperativos.tintaSuave
                    )
                }
                BasicTextField(
                    value = valor,
                    onValueChange = onValorChange,
                    enabled = habilitado,
                    singleLine = true,
                    textStyle = TipografiaTaurus.entrada.copy(color = ColoresOperativos.tinta),
                    cursorBrush = SolidColor(ColoresOperativos.ok),
                    interactionSource = interacciones,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (numerico) KeyboardType.Number else KeyboardType.Text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (onEscanear != null) {
                BotonEscaner(onClick = onEscanear)
            }
        }
        if (soporte != null) {
            Text(
                text = soporte,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
        }
    }
}

/**
 * Boton cuadrado de 56dp para capturar arete por RFID o codigo de barras.
 * Va pegado al campo, sin separacion, para que forme un solo bloque fisico.
 */
@Composable
fun BotonEscaner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    descripcion: String = "Escanear arete"
) {
    Box(
        modifier = modifier
            .size(Dimensiones.botonEscanerLado)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = onClick)
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        IconoEscaner(color = ColoresOperativos.tinta)
    }
}

/**
 * Marca de escaneo dibujada a mano: cuatro esquinas y una linea de lectura.
 *
 * Se dibuja en lugar de usar un icono de la libreria porque el set basico de
 * Material que trae el proyecto no incluye un glifo de escaner, y agregar el
 * set extendido por un solo simbolo no compensa.
 */
@Composable
fun IconoEscaner(
    modifier: Modifier = Modifier,
    color: Color = ColoresOperativos.tinta
) {
    Canvas(modifier = modifier.size(28.dp)) {
        val trazo = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Square)
        val brazo = size.minDimension * 0.28f
        val w = size.width
        val h = size.height
        // Esquina superior izquierda
        drawLine(color, Offset(0f, brazo), Offset(0f, 0f), trazo.width, trazo.cap)
        drawLine(color, Offset(0f, 0f), Offset(brazo, 0f), trazo.width, trazo.cap)
        // Esquina superior derecha
        drawLine(color, Offset(w - brazo, 0f), Offset(w, 0f), trazo.width, trazo.cap)
        drawLine(color, Offset(w, 0f), Offset(w, brazo), trazo.width, trazo.cap)
        // Esquina inferior izquierda
        drawLine(color, Offset(0f, h - brazo), Offset(0f, h), trazo.width, trazo.cap)
        drawLine(color, Offset(0f, h), Offset(brazo, h), trazo.width, trazo.cap)
        // Esquina inferior derecha
        drawLine(color, Offset(w - brazo, h), Offset(w, h), trazo.width, trazo.cap)
        drawLine(color, Offset(w, h), Offset(w, h - brazo), trazo.width, trazo.cap)
        // Linea de lectura
        drawLine(color, Offset(0f, h / 2f), Offset(w, h / 2f), trazo.width, trazo.cap)
    }
}

/**
 * Barra de busqueda de la pantalla de animales: campo de 60dp con lupa y
 * boton de escaneo al costado, separado del campo.
 */
@Composable
fun BarraBusquedaTaurus(
    texto: String,
    onTextoChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    marcador: String = "Buscar por arete, código o apodo",
    onEscanear: (() -> Unit)? = null,
    icono: ImageVector = Icons.Filled.Search
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(Dimensiones.campoAlto)
                .clip(FormaCampo)
                .background(ColoresOperativos.lienzoApoyo)
                .padding(horizontal = Dimensiones.espacioLG),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = ColoresOperativos.tinta,
                modifier = Modifier.size(28.dp)
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (texto.isEmpty()) {
                    Text(
                        text = marcador,
                        style = TipografiaTaurus.entrada,
                        color = ColoresOperativos.bordeFuerte,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = texto,
                    onValueChange = onTextoChange,
                    singleLine = true,
                    textStyle = TipografiaTaurus.entrada.copy(color = ColoresOperativos.tinta),
                    cursorBrush = SolidColor(ColoresOperativos.ok),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (onEscanear != null) {
            Box(
                modifier = Modifier
                    .size(Dimensiones.campoAlto)
                    .clip(FormaCampo)
                    .background(ColoresOperativos.okContenedor)
                    .clickable(onClick = onEscanear)
                    .semantics { contentDescription = "Escanear arete" },
                contentAlignment = Alignment.Center
            ) {
                IconoEscaner()
            }
        }
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaCampos() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
        ) {
            BarraBusquedaTaurus(texto = "", onTextoChange = {}, onEscanear = {})
            CampoTaurus(
                valor = "204",
                onValorChange = {},
                rotulo = "Arete",
                onEscanear = {}
            )
            CampoTaurus(
                valor = "",
                onValorChange = {},
                rotulo = "Peso en kilogramos",
                marcador = "0",
                numerico = true,
                soporte = "Anterior: 298 kg el 15 oct"
            )
        }
    }
}
