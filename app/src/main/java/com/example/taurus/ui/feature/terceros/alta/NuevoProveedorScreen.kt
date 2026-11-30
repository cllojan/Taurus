package com.example.taurus.ui.feature.terceros.alta

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.PantallaFormulario

/**
 * Alta de proveedor.
 *
 * Solo el nombre es obligatorio: en el campo se registra al ganadero al que se
 * le compro y el resto se completa despues, si alguna vez hace falta. Pedir el
 * RUC para poder guardar seria la forma mas rapida de que nadie registre la
 * compra.
 */
@Composable
fun NuevoProveedorScreen(
    uiState: NuevoProveedorUiState,
    onFormularioCambiado: (FormularioTercero) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier,
    /** "proveedor" o "cliente": la forma es la misma, el rotulo cambia. */
    tercero: String = "proveedor",
    marcadorNombre: String = "Ganadero Jose Loor",
    marcadorTipo: String = "ganadero, casa comercial..."
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    val formulario = uiState.formulario

    PantallaFormulario(
        textoAccion = "Guardar $tercero",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        CampoTaurus(
            valor = formulario.nombre,
            onValorChange = { onFormularioCambiado(formulario.copy(nombre = it)) },
            rotulo = "Nombre",
            marcador = marcadorNombre,
            soporte = "Lo unico obligatorio"
        )
        CampoTaurus(
            valor = formulario.tipo,
            onValorChange = { onFormularioCambiado(formulario.copy(tipo = it)) },
            rotulo = "Tipo",
            marcador = marcadorTipo
        )
        CampoTaurus(
            valor = formulario.telefono,
            onValorChange = { onFormularioCambiado(formulario.copy(telefono = it)) },
            rotulo = "Telefono",
            numerico = true
        )
        CampoTaurus(
            valor = formulario.ruc,
            onValorChange = { onFormularioCambiado(formulario.copy(ruc = it)) },
            rotulo = "RUC",
            numerico = true
        )
        CampoTaurus(
            valor = formulario.ubicacion,
            onValorChange = { onFormularioCambiado(formulario.copy(ubicacion = it)) },
            rotulo = "Ubicacion"
        )
    }
}
