package com.example.taurus.ui.feature.ventas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.FilaSeleccionable
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.SelectorTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.LocalUnidadPeso

/**
 * Registro de una venta.
 *
 * La franja de resumen va arriba y fija: "3 animales · 1.267 kg · $2.662" es la
 * cifra que se revisa contra lo que dice el comprador antes de cerrar.
 *
 * Los animales en periodo de retiro aparecen atenuados y con etiqueta ambar, y
 * no se pueden marcar: su carne no puede ir a faena todavia. Mostrarlos en vez
 * de ocultarlos es deliberado -- quien busca un animal concreto necesita ver
 * por que no puede venderlo.
 */
@Composable
fun NuevaVentaScreen(
    uiState: NuevaVentaUiState,
    onClienteCambiado: (String) -> Unit,
    onModalidadCambiada: (ModalidadPrecio) -> Unit,
    onPrecioKiloCambiado: (String) -> Unit,
    onMontoLoteCambiado: (String) -> Unit,
    onMetodoPesoCambiado: (MetodoPeso) -> Unit,
    onObservacionesCambiadas: (String) -> Unit,
    onMarcar: (String, Boolean) -> Unit,
    onPesoCambiado: (String, String) -> Unit,
    onPrecioAnimalCambiado: (String, String) -> Unit,
    onGuardar: () -> Unit,
    onNuevoCliente: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Kilogramos o arrobas, segun configuracion. Los pesos llegan siempre
    // en kilogramos y se escriben en la unidad que eligio la finca.
    val unidad = LocalUnidadPeso.current
    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        Text(
            text = uiState.resumen,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ColoresOperativos.tinta,
            modifier = Modifier
                .fillMaxWidth()
                .background(ColoresOperativos.lienzoApoyo)
                .padding(Dimensiones.margen)
        )

        if (uiState.candidatos.isEmpty()) {
            PantallaVacia(
                titulo = "Sin animales en el hato",
                descripcion = "No hay animales que vender todavía."
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Dimensiones.margen),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            item {
                SelectorTaurus(
                    rotulo = "Cliente",
                    opciones = uiState.clientes,
                    seleccionada = uiState.clientes.firstOrNull { it.id == uiState.idCliente },
                    onSeleccion = { onClienteCambiado(it.id) },
                    textoDe = { it.nombre },
                    marcador = if (uiState.hayClientes) "Sin seleccionar" else "No hay clientes"
                )
            }
            if (!uiState.hayClientes) {
                item {
                    OutlinedButton(onClick = onNuevoCliente, modifier = Modifier.fillMaxWidth()) {
                        Text("Agregar un cliente")
                    }
                }
            }

            item {
                Text(
                    text = "COMO SE ACORDO EL PRECIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColoresOperativos.tinta,
                    modifier = Modifier.padding(top = Dimensiones.espacioXS)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                    ModalidadPrecio.entries.forEach { modalidad ->
                        ChipFiltro(
                            texto = modalidad.etiqueta,
                            seleccionado = uiState.modalidadPrecio == modalidad,
                            onClick = { onModalidadCambiada(modalidad) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (uiState.pidePrecioKg) {
                item {
                    CampoTaurus(
                        valor = uiState.precioPorKilo,
                        onValorChange = onPrecioKiloCambiado,
                        rotulo = "Precio por kilo",
                        numerico = true
                    )
                }
            }
            if (uiState.pidePrecioPorAnimal) {
                item {
                    Text(
                        text = "El precio de cada animal se teclea en su fila, " +
                            "más abajo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColoresOperativos.tinta
                    )
                }
            }
            if (uiState.pideMontoLote) {
                item {
                    CampoTaurus(
                        valor = uiState.montoLote,
                        onValorChange = onMontoLoteCambiado,
                        rotulo = "Monto total del grupo",
                        numerico = true,
                        soporte = "Se reparte entre los animales segun su peso"
                    )
                }
            }

            item {
                Text(
                    text = "ANIMALES",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColoresOperativos.tinta,
                    modifier = Modifier.padding(top = Dimensiones.espacioSM)
                )
            }

            item {
                // Al final y no arriba: se llena cuando el trato ya esta
                // cerrado, no mientras se eligen los animales.
                SelectorTaurus(
                    rotulo = "Cómo se pesó",
                    opciones = uiState.metodosPeso,
                    seleccionada = uiState.metodoPeso,
                    onSeleccion = onMetodoPesoCambiado,
                    textoDe = { it.etiqueta },
                    marcador = "No se declaró"
                )
            }
            item {
                CampoTaurus(
                    valor = uiState.observaciones,
                    onValorChange = onObservacionesCambiadas,
                    rotulo = "Observaciones",
                    marcador = "El comprador pesó en su báscula",
                    soporte = "Cómo se cerró el trato: quién pesó, qué se regateó"
                )
            }

            items(uiState.candidatos, key = { it.animal.id }) { item ->
                val bloqueado = uiState.bloqueado(item)
                val marcado = item.animal.id in uiState.seleccionados

                Column {
                    FilaSeleccionable(
                        titulo = item.animal.etiquetaVisible,
                        marcada = marcado,
                        onMarcarChange = { if (!bloqueado) onMarcar(item.animal.id, it) },
                        detalle = item.nombrePotrero,
                        valor = item.pesoActualKg.takeIf { it > 0 }?.let { unidad.formatear(it) },
                        bloqueado = bloqueado,
                        etiqueta = if (bloqueado) "En retiro" else null,
                        nivelEtiqueta = NivelEstado.ADVERTENCIA
                    )
                    // El peso FACTURADO, que es donde cae el regateo: el
                    // comprador pide que un toro de 250 se le deje en 200.
                    // Arranca del ultimo pesaje para que, cuando no se regatea,
                    // solo haya que confirmarlo.
                    if (marcado && !bloqueado) {
                        CampoTaurus(
                            valor = uiState.pesoDe(item.animal.id),
                            onValorChange = { onPesoCambiado(item.animal.id, it) },
                            rotulo = uiState.unidad.rotuloCon("Peso facturado"),
                            marcador = item.pesoActualKg.takeIf { it > 0 }
                                ?.let { uiState.unidad.aTexto(it) } ?: "0",
                            numerico = true,
                            soporte = "Los kilos que se cobran. Bájalo si se regateó",
                            modifier = Modifier.padding(start = Dimensiones.espacioLG)
                        )
                        // Por animal el precio se cierra uno por uno, asi que
                        // va aqui y no arriba: en el mismo grupo cada cabeza se
                        // negocia aparte.
                        if (uiState.pidePrecioPorAnimal) {
                            CampoTaurus(
                                valor = uiState.precioDe(item.animal.id),
                                onValorChange = { onPrecioAnimalCambiado(item.animal.id, it) },
                                rotulo = "Precio de este animal",
                                numerico = true,
                                modifier = Modifier.padding(start = Dimensiones.espacioLG)
                            )
                        }
                    }
                }
            }
        }

        BotonTactico(
            texto = if (uiState.guardando) "Guardando..." else "Registrar venta",
            onClick = onGuardar,
            habilitado = uiState.puedeGuardar,
            destacado = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensiones.margen)
        )
    }
}
