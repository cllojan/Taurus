package com.example.taurus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Icono del sistema: un Material Symbols Rounded de `res/drawable`.
 *
 * Existe para no repetir `painterResource` y un `size` en cada sitio, y sobre
 * todo para que el tamaño por defecto sea el del diseño -- 24dp -- en vez del
 * que cada pantalla decida.
 *
 * @param icono una constante de `IconosTaurus`, nunca un `R.drawable` suelto:
 *   lo que el icono *significa* se decide una vez, en ese objeto.
 */
@Composable
fun IconoTaurus(
    @DrawableRes icono: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tinte: Color = LocalContentColor.current,
    lado: Dp = 24.dp
) {
    Icon(
        painter = painterResource(icono),
        contentDescription = contentDescription,
        tint = tinte,
        modifier = modifier.size(lado)
    )
}

/**
 * Boton de solo icono: circular, 40dp, sin relleno.
 *
 * Para acciones accesorias dentro de una fila o un campo -- borrar la busqueda,
 * cambiar de vista, desplegar. La accion principal de una pantalla **nunca** es
 * un icono suelto: va al pie, con su texto y 56dp de alto.
 */
@Composable
fun BotonIconoTaurus(
    @DrawableRes icono: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tinte: Color = LocalContentColor.current,
    fondo: Color = Color.Transparent,
    lado: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(lado)
            .clip(CircleShape)
            .background(fondo)
            .clickable(
                onClick = onClick,
                role = Role.Button,
                onClickLabel = descripcion
            ),
        contentAlignment = Alignment.Center
    ) {
        IconoTaurus(icono = icono, contentDescription = descripcion, tinte = tinte)
    }
}
