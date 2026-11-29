package com.example.taurus.ui.feature.compras.alta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Sexo
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones

/**
 * Paso 1 de la compra: los datos que comparten todos los animales del lote.
 *
 * El orden de los campos sigue el de la conversacion real de una compra: a
 * quien le compre, cuando, a donde entran, que son, como se acordo el precio
 * y cuantos son. El numero de animales va al final y en grande porque es el
 * que decide cuantas fichas se crean.
 */
@Composable
fun NuevaCompraScreen(
    uiState: NuevaCompraUiState,
    onFormularioCambiado: (FormularioCompra) -> Unit,
    onCantidadCambiada: (Int) -> Unit,
    onCrear: () -> Unit,
    onNuevoProveedor: () -> Unit,
    onFichasCreadas: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.idCompraCreada) {
        uiState.idCompraCreada?.let(onFichasCreadas)
    }

    val form = uiState.formulario

    PantallaFormulario(
        textoAccion = uiState.textoAccion,
        onAccion = onCrear,
        habilitado = uiState.puedeCrear,
        modifier = modifier
    ) {
        SelectorTaurus(
            rotulo = "Proveedor",
            opciones = uiState.proveedores,
            seleccionada = uiState.proveedores.firstOrNull { it.id == form.idProveedor },
            onSeleccion = { onFormularioCambiado(form.copy(idProveedor = it.id)) },
            textoDe = { it.nombre },
            marcador = if (uiState.hayProveedores) "Sin seleccionar" else "No hay proveedores"
        )
        if (!uiState.hayProveedores) {
            OutlinedButton(onClick = onNuevoProveedor, modifier = Modifier.fillMaxWidth()) {
                Text("Agregar un proveedor primero")
            }
        }

        SelectorTaurus(
            rotulo = "Potrero de destino",
            opciones = uiState.potreros,
            seleccionada = uiState.potreros.firstOrNull { it.id == form.idPotreroDestino },
            onSeleccion = { onFormularioCambiado(form.copy(idPotreroDestino = it.id)) },
            textoDe = { it.nombre }
        )

        SelectorTaurus(
            rotulo = "Raza",
            opciones = uiState.razas,
            seleccionada = uiState.razas.firstOrNull { it.id == form.idRaza },
            onSeleccion = { onFormularioCambiado(form.copy(idRaza = it.id)) },
            textoDe = { it.nombre }
        )

        EtiquetaGrupo("Sexo")
        Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
            Sexo.entries.forEach { sexo ->
                ChipFiltro(
                    texto = sexo.etiqueta,
                    seleccionado = form.sexo == sexo,
                    onClick = { onFormularioCambiado(form.copy(sexo = sexo)) }
                )
            }
        }

        // Las tres modalidades se usan de verdad, y cambian que dato se pide:
        // por animal el precio se teclea uno por uno en el paso 2; por kilo se
        // acuerda una tarifa; por lote se acuerda un total.
        EtiquetaGrupo("Como se acordo el precio")
        Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
            ModalidadPrecio.entries.forEach { modalidad ->
                ChipFiltro(
                    texto = modalidad.etiqueta,
                    seleccionado = form.modalidadPrecio == modalidad,
                    onClick = { onFormularioCambiado(form.copy(modalidadPrecio = modalidad)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (uiState.pideMontoLote) {
            CampoTaurus(
                valor = form.montoTotalLote,
                onValorChange = { onFormularioCambiado(form.copy(montoTotalLote = it)) },
                rotulo = "Precio del lote completo",
                numerico = true,
                soporte = "Se reparte entre los animales segun su peso"
            )
        }
        if (uiState.pidePrecioPorKilo) {
            CampoTaurus(
                valor = form.precioPorKilo,
                onValorChange = { onFormularioCambiado(form.copy(precioPorKilo = it)) },
                rotulo = "Precio por kilo",
                numerico = true,
                soporte = "El precio de cada animal sale de su peso"
            )
        }

        CampoTaurus(
            valor = form.pesoMetaKg,
            onValorChange = { onFormularioCambiado(form.copy(pesoMetaKg = it)) },
            rotulo = "Peso meta (kg)",
            numerico = true,
            soporte = "Con el que se decide vender. Se puede ajustar por animal despues"
        )
        CampoTaurus(
            valor = form.edadEstimadaMeses,
            onValorChange = { onFormularioCambiado(form.copy(edadEstimadaMeses = it)) },
            rotulo = "Edad estimada al ingreso (meses)",
            numerico = true
        )
        CampoTaurus(
            valor = form.observaciones,
            onValorChange = { onFormularioCambiado(form.copy(observaciones = it)) },
            rotulo = "Observaciones"
        )

        ContadorAnimales(
            cantidad = form.cantidadAnimales,
            onCambio = onCantidadCambiada
        )
    }
}

/**
 * "¿Cuantos animales?" con el numero en grande y botones de menos y mas.
 *
 * Nada de teclado: el numero se ajusta con el pulgar, que es lo que se puede
 * hacer de pie en el corral con guantes. Los botones son cuadrados de 64dp
 * para que no haya que apuntar.
 */
@Composable
private fun ContadorAnimales(
    cantidad: Int,
    onCambio: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ColoresOperativos.lienzoApoyo,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(Dimensiones.espacioMD),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
        ) {
            Text(
                text = "¿CUANTOS ANIMALES?",
                style = MaterialTheme.typography.labelSmall,
                color = ColoresOperativos.tinta
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BotonContador(texto = "−", onClick = { onCambio(-1) })
                Text(
                    text = cantidad.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ColoresOperativos.tinta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                BotonContador(texto = "+", onClick = { onCambio(+1) })
            }
            Text(
                text = "Se crean $cantidad fichas numeradas. Los pesos y precios " +
                    "se llenan en el paso siguiente.",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta
            )
        }
    }
}

@Composable
private fun BotonContador(texto: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.size(Dimensiones.botonAltoDestacado)
    ) {
        Text(text = texto, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EtiquetaGrupo(texto: String) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = ColoresOperativos.tinta,
        modifier = Modifier.padding(top = Dimensiones.espacioXS)
    )
}
