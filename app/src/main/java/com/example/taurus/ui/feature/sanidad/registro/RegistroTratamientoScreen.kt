package com.example.taurus.ui.feature.sanidad.registro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.taurus.domain.model.ViaAplicacion
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta

/**
 * Registro de un tratamiento sanitario.
 *
 * El recuadro ambar del final es la pieza importante: dice en texto claro
 * hasta cuando no se podra vender ese animal. Es la consecuencia que el
 * tratamiento tiene sobre el negocio, y hay que verla **antes** de guardar, no
 * descubrirla al intentar venderlo.
 */
@Composable
fun RegistroTratamientoScreen(
    uiState: RegistroTratamientoUiState,
    onAnimalSeleccionado: (String) -> Unit,
    onEnfermedadCambiada: (String) -> Unit,
    onMotivoCambiado: (String) -> Unit,
    onSintomasCambiados: (String) -> Unit,
    onProductoCambiado: (Int, ProductoAplicado) -> Unit,
    onAgregarProducto: () -> Unit,
    onQuitarProducto: (Int) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    PantallaFormulario(
        textoAccion = if (uiState.guardando) "Guardando..." else "Guardar tratamiento",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        SelectorTaurus(
            rotulo = "Animal",
            opciones = uiState.animales,
            seleccionada = uiState.animalSeleccionado,
            onSeleccion = { onAnimalSeleccionado(it.id) },
            textoDe = { "${it.etiquetaVisible} · ${it.codigoInterno}" }
        )

        SelectorTaurus(
            rotulo = "Enfermedad",
            opciones = uiState.enfermedades,
            seleccionada = uiState.enfermedades.firstOrNull { it.id == uiState.idEnfermedad },
            onSeleccion = { onEnfermedadCambiada(it.id) },
            textoDe = { it.nombre },
            marcador = "Sin diagnostico"
        )

        CampoTaurus(
            valor = uiState.motivo,
            onValorChange = onMotivoCambiado,
            rotulo = "Motivo",
            marcador = "Desparasitacion"
        )
        CampoTaurus(
            valor = uiState.sintomas,
            onValorChange = onSintomasCambiados,
            rotulo = "Sintomas",
            marcador = "Tos, decaimiento"
        )

        Text(
            text = "PRODUCTOS APLICADOS",
            style = MaterialTheme.typography.labelSmall,
            color = ColoresOperativos.tinta,
            modifier = Modifier.padding(top = Dimensiones.espacioSM)
        )

        uiState.productos.forEachIndexed { indice, producto ->
            TarjetaProducto(
                producto = producto,
                insumos = uiState.insumosSanitarios.map { it.insumo.id to it.nombre },
                unidad = uiState.insumoDe(producto.idInsumo)?.unidadMedida.orEmpty(),
                sePuedeQuitar = uiState.productos.size > 1,
                onCambio = { onProductoCambiado(indice, it) },
                onQuitar = { onQuitarProducto(indice) }
            )
        }

        OutlinedButton(onClick = onAgregarProducto, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar otro producto")
        }

        uiState.finRetiroPrevisto?.let { fin ->
            AvisoRetiro(fecha = fin.toString())
        }
    }
}

@Composable
private fun TarjetaProducto(
    producto: ProductoAplicado,
    insumos: List<Pair<String, String>>,
    unidad: String,
    sePuedeQuitar: Boolean,
    onCambio: (ProductoAplicado) -> Unit,
    onQuitar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.rellenoTarjeta),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        SelectorTaurus(
            rotulo = "Producto",
            opciones = insumos,
            seleccionada = insumos.firstOrNull { it.first == producto.idInsumo },
            onSeleccion = { onCambio(producto.copy(idInsumo = it.first)) },
            textoDe = { it.second }
        )
        CampoTaurus(
            valor = producto.cantidadUsada,
            onValorChange = { onCambio(producto.copy(cantidadUsada = it)) },
            rotulo = "Cantidad usada" + if (unidad.isNotBlank()) " ($unidad)" else "",
            numerico = true,
            soporte = "Se descuenta del inventario"
        )
        CampoTaurus(
            valor = producto.dosis,
            onValorChange = { onCambio(producto.copy(dosis = it)) },
            rotulo = "Dosis",
            numerico = true
        )
        SelectorTaurus(
            rotulo = "Via de aplicacion",
            opciones = ViaAplicacion.entries.toList(),
            seleccionada = producto.via,
            onSeleccion = { onCambio(producto.copy(via = it)) },
            textoDe = { it.etiqueta }
        )
        if (sePuedeQuitar) {
            TextButton(onClick = onQuitar) {
                Text("Quitar producto", color = ColoresOperativos.peligro)
            }
        }
    }
}

/**
 * El periodo de retiro, dicho en texto claro y en ambar.
 *
 * No es decoracion: es la unica consecuencia del tratamiento que afecta al
 * dinero, y quien aplica el producto tiene que saberla en ese momento.
 */
@Composable
private fun AvisoRetiro(fecha: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColoresOperativos.advertenciaContenedor, FormaTarjeta)
            .padding(Dimensiones.espacioSM)
    ) {
        Text(
            text = "Este animal no podra venderse hasta el $fecha",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = ColoresOperativos.tinta
        )
    }
}
