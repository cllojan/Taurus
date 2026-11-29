package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Visor de la lectura en curso: el numero a 56sp, para confirmarlo de un
 * vistazo sin soltar la puerta del cepo.
 */
@Composable
fun VisorBalanza(
    valor: String,
    modifier: Modifier = Modifier,
    unidad: String = "kg",
    referencia: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzo)
            .border(Dimensiones.borde, ColoresOperativos.bordeFuerte, MaterialTheme.shapes.large)
            .padding(Dimensiones.espacioMD),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = valor.ifEmpty { "0" },
                style = TipografiaTaurus.balanza,
                color = if (valor.isEmpty()) ColoresOperativos.bordeFuerte else ColoresOperativos.tinta
            )
            Text(
                text = " " + unidad,
                style = MaterialTheme.typography.headlineMedium,
                color = ColoresOperativos.tinta,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        if (referencia != null) {
            Text(
                text = referencia,
                style = MaterialTheme.typography.bodyMedium,
                color = ColoresOperativos.tinta,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Teclado numerico propio, anclado al pie.
 *
 * La app no usa el teclado del sistema para pesos y aretes: sus teclas son
 * pequenas, cambian de tamano segun el fabricante y el teclado tapa la
 * pantalla. Aqui cada tecla mide 64dp y la posicion no cambia nunca, asi que
 * se teclea de memoria mirando al animal.
 *
 * @param onTeclaAccion accion de la tecla ancha de la derecha; null la oculta.
 * @param textoAccion rotulo de esa tecla, por ejemplo "Siguiente".
 */
@Composable
fun TecladoNumerico(
    onDigito: (Char) -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier,
    conDecimal: Boolean = true,
    onTeclaAccion: (() -> Unit)? = null,
    textoAccion: String = "Siguiente"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.espacioXS),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        listOf("123", "456", "789").forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                fila.forEach { digito ->
                    Tecla(texto = digito.toString(), onClick = { onDigito(digito) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
            if (conDecimal) {
                Tecla(texto = ".", onClick = { onDigito('.') })
            } else {
                Tecla(texto = "", onClick = {}, habilitada = false)
            }
            Tecla(texto = "0", onClick = { onDigito('0') })
            Tecla(
                texto = "←",
                onClick = onBorrar,
                descripcion = "Borrar último dígito",
                fondo = ColoresOperativos.lienzoApoyo
            )
        }
        if (onTeclaAccion != null) {
            BotonTactico(
                texto = textoAccion,
                onClick = onTeclaAccion,
                destacado = true
            )
        }
    }
}

@Composable
private fun RowScope.Tecla(
    texto: String,
    onClick: () -> Unit,
    descripcion: String? = null,
    habilitada: Boolean = true,
    fondo: Color = ColoresOperativos.lienzo
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(Dimensiones.botonAltoDestacado)
            .background(fondo, MaterialTheme.shapes.small)
            .border(Dimensiones.borde, ColoresOperativos.bordeFuerte, MaterialTheme.shapes.small)
            .clickable(enabled = habilitada, onClick = onClick)
            .semantics { if (descripcion != null) contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.headlineLarge,
            color = ColoresOperativos.tinta
        )
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaTeclado() {
    TaurusTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)) {
            VisorBalanza(
                valor = "312",
                modifier = Modifier.padding(horizontal = Dimensiones.margen),
                referencia = "Anterior: 298 kg el 15 oct"
            )
            TecladoNumerico(
                onDigito = {},
                onBorrar = {},
                onTeclaAccion = {},
                textoAccion = "Guardar y siguiente animal"
            )
        }
    }
}
