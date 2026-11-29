package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TaurusTheme

/** Estado de la conexion y del envio de registros al servidor central. */
enum class EstadoConexion { SIN_CONEXION, SINCRONIZANDO, CONECTADO }

/**
 * Franja fija de 40dp en el borde superior de toda pantalla.
 *
 * Es el primer componente del design system y no se oculta nunca: en el
 * potrero no hay senal, y el usuario necesita saber de un vistazo si lo que
 * acaba de registrar ya salio del telefono o sigue esperando.
 *
 * @param pendientes registros guardados en local que aun no se han subido.
 * @param progreso avance de 0f a 1f mientras sincroniza; null = indeterminado.
 */
@Composable
fun FranjaConexion(
    estado: EstadoConexion,
    pendientes: Int,
    modifier: Modifier = Modifier,
    progreso: Float? = null
) {
    val fondo: Color
    val tinta: Color
    val texto: String
    when (estado) {
        EstadoConexion.SIN_CONEXION -> {
            fondo = ColoresOperativos.tinta
            tinta = Color.White
            texto = if (pendientes == 1) {
                "SIN CONEXIÓN — 1 REGISTRO PENDIENTE"
            } else {
                "SIN CONEXIÓN — " + pendientes + " REGISTROS PENDIENTES"
            }
        }

        EstadoConexion.SINCRONIZANDO -> {
            fondo = ColoresOperativos.advertencia
            tinta = ColoresOperativos.tinta
            texto = "SINCRONIZANDO — " + pendientes + " POR SUBIR"
        }

        EstadoConexion.CONECTADO -> {
            fondo = ColoresOperativos.ok
            tinta = Color.White
            texto = "CONECTADO — DATOS AL DÍA"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(fondo)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = texto
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimensiones.franjaEstadoAlto)
                .padding(horizontal = Dimensiones.margen),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (estado == EstadoConexion.CONECTADO) Color.White
                        else ColoresOperativos.advertencia
                    )
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.labelSmall,
                color = tinta
            )
        }
        if (estado == EstadoConexion.SINCRONIZANDO) {
            if (progreso == null) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = ColoresOperativos.tinta,
                    trackColor = fondo
                )
            } else {
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier.fillMaxWidth(),
                    color = ColoresOperativos.tinta,
                    trackColor = fondo
                )
            }
        }
    }
}

@Preview(widthDp = 390)
@Composable
private fun VistaFranjaConexion() {
    TaurusTheme {
        Column {
            FranjaConexion(EstadoConexion.SIN_CONEXION, pendientes = 14)
            FranjaConexion(EstadoConexion.SINCRONIZANDO, pendientes = 6, progreso = 0.4f)
            FranjaConexion(EstadoConexion.CONECTADO, pendientes = 0)
        }
    }
}
