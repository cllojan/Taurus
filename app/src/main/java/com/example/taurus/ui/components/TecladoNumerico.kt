package com.example.taurus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import com.example.taurus.ui.theme.FormaTecla
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Visor de la lectura en curso: el numero a 56sp, para confirmarlo de un
 * vistazo sin soltar la puerta del cepo.
 */
@Composable
fun VisorBalanza(
    valor: String,
    /**
     * Lo que se escribe junto al numero: "kg" o "@".
     *
     * Sin valor por defecto a proposito. Con `= "kg"` una pantalla nueva podria
     * mostrar kilos aunque la finca trabaje en arrobas, y compilaria sin
     * protestar: el visor diria "30 kg" de un animal de 30 arrobas.
     */
    unidad: String,
    modifier: Modifier = Modifier,
    referencia: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // Sin recuadro: el numero se lee de lejos por su tamaño, no porque
            // tenga una caja alrededor.
            .padding(vertical = Dimensiones.espacioXL),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = valor.ifEmpty { "0" },
                style = TipografiaTaurus.balanza,
                color = if (valor.isEmpty()) {
                    ColoresOperativos.tintaSuave
                } else {
                    ColoresOperativos.tinta
                }
            )
            Text(
                text = " " + unidad,
                style = MaterialTheme.typography.headlineLarge,
                color = ColoresOperativos.tintaSuave,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        if (referencia != null) {
            Text(
                text = referencia,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave,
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
            .background(ColoresOperativos.lienzo)
            .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioSM),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        listOf("123", "456", "789").forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)) {
                fila.forEach { digito ->
                    Tecla(texto = digito.toString(), onClick = { onDigito(digito) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)) {
            if (conDecimal) {
                Tecla(texto = ".", onClick = { onDigito('.') })
            } else {
                Tecla(texto = null, onClick = {}, habilitada = false)
            }
            Tecla(texto = "0", onClick = { onDigito('0') })
            Tecla(
                texto = null,
                icono = IconosTaurus.borrar,
                onClick = onBorrar,
                descripcion = "Borrar último dígito",
                fondo = ColoresOperativos.lienzoAlto
            )
        }
        if (onTeclaAccion != null) {
            BotonTactico(
                texto = textoAccion,
                onClick = onTeclaAccion,
                modifier = Modifier.fillMaxWidth(),
                estilo = EstiloBoton.SECUNDARIO
            )
        }
    }
}

@Composable
private fun RowScope.Tecla(
    texto: String?,
    onClick: () -> Unit,
    @DrawableRes icono: Int? = null,
    descripcion: String? = null,
    habilitada: Boolean = true,
    fondo: Color = ColoresOperativos.lienzoApoyo
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(Dimensiones.teclaAlto)
            // Sin borde: las teclas se separan por el espacio entre ellas y se
            // distinguen del fondo por su relleno.
            .background(fondo, FormaTecla)
            .clickable(enabled = habilitada, onClick = onClick)
            .semantics { if (descripcion != null) contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        if (icono != null) {
            IconoTaurus(
                icono = icono,
                contentDescription = null,
                tinte = ColoresOperativos.tinta
            )
        } else if (texto != null) {
            Text(
                text = texto,
                style = TipografiaTaurus.tecla,
                color = ColoresOperativos.tinta
            )
        }
    }
}

@Preview(widthDp = 412, backgroundColor = 0xFFFAF9F6, showBackground = true)
@Composable
private fun VistaTeclado() {
    TaurusTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)) {
            VisorBalanza(
                valor = "312",
                unidad = "kg",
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
