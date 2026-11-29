package com.example.taurus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme

/** Jerarquia de accion del design system de campo. */
enum class EstiloBoton { PRIMARIO, SECUNDARIO, DESTRUCTIVO }

/**
 * Boton de accion tactica: 56dp de alto como minimo y ancho completo.
 *
 * El tamano no es estetico. Se pulsa con guante de vaqueria, con la mano
 * sucia y a veces en movimiento, asi que el blanco tactil manda sobre la
 * densidad de informacion.
 *
 * @param destacado usa 64dp, la altura de la accion principal anclada al pie.
 */
@Composable
fun BotonTactico(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloBoton = EstiloBoton.PRIMARIO,
    icono: ImageVector? = null,
    destacado: Boolean = false,
    habilitado: Boolean = true
) {
    val colores = when (estilo) {
        EstiloBoton.PRIMARIO -> ButtonDefaults.buttonColors(
            containerColor = ColoresOperativos.ok,
            contentColor = Color.White
        )

        EstiloBoton.SECUNDARIO -> ButtonDefaults.buttonColors(
            containerColor = ColoresOperativos.lienzo,
            contentColor = ColoresOperativos.tinta
        )

        EstiloBoton.DESTRUCTIVO -> ButtonDefaults.buttonColors(
            containerColor = ColoresOperativos.peligro,
            contentColor = Color.White
        )
    }
    val borde = if (estilo == EstiloBoton.SECUNDARIO) {
        BorderStroke(Dimensiones.borde, ColoresOperativos.tinta)
    } else {
        null
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(
                minHeight = if (destacado) Dimensiones.botonAltoDestacado else Dimensiones.botonAlto
            ),
        enabled = habilitado,
        shape = MaterialTheme.shapes.large,
        colors = colores,
        border = borde,
        contentPadding = PaddingValues(
            horizontal = Dimensiones.espacioMD,
            vertical = Dimensiones.espacioSM
        )
    ) {
        if (icono != null) {
            Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(Dimensiones.espacioXS))
        }
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Zona de pulgar: ancla las acciones permanentes al pie de la pantalla.
 *
 * El sistema prescinde de sombras difusas, que se vuelven invisibles a pleno
 * sol, asi que la separacion respecto al contenido se hace con un trazo
 * solido de 2dp.
 */
@Composable
fun BarraAccionPie(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(Dimensiones.borde)
                .background(ColoresOperativos.bordeFuerte)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColoresOperativos.lienzo)
                .padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM),
            content = contenido
        )
    }
}

@Preview(widthDp = 390)
@Composable
private fun VistaBotones() {
    TaurusTheme {
        BarraAccionPie {
            BotonTactico(
                texto = "Guardar y siguiente animal",
                onClick = {},
                icono = Icons.Filled.Check,
                destacado = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)) {
                BotonTactico("Guardar borrador", {}, Modifier.weight(1f), EstiloBoton.SECUNDARIO)
                BotonTactico("Descartar", {}, Modifier.weight(1f), EstiloBoton.DESTRUCTIVO)
            }
        }
    }
}
