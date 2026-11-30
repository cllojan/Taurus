package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Los tres papeles de un boton. **Un solo boton verde solido por pantalla.**
 */
enum class EstiloBoton {
    /** Verde solido. La accion principal, al pie y de ancho completo. */
    PRIMARIO,

    /** El mismo verde sobre contenedor primario, sin borde. */
    SECUNDARIO,

    /** Rojo sobre contenedor de bloqueo: dar de baja, anular. */
    DESTRUCTIVO,

    /** Solo texto verde. Para la accion de tercer nivel. */
    TEXTO
}

/**
 * Boton de accion: **capsula de 56dp**.
 *
 * El alto no es estetico — se pulsa con guante, con la mano sucia y a veces en
 * movimiento. La forma si: capsula completa, sin borde, sin sombra y sin
 * relieve. Un boton rectangular de esquina corta con sombra es de las cosas
 * que delatan una app de hace diez años.
 *
 * @param destacado se conserva por compatibilidad; ya no cambia el alto,
 *   porque en el sistema nuevo todos los botones miden 56dp. Lo que distingue
 *   a la accion principal es que esta al pie y ocupa el ancho, no que sea mas
 *   alta que las demas.
 */
@Composable
fun BotonTactico(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloBoton = EstiloBoton.PRIMARIO,
    icono: ImageVector? = null,
    habilitado: Boolean = true,
    @Suppress("UNUSED_PARAMETER") destacado: Boolean = false
) {
    if (estilo == EstiloBoton.TEXTO) {
        TextButton(
            onClick = onClick,
            enabled = habilitado,
            modifier = modifier.defaultMinSize(minHeight = Dimensiones.botonAlto)
        ) {
            Contenido(texto, icono, MaterialTheme.typography.labelLarge)
        }
        return
    }

    val fondo = when (estilo) {
        EstiloBoton.PRIMARIO -> ColoresOperativos.ok
        EstiloBoton.SECUNDARIO -> ColoresOperativos.okContenedor
        else -> ColoresOperativos.peligroContenedor
    }
    val tinta = when (estilo) {
        EstiloBoton.PRIMARIO -> ColoresOperativos.lienzo
        EstiloBoton.SECUNDARIO -> ColoresOperativos.sobreOkContenedor
        else -> ColoresOperativos.sobrePeligroContenedor
    }

    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = FormaCapsula,
        colors = ButtonDefaults.buttonColors(
            containerColor = fondo,
            contentColor = tinta,
            disabledContainerColor = ColoresOperativos.lienzoAlto,
            disabledContentColor = ColoresOperativos.tintaSuave
        ),
        // Sin sombra: la jerarquia se arma con el tono de la superficie.
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Dimensiones.espacioXL
        ),
        modifier = modifier.defaultMinSize(minHeight = Dimensiones.botonAlto)
    ) {
        Contenido(texto, icono, MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun Contenido(
    texto: String,
    icono: ImageVector?,
    estilo: androidx.compose.ui.text.TextStyle
) {
    if (icono != null) {
        Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(20.dp))
        androidx.compose.foundation.layout.Spacer(Modifier.size(Dimensiones.espacioSM))
    }
    Text(text = texto, style = estilo)
}

/**
 * Barra de la accion principal, anclada al pie.
 *
 * Sin linea divisoria arriba: el sistema de diseño la prohibe por nombre, y en
 * su lugar separa por espacio. Va del color del fondo, no de un gris distinto,
 * para que no parezca una barra de herramientas pegada.
 */
@Composable
fun BarraAccionPie(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzo)
            .padding(
                start = Dimensiones.margen,
                end = Dimensiones.margen,
                top = Dimensiones.espacioMD,
                bottom = Dimensiones.espacioLG
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) { contenido() }
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFFAFAF9, showBackground = true)
@Composable
private fun VistaBotones() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
        ) {
            BotonTactico("Guardar y siguiente animal", {}, Modifier.fillMaxWidth())
            BotonTactico(
                "Agregar otro producto", {}, Modifier.fillMaxWidth(),
                estilo = EstiloBoton.SECUNDARIO, icono = Icons.Filled.Add
            )
            BotonTactico(
                "Dar de baja", {}, Modifier.fillMaxWidth(),
                estilo = EstiloBoton.DESTRUCTIVO
            )
            BotonTactico("Ver todos", {}, estilo = EstiloBoton.TEXTO)
            BotonTactico("Guardar", {}, Modifier.fillMaxWidth(), habilitado = false)
        }
    }
}
