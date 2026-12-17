package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.TaurusTheme

/** Estado de la conexion y del envio de registros al servidor central. */
enum class EstadoConexion { SIN_CONEXION, SINCRONIZANDO, CONECTADO }

/**
 * Aviso de que hay registros sin subir.
 *
 * ## Que cambio, y por que
 *
 * Antes era una franja de 40dp fija en el borde superior de **toda** pantalla,
 * en mayuscula sostenida, que incluso con todo al dia decia "CONECTADO — DATOS
 * AL DÍA". El sistema de diseño nuevo lo dice al reves, y tiene razon: el aviso
 * **aparece solo si hay algo pendiente**. Un indicador permanente que casi
 * siempre dice "todo bien" se deja de ver a la semana, y entonces tampoco se ve
 * el dia que dice otra cosa.
 *
 * Con todo subido esto no dibuja nada. Para la cuenta de pendientes dentro de la
 * cabecera verde esta `PildoraSincronizacion`; esta franja es para cuando hace
 * falta decir ademas *por que* estan pendientes.
 *
 * Ojo: todavia no hay sincronizacion. El componente existe y esta sin montar a
 * proposito, esperando a que haya una cola de salida de verdad.
 *
 * @param pendientes registros guardados en local que aun no se han subido.
 * @param progreso avance de 0f a 1f mientras sincroniza; null = indeterminado.
 * @param onClick lleva a la pantalla de sincronizacion. Como la franja dice que
 *   algo esta pendiente, tiene que poder llevar a donde se resuelve.
 */
@Composable
fun FranjaConexion(
    estado: EstadoConexion,
    pendientes: Int,
    modifier: Modifier = Modifier,
    progreso: Float? = null,
    onClick: (() -> Unit)? = null
) {
    // Con todo al dia no hay nada que avisar.
    if (estado == EstadoConexion.CONECTADO && pendientes == 0) return

    val nivel = when (estado) {
        EstadoConexion.SIN_CONEXION -> NivelEstado.PELIGRO
        EstadoConexion.SINCRONIZANDO -> NivelEstado.ADVERTENCIA
        EstadoConexion.CONECTADO -> NivelEstado.ADVERTENCIA
    }
    val texto = when (estado) {
        EstadoConexion.SIN_CONEXION -> if (pendientes == 1) {
            "Sin conexión · 1 registro sin subir"
        } else {
            "Sin conexión · $pendientes registros sin subir"
        }
        EstadoConexion.SINCRONIZANDO -> "Subiendo · faltan $pendientes"
        EstadoConexion.CONECTADO -> if (pendientes == 1) {
            "1 registro sin subir"
        } else {
            "$pendientes registros sin subir"
        }
    }
    val tinta: Color = nivel.tinta

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(FormaCapsula)
            .background(nivel.contenedor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = texto
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimensiones.franjaEstadoAlto)
                .padding(
                    horizontal = Dimensiones.espacioLG,
                    vertical = Dimensiones.espacioSM
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(nivel.color)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall,
                color = tinta,
                modifier = Modifier.weight(1f)
            )
            if (onClick != null) {
                IconoTaurus(
                    icono = IconosTaurus.avanzar,
                    contentDescription = null,
                    tinte = tinta,
                    lado = 20.dp
                )
            }
        }
        if (estado == EstadoConexion.SINCRONIZANDO) {
            if (progreso == null) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = tinta,
                    trackColor = nivel.contenedor
                )
            } else {
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier.fillMaxWidth(),
                    color = tinta,
                    trackColor = nivel.contenedor
                )
            }
        }
    }
}

@Preview(widthDp = 412, backgroundColor = 0xFFFAF9F6, showBackground = true)
@Composable
private fun VistaFranjaConexion() {
    TaurusTheme {
        Column(
            modifier = Modifier.padding(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
        ) {
            FranjaConexion(EstadoConexion.SIN_CONEXION, pendientes = 14, onClick = {})
            FranjaConexion(EstadoConexion.SINCRONIZANDO, pendientes = 6, progreso = 0.4f)
            // Con todo al dia no dibuja nada: aqui no se ve una tercera franja.
            FranjaConexion(EstadoConexion.CONECTADO, pendientes = 0)
        }
    }
}
