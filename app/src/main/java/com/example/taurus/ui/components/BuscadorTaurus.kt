package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCampo
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Buscador: campo de 56dp con la lupa dentro y la X para vaciarlo.
 *
 * Va **montado sobre la cabecera verde**, asi que es opaco y lleva la sombra
 * tenue de la tarjeta montada: es lo que lo despega del verde.
 *
 * No usa `OutlinedTextField`. Ese componente reserva sitio para una etiqueta
 * flotante arriba, lo que obliga a un alto de 64dp y deja el texto descentrado;
 * y su `label` desaparece al escribir, justo cuando haria falta recordar por
 * que se esta buscando. Aqui el texto de ayuda es un marcador de posicion, y lo
 * que importa es el blanco tactil.
 *
 * @param textoAyuda dice **por que campos se busca**. "Buscar" a secas no dice
 *   si el arete sirve; "Buscar por arete, código o apodo" si.
 */
@Composable
fun BuscadorTaurus(
    valor: String,
    onValorCambiado: (String) -> Unit,
    modifier: Modifier = Modifier,
    textoAyuda: String = "Buscar",
    montado: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimensiones.campoAlto)
            .then(
                if (montado) {
                    Modifier.shadow(
                        elevation = Dimensiones.sombraMontada,
                        shape = FormaCampo,
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.06f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(FormaCampo)
            .background(
                if (montado) ColoresOperativos.lienzoAlto else ColoresOperativos.lienzoApoyo
            )
            .then(
                // El borde del campo: el unico borde del sistema. En el
                // buscador montado se queda, porque sobre blanco con blanco
                // alrededor no hay nada mas que diga donde empieza el campo.
                if (montado) {
                    Modifier.border(Dimensiones.borde, ColoresOperativos.bordeCampo, FormaCampo)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = Dimensiones.espacioLG),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
    ) {
        IconoTaurus(
            icono = IconosTaurus.buscar,
            contentDescription = null,
            tinte = ColoresOperativos.tintaSuave,
            lado = Dimensiones.espacioXL
        )

        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = valor,
                onValueChange = onValorCambiado,
                singleLine = true,
                textStyle = TipografiaTaurus.entrada.copy(color = ColoresOperativos.tinta),
                cursorBrush = SolidColor(ColoresOperativos.ok),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth()
            )
            if (valor.isEmpty()) {
                Text(
                    text = textoAyuda,
                    style = TipografiaTaurus.entrada,
                    color = ColoresOperativos.tintaSuave
                )
            }
        }

        if (valor.isNotEmpty()) {
            BotonIconoTaurus(
                icono = IconosTaurus.cerrar,
                descripcion = "Borrar la búsqueda",
                onClick = { onValorCambiado("") },
                tinte = ColoresOperativos.tintaSuave
            )
        }
    }
}

@Preview(widthDp = 412, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaBuscador() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
        ) {
            BuscadorTaurus(
                valor = "",
                onValorCambiado = {},
                textoAyuda = "Buscar por arete, código o apodo",
                montado = true
            )
            BuscadorTaurus(valor = "Colorado", onValorCambiado = {})
        }
    }
}
