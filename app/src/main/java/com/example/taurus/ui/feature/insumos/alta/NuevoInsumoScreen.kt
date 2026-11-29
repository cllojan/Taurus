package com.example.taurus.ui.feature.insumos.alta

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.components.SelectorTaurus

/** Alta de insumo de almacén. */
@Composable
fun NuevoInsumoScreen(
    uiState: NuevoInsumoUiState,
    onFormularioCambiado: (FormularioInsumo) -> Unit,
    onGuardar: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    val datos = uiState.formulario

    PantallaFormulario(
        textoAccion = "Agregar insumo",
        onAccion = onGuardar,
        habilitado = uiState.puedeGuardar,
        modifier = modifier
    ) {
        CampoTaurus(
            valor = datos.nombre,
            onValorChange = { onFormularioCambiado(datos.copy(nombre = it)) },
            rotulo = "Nombre *",
            marcador = "Ivermectina 1%"
        )

        SelectorTaurus(
            rotulo = "Tipo",
            opciones = uiState.tipos,
            seleccionada = uiState.tipos.firstOrNull { it.id == datos.idTipoInsumo },
            onSeleccion = { onFormularioCambiado(datos.copy(idTipoInsumo = it.id)) },
            textoDe = { tipo -> tipo.nombre + (tipo.categoria?.let { " · " + it } ?: "") },
            marcador = "Sin clasificar"
        )

        CampoTaurus(
            valor = datos.unidadMedida,
            onValorChange = { onFormularioCambiado(datos.copy(unidadMedida = it)) },
            rotulo = "Unidad de medida *",
            marcador = "ml, kg, dosis"
        )

        CampoTaurus(
            valor = datos.principioActivo,
            onValorChange = { onFormularioCambiado(datos.copy(principioActivo = it)) },
            rotulo = "Principio activo",
            marcador = "Ivermectina"
        )

        CampoTaurus(
            valor = datos.stockMinimo,
            onValorChange = { onFormularioCambiado(datos.copy(stockMinimo = it)) },
            rotulo = "Stock mínimo",
            marcador = "0",
            numerico = true,
            soporte = "Por debajo de esta cifra el insumo se marca en rojo"
        )

        CampoTaurus(
            valor = datos.diasRetiro,
            onValorChange = { onFormularioCambiado(datos.copy(diasRetiro = it)) },
            rotulo = "Días de retiro en carne",
            marcador = "0",
            numerico = true,
            soporte = "Define hasta cuándo no puede venderse un animal tratado"
        )

        CampoTaurus(
            valor = datos.existenciaInicial,
            onValorChange = { onFormularioCambiado(datos.copy(existenciaInicial = it)) },
            rotulo = "Existencia actual en bodega",
            marcador = "0",
            numerico = true,
            soporte = "Entra como una compra, para que el stock tenga respaldo"
        )

        CampoTaurus(
            valor = datos.costoUnitario,
            onValorChange = { onFormularioCambiado(datos.copy(costoUnitario = it)) },
            rotulo = "Costo por unidad",
            marcador = "0",
            numerico = true
        )
    }
}
