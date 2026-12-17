package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.taurus.ui.theme.ColoresOperativos

/**
 * Carga en curso.
 *
 * **Pinta el fondo de la pantalla**, y eso no es decoracion. La cabecera verde
 * reserva menos alto del que dibuja, para que la tarjeta montada le tape el
 * sobrante; mientras se carga no hay tarjeta, asi que si esto fuera
 * transparente asomaria una franja de verde suelta bajo la cabecera. Opaco, la
 * pantalla entra limpia.
 */
@Composable
fun IndicadorCarga(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = ColoresOperativos.ok)
    }
}
