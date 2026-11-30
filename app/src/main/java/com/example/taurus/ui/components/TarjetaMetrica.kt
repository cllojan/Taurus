package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Tarjeta de cifra: el numero grande arriba, la etiqueta debajo.
 *
 * La etiqueta va **abajo y no arriba** porque el ojo va primero al numero, y
 * ese es el principio del sistema: el dato es el protagonista y la interfaz
 * desaparece. Leer "EN DESARROLLO" antes que "24" invierte justamente eso.
 *
 * Sin borde y sin sombra: la tarjeta se distingue por su relleno y por el aire
 * que la rodea.
 */
@Composable
fun TarjetaMetrica(
    titulo: String,
    valor: String,
    detalle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoApoyo, FormaTarjeta)
            .padding(Dimensiones.rellenoTarjeta),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(
            text = valor,
            style = TipografiaTaurus.cifra,
            color = ColoresOperativos.tinta
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall,
            color = ColoresOperativos.tintaSuave
        )
        if (detalle != null) {
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave
            )
        }
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFAFAF9, showBackground = true)
@Composable
private fun VistaTarjetasMetrica() {
    TaurusTheme {
        Row(
            modifier = Modifier.padding(Dimensiones.margen),
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
        ) {
            TarjetaMetrica("En desarrollo", "24", modifier = Modifier.weight(1f))
            TarjetaMetrica("En engorde", "12", modifier = Modifier.weight(1f))
            TarjetaMetrica("Total", "36", modifier = Modifier.weight(1f))
        }
    }
}
