package com.example.taurus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta

/**
 * Tarjeta del sistema: relleno de contenedor, radio 20dp, **sin borde y sin
 * sombra**.
 *
 * Reemplaza al `Card` de Material, que trae una sombra de 1dp y un radio de
 * 12dp. Las dos cosas estan prohibidas por el sistema de diseño: la jerarquia
 * se arma con el tono de la superficie, no con sombras, y los radios cortos
 * son de lo que mas envejece una interfaz.
 *
 * Una tarjeta es **una unidad de informacion**, no una caja decorativa. Si lo
 * que va dentro no responde una pregunta por si solo, probablemente no sea una
 * tarjeta.
 *
 * @param relleno el padding interior; 20dp por defecto. Se pone en cero cuando
 *   el contenido llega al borde, como una fila con foto.
 */
@Composable
fun TarjetaTaurus(
    modifier: Modifier = Modifier,
    fondo: Color = ColoresOperativos.lienzoApoyo,
    relleno: androidx.compose.ui.unit.Dp = Dimensiones.rellenoTarjeta,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .background(fondo)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(relleno),
        content = contenido
    )
}
