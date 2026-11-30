package com.example.taurus.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Pantalla de lista vacia: dice que no hay registros y que hay que crearlos.
 *
 * No viene de Stitch, donde las doce pantallas se dibujaron con datos. Se
 * resuelve con el mismo lenguaje del design system (marco solido, sin sombras,
 * texto grande) porque en campo el vacio se confunde con una carga a medias o
 * con un filtro mal puesto: el mensaje tiene que ser explicito.
 *
 * @param descripcion dice que falta y como se agrega. No es un adorno: es la
 *   instruccion que evita la llamada "la app no muestra nada".
 * @param textoAccion rotulo del boton; si no hay accion disponible todavia, se
 *   omite y la instruccion queda solo en el texto.
 */
@Composable
fun PantallaVacia(
    titulo: String,
    modifier: Modifier = Modifier,
    descripcion: String? = null,
    textoAccion: String? = null,
    onAccion: (() -> Unit)? = null,
    icono: ImageVector = Icons.Filled.Add
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensiones.espacioXL),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(ColoresOperativos.lienzoApoyo, FormaCapsula),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = ColoresOperativos.bordeFuerte,
                modifier = Modifier.size(48.dp)
            )
        }

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium,
            color = ColoresOperativos.tinta,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Dimensiones.espacioMD)
        )

        if (descripcion != null) {
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyLarge,
                color = ColoresOperativos.tinta,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = Dimensiones.espacioXS)
                    .widthIn(max = 320.dp)
            )
        }

        if (textoAccion != null && onAccion != null) {
            BotonTactico(
                texto = textoAccion,
                onClick = onAccion,
                icono = Icons.Filled.Add,
                modifier = Modifier
                    .padding(top = Dimensiones.espacioLG)
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 640, backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun VistaPantallaVacia() {
    TaurusTheme {
        PantallaVacia(
            titulo = "Sin animales",
            descripcion = "Todavía no hay ningún animal registrado. " +
                "Agrega el primero para empezar a medir la ceba.",
            textoAccion = "Agregar animal",
            onAccion = {}
        )
    }
}
