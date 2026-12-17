package com.example.taurus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Pantalla sin registros: dice que no hay nada y que hay que crearlo.
 *
 * Sigue el patron de estado vacio del sistema de diseño: tarjeta montada, icono
 * en un circulo de contenedor primario, titulo, una frase y **un solo boton**.
 * Nada de ilustraciones: el sistema de diseño las prohibe, y ademas no dicen
 * nada que el texto no diga mejor.
 *
 * El vacio en campo se confunde con una carga a medias o con un filtro mal
 * puesto, asi que el mensaje tiene que ser explicito sobre cual de las dos
 * cosas es. Por eso la descripcion no es un adorno.
 *
 * @param descripcion dice que falta y como se agrega. Es la instruccion que
 *   evita la llamada "la app no muestra nada".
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
    @DrawableRes icono: Int = IconosTaurus.agregar
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // Opaco por el mismo motivo que el indicador de carga: la cabecera
            // verde dibuja mas alto del que reserva, contando con que lo de
            // abajo la tape.
            .background(ColoresOperativos.lienzo)
            .padding(horizontal = Dimensiones.margen),
        verticalArrangement = Arrangement.Center
    ) {
        TarjetaMontada(relleno = Dimensiones.espacio2XL) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(64.dp)
                    .background(ColoresOperativos.okContenedor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconoTaurus(
                    icono = icono,
                    contentDescription = null,
                    tinte = ColoresOperativos.sobreOkContenedor,
                    lado = Dimensiones.iconoGrande
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ColoresOperativos.tinta,
                    textAlign = TextAlign.Center
                )
                if (descripcion != null) {
                    Text(
                        text = descripcion,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ColoresOperativos.tintaSuave,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (textoAccion != null && onAccion != null) {
                BotonTactico(
                    texto = textoAccion,
                    onClick = onAccion,
                    icono = IconosTaurus.agregar,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(widthDp = 412, heightDp = 640, backgroundColor = 0xFFFAF9F6, showBackground = true)
@Composable
private fun VistaPantallaVacia() {
    TaurusTheme {
        PantallaVacia(
            titulo = "Todavía no hay animales",
            descripcion = "Carga tu primer lote o animal para empezar a registrar " +
                "pesajes y ganancias diarias.",
            textoAccion = "Agregar animales",
            onAccion = {},
            icono = IconosTaurus.animales
        )
    }
}
