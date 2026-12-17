package com.example.taurus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCabecera
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/**
 * Cabecera verde: el bloque que abre toda pantalla de la app.
 *
 * Es el cambio de fondo del sistema de diseño nuevo. Antes habia una barra
 * superior gris de Material con el titulo en 20sp: indistinguible de cualquier
 * otra app. Ahora el titulo vive dentro de un bloque verde de ancho completo,
 * con las **esquinas de abajo redondeadas a 28dp**, y lo que viene debajo se le
 * monta encima. Es lo que le da identidad a la pantalla antes de leer una sola
 * palabra.
 *
 * ## El montaje, y por que no es un `offset`
 *
 * La tarjeta que sigue a la cabecera se le sube [montaje] dp. La forma obvia de
 * hacerlo -- desplazar la tarjeta con `offset` -- deja [montaje] dp de hueco
 * muerto al final de la pantalla, porque `offset` mueve el dibujo pero no la
 * medida.
 *
 * Asi que se hace al reves: la cabecera **reserva menos espacio del que pinta**.
 * Ocupa `alto - montaje` en la medida y dibuja `alto` de verde, que se desborda
 * hacia abajo. Lo que venga despues en la `Column` se coloca justo donde acaba
 * el espacio reservado y se dibuja despues, asi que tapa el sobrante. Sin
 * huecos y sin desplazamientos que haya que compensar a mano.
 *
 * @param alto altura visual del verde: [Dimensiones.cabeceraAlta] en una
 *   seccion principal, [Dimensiones.cabeceraBaja] en una vista secundaria.
 * @param montaje cuanto de ese verde queda tapado por lo que viene debajo. En
 *   cero, la cabecera ocupa todo su alto y nada se le monta.
 */
@Composable
fun CabeceraVerde(
    modifier: Modifier = Modifier,
    alto: Dp = Dimensiones.cabeceraBaja,
    montaje: Dp = 0.dp,
    contenido: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(alto - montaje)
    ) {
        // El verde, a su alto real. `requiredHeight` y no `height`: tiene que
        // poder pasarse de lo que mide la caja que lo contiene.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(alto)
                .clip(FormaCabecera)
                .background(ColoresOperativos.ok)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Dimensiones.margen,
                    end = Dimensiones.margen,
                    top = Dimensiones.espacioLG
                ),
            content = contenido
        )
    }
}

/**
 * Cabecera de seccion principal: saludo, fecha y, si hay algo pendiente, la
 * pildora de sincronizacion.
 *
 * @param pendientes registros sin subir. En cero **no se dibuja nada**: una
 *   pildora que dice "0 sin subir" es ruido permanente, y el sistema de diseño
 *   la pide solo cuando hay algo que resolver.
 */
@Composable
fun CabeceraSeccion(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    alto: Dp = Dimensiones.cabeceraAlta,
    montaje: Dp = Dimensiones.montaje,
    pendientes: Int = 0,
    onPendientes: (() -> Unit)? = null,
    onVolver: (() -> Unit)? = null
) {
    CabeceraVerde(modifier = modifier, alto = alto, montaje = montaje) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onVolver != null) {
                    BotonCabecera(
                        icono = IconosTaurus.volver,
                        descripcion = "Volver",
                        onClick = onVolver
                    )
                }
                Column(
                    modifier = Modifier.padding(
                        start = if (onVolver != null) Dimensiones.espacioSM else 0.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
                ) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ColoresOperativos.sobreOk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitulo != null) {
                        Text(
                            text = subtitulo,
                            style = MaterialTheme.typography.bodySmall,
                            color = ColoresOperativos.sobreOkSuave
                        )
                    }
                }
            }

            if (pendientes > 0) {
                PildoraSincronizacion(pendientes = pendientes, onClick = onPendientes)
            }
        }
    }
}

/**
 * Boton de icono sobre el verde: volver, buscar, compartir.
 *
 * 48dp de lado -- por debajo del minimo tactil de 56dp a proposito, porque es
 * la unica excepcion que el diseño hace: un icono de cabecera de 56dp se come
 * el titulo. El area de pulsacion de Material ya se extiende a 48dp.
 */
@Composable
fun BotonCabecera(
    @DrawableRes icono: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BotonIconoTaurus(
        icono = icono,
        descripcion = descripcion,
        onClick = onClick,
        tinte = ColoresOperativos.sobreOk,
        lado = 48.dp,
        modifier = modifier
    )
}

/**
 * Pildora de sincronizacion: punto ambar y cuenta de registros sin subir.
 *
 * Translucida sobre el verde, no solida: tiene que leerse como un estado de la
 * cabecera y no como un boton que compite con el titulo.
 */
@Composable
fun PildoraSincronizacion(
    pendientes: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(FormaCapsula)
            .background(ColoresOperativos.sobreOk.copy(alpha = 0.20f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Dimensiones.espacioMD, vertical = Dimensiones.espacioSM),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(ColoresOperativos.advertenciaContenedor, CircleShape)
        )
        Text(
            text = "$pendientes sin subir",
            style = MaterialTheme.typography.labelMedium,
            color = ColoresOperativos.sobreOk
        )
    }
}

/**
 * Tarjeta montada sobre la cabecera: la cifra que mas importa en la pantalla.
 *
 * Es la **unica tarjeta con sombra** del sistema, junto al boton flotante, y la
 * unica superficie blanca en modo claro. Las dos cosas van juntas y por el
 * mismo motivo: tiene que leerse por encima del verde, y nada mas en la app
 * tiene que hacer eso.
 *
 * La sombra es de 4dp y casi no se ve. Si se nota, esta mal.
 */
@Composable
fun TarjetaMontada(
    modifier: Modifier = Modifier,
    relleno: Dp = Dimensiones.rellenoTarjeta,
    fondo: Color = ColoresOperativos.lienzoAlto,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = Dimensiones.sombraMontada,
                shape = FormaTarjeta,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            )
            .clip(FormaTarjeta)
            .background(fondo)
            .padding(relleno),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG),
        content = contenido
    )
}

@Preview(widthDp = 412, heightDp = 420, showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun VistaCabecera() {
    TaurusTheme {
        Column {
            CabeceraSeccion(
                titulo = "Hola, buenos días",
                subtitulo = "Martes, 16 de diciembre",
                pendientes = 12
            )
            TarjetaMontada(modifier = Modifier.padding(horizontal = Dimensiones.margen)) {
                Text(
                    text = "Tu hato",
                    style = MaterialTheme.typography.titleLarge,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = "36 animales",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ColoresOperativos.tintaSuave
                )
            }
        }
    }
}
