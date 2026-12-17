package com.example.taurus.ui.feature.animales.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.taurus.core.util.formatoCorto
import com.example.taurus.core.util.formatoCortoOGuion
import com.example.taurus.core.util.moneda
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.usecase.animal.DetalleAnimal
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.Dato
import com.example.taurus.ui.components.EstiloBoton
import com.example.taurus.ui.components.FranjaCondicion
import com.example.taurus.ui.components.HitoAnimal
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.LineaDeTiempo
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.components.PestanasTaurus
import com.example.taurus.ui.components.RejillaCampos
import com.example.taurus.ui.components.TarjetaTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.theme.TipografiaTaurus

/** Las secciones de la ficha. Se ven todas; se lee una. */
private enum class SeccionFicha(val etiqueta: String) {
    RESUMEN("Resumen"),
    PESAJES("Pesajes"),
    SANIDAD("Sanidad"),
    MOVIMIENTOS("Movimientos"),
    PLATA("Plata")
}

/**
 * Ficha del animal.
 *
 * Antes era una sola columna con mas de treinta pares de etiqueta y valor, uno
 * detras de otro: el peso actual estaba a dos pantallas de desplazamiento del
 * nombre, y el historial de potreros salia con el mismo peso visual que la
 * ganancia diaria. Con un animal delante eso no se consulta, se abandona.
 *
 * Ahora sigue el patron de ficha del sistema de diseño:
 *
 *  - **El peso arriba a la derecha**, en verde y grande. Es lo que se viene a
 *    ver.
 *  - **Tres cifras de seguimiento** en fila: ganancia, dias en el hato,
 *    potrero.
 *  - **La informacion basica en rejilla de dos columnas**, que es media docena
 *    de datos que se miran juntos.
 *  - **El historial en pestañas**, y la primera es una linea de tiempo. La
 *    pregunta que se hace en el potrero no es "cuanto pesa" -- eso esta arriba
 *    -- sino "que le viene pasando".
 */
@Composable
fun DetalleAnimalScreen(
    uiState: DetalleAnimalUiState,
    onEditar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unidad = LocalUnidadPeso.current

    when {
        uiState.cargando -> IndicadorCarga(modifier)
        uiState.noEncontrado -> PantallaVacia(
            titulo = "Animal no encontrado",
            descripcion = "Pudo haberse eliminado desde otra pantalla.",
            modifier = modifier,
            icono = IconosTaurus.animales
        )
        uiState.detalle == null -> PantallaVacia(
            titulo = "No se pudo cargar",
            descripcion = uiState.error,
            modifier = modifier,
            icono = IconosTaurus.problema
        )
        else -> {
            val detalle = uiState.detalle
            val metricas = detalle.metricas
            val animal = metricas.animal
            val enRetiro = detalle.tratamientosEnRetiro()

            var seccion by remember { mutableStateOf(SeccionFicha.RESUMEN) }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Dimensiones.margen,
                    end = Dimensiones.margen,
                    top = Dimensiones.espacioLG,
                    bottom = Dimensiones.zonaPulgar
                ),
                verticalArrangement = Arrangement.spacedBy(Dimensiones.entreSecciones)
            ) {
                // Identificacion y peso: nombre a la izquierda, lo que pesa a
                // la derecha. Las dos cosas que se buscan al abrir la ficha.
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = animal.etiquetaVisible,
                                style = MaterialTheme.typography.headlineLarge,
                                color = ColoresOperativos.tinta
                            )
                            Text(
                                text = animal.codigoInterno,
                                style = MaterialTheme.typography.bodySmall,
                                color = ColoresOperativos.tintaSuave
                            )
                        }
                        Text(
                            text = unidad.formatear(metricas.pesoActualKg),
                            style = MaterialTheme.typography.headlineLarge,
                            color = ColoresOperativos.ok
                        )
                    }
                }

                // Lo primero que condiciona la venta, antes que cualquier
                // cifra: si el animal puede ir a faena.
                if (enRetiro.isNotEmpty()) {
                    item {
                        FranjaCondicion(
                            texto = "En periodo de retiro",
                            nivel = NivelEstado.ADVERTENCIA,
                            detalle = "No puede destinarse a consumo hasta el " +
                                enRetiro.mapNotNull { it.fechaFinRetiroCarne }
                                    .max()
                                    .formatoCorto()
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                        TarjetaCifra(
                            valor = unidad.formatearPorDia(metricas.gdpKgDia),
                            rotulo = "Ganancia",
                            destacado = true,
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaCifra(
                            valor = "${metricas.diasEnFinca} días",
                            rotulo = "En el hato",
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaCifra(
                            valor = metricas.nombrePotrero,
                            rotulo = "Potrero",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
                    ) {
                        Text(
                            text = "Información básica",
                            style = MaterialTheme.typography.titleLarge,
                            color = ColoresOperativos.tinta
                        )
                        RejillaCampos(
                            datos = listOf(
                                Dato("Raza", metricas.nombreRaza),
                                Dato("Sexo", animal.sexo.etiqueta),
                                Dato("Ingreso", animal.fechaIngreso.formatoCorto()),
                                Dato("Origen", animal.origen?.etiqueta ?: "—"),
                                Dato("Arete", animal.arete ?: "—"),
                                Dato("Estado", animal.estado.etiqueta),
                                Dato(
                                    "Edad",
                                    animal.edadMeses()?.let { "$it meses" } ?: "—"
                                ),
                                Dato(
                                    "Peso al ingreso",
                                    animal.pesoIngreso?.let { unidad.formatear(it) } ?: "—"
                                )
                            )
                        )
                    }
                }

                item {
                    PestanasTaurus(
                        opciones = SeccionFicha.entries.toList(),
                        seleccionada = seccion,
                        onSeleccionar = { seccion = it },
                        etiquetaDe = { it.etiqueta }
                    )
                }

                item {
                    when (seccion) {
                        SeccionFicha.RESUMEN -> SeccionResumen(detalle, unidad)
                        SeccionFicha.PESAJES -> SeccionPesajes(detalle, unidad)
                        SeccionFicha.SANIDAD -> SeccionSanidad(detalle)
                        SeccionFicha.MOVIMIENTOS -> SeccionMovimientos(detalle)
                        SeccionFicha.PLATA -> SeccionPlata(uiState, unidad)
                    }
                }

                // Al pie y no arriba: la ficha se abre para consultar, y editar
                // es la excepcion. Es la via para completar el arete o el
                // precio que la captura rapida del lote dejo en blanco.
                item {
                    BotonTactico(
                        texto = "Editar ficha",
                        onClick = onEditar,
                        estilo = EstiloBoton.SECUNDARIO,
                        icono = IconosTaurus.editar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Una de las tres cifras de seguimiento.
 *
 * @param destacado la ganancia diaria va en verde: es la unica de las tres que
 *   dice si el animal esta rindiendo o no.
 */
@Composable
private fun TarjetaCifra(
    valor: String,
    rotulo: String,
    modifier: Modifier = Modifier,
    destacado: Boolean = false
) {
    TarjetaTaurus(relleno = Dimensiones.espacioMD, modifier = modifier) {
        Text(
            text = valor,
            style = TipografiaTaurus.valorDato,
            color = if (destacado) ColoresOperativos.ok else ColoresOperativos.tinta
        )
        Text(
            text = rotulo,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave
        )
    }
}

/**
 * Linea de tiempo: todo lo que le paso, de lo mas nuevo a lo mas viejo.
 *
 * Mezcla pesajes, tratamientos, movimientos de potrero y el ingreso al hato en
 * una sola lista ordenada. Esa mezcla es el punto: en la vida del animal esas
 * cosas pasaron entreveradas, y verlas separadas en cuatro listas obliga a
 * reconstruir el orden en la cabeza.
 */
@Composable
private fun SeccionResumen(detalle: DetalleAnimal, unidad: UnidadPeso) {
    val hitos = remember(detalle) { hitosDe(detalle, unidad) }

    if (hitos.isEmpty()) {
        TextoVacio("Todavía no hay nada registrado para este animal.")
    } else {
        LineaDeTiempo(hitos = hitos)
    }
}

private fun hitosDe(detalle: DetalleAnimal, unidad: UnidadPeso): List<HitoAnimal> {
    val animal = detalle.metricas.animal
    val hitos = mutableListOf<Triple<java.time.LocalDate, Int, HitoAnimal>>()

    // Pesajes, con la diferencia contra el anterior. El delta es lo que de
    // verdad se lee: "331 kg" solo dice algo al lado de "+33".
    val porFecha = detalle.pesajes.sortedBy { it.fecha }
    porFecha.forEachIndexed { indice, pesaje ->
        val previo = porFecha.getOrNull(indice - 1)
        val delta = previo?.let { pesaje.pesoKg - it.pesoKg }
        hitos += Triple(
            pesaje.fecha,
            0,
            HitoAnimal(
                titulo = "Pesaje · " + unidad.formatear(pesaje.pesoKg),
                fecha = pesaje.fecha.formatoCorto(),
                marca = delta?.let { signo(it, unidad) }
            )
        )
    }

    detalle.tratamientos.forEach { tratamiento ->
        val enRetiro = tratamiento.enPeriodoDeRetiro()
        hitos += Triple(
            tratamiento.fecha,
            1,
            HitoAnimal(
                titulo = "Tratamiento · " + (tratamiento.motivo ?: "sin motivo"),
                fecha = tratamiento.fecha.formatoCorto(),
                nivel = if (enRetiro) NivelEstado.ADVERTENCIA else NivelEstado.OK,
                marca = if (enRetiro) "En retiro" else tratamiento.estado.etiqueta
            )
        )
    }

    // La primera estancia no se lista como movimiento: es el ingreso, y ya va
    // con su propio hito al final de la linea.
    detalle.estancias.sortedBy { it.fechaEntrada }.drop(1).forEach { estancia ->
        hitos += Triple(
            estancia.fechaEntrada,
            2,
            HitoAnimal(
                titulo = "Cambio de potrero",
                fecha = estancia.fechaEntrada.formatoCorto(),
                marca = "Movimiento"
            )
        )
    }

    detalle.eventos.forEach { evento ->
        hitos += Triple(
            evento.fecha,
            3,
            HitoAnimal(
                titulo = evento.observaciones ?: "Evento de manejo",
                fecha = evento.fecha.formatoCorto(),
                marca = "Manejo"
            )
        )
    }

    hitos += Triple(
        animal.fechaIngreso,
        4,
        HitoAnimal(
            titulo = "Ingreso al hato" +
                (animal.pesoIngreso?.let { " · " + unidad.formatear(it) } ?: ""),
            fecha = animal.fechaIngreso.formatoCorto(),
            marca = animal.origen?.etiqueta ?: "Ingreso"
        )
    )

    // Lo mas nuevo primero. El segundo criterio desempata dos hitos del mismo
    // dia con un orden estable, para que la lista no baile entre recomposiciones.
    return hitos
        .sortedWith(compareByDescending<Triple<java.time.LocalDate, Int, HitoAnimal>> { it.first }
            .thenBy { it.second })
        .map { it.third }
}

/** "+33 kg" o "-4 kg": con el signo delante, que es lo que se mira. */
private fun signo(delta: Double, unidad: UnidadPeso): String =
    (if (delta >= 0) "+" else "") + unidad.formatear(delta)

@Composable
private fun SeccionPesajes(detalle: DetalleAnimal, unidad: UnidadPeso) {
    val metricas = detalle.metricas

    Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)) {
        RejillaCampos(
            datos = listOf(
                Dato("Peso actual", unidad.formatear(metricas.pesoActualKg)),
                Dato("Peso base", unidad.formatear(metricas.pesoBaseKg)),
                Dato("Ganancia total", unidad.formatear(metricas.gananciaTotalKg)),
                Dato("Último pesaje", metricas.fechaUltimoPesaje.formatoCortoOGuion())
            )
        )

        if (detalle.pesajes.isEmpty()) {
            TextoVacio("Aún no hay pesajes registrados.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                detalle.pesajes.forEach { pesaje ->
                    FilaHistorial(
                        titulo = unidad.formatear(pesaje.pesoKg),
                        detalle = pesaje.fecha.formatoCorto()
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionSanidad(detalle: DetalleAnimal) {
    if (detalle.tratamientos.isEmpty()) {
        TextoVacio("Sin tratamientos registrados.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
        detalle.tratamientos.forEach { tratamiento ->
            FilaHistorial(
                titulo = tratamiento.motivo ?: "Sin motivo",
                detalle = "${tratamiento.fecha.formatoCorto()} · " +
                    tratamiento.estado.etiqueta
            )
        }
    }
}

@Composable
private fun SeccionMovimientos(detalle: DetalleAnimal) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)) {
        // La etapa es la lectura gruesa -- cuanto estuvo en desarrollo y cuanto
        // en engorde -- y va antes que el detalle de potreros.
        Text(
            text = "Etapas",
            style = MaterialTheme.typography.titleLarge,
            color = ColoresOperativos.tinta
        )
        if (detalle.etapas.isEmpty()) {
            TextoVacio("Sin ubicación registrada.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                detalle.etapas.forEach { etapa ->
                    FilaHistorial(
                        titulo = buildString {
                            append(etapa.nombreFinca)
                            if (etapa.abierto) append(" · aquí ahora")
                        },
                        detalle = "${etapa.desde.formatoCorto()} · ${etapa.dias} días" +
                            if (etapa.rotaciones > 1) " · ${etapa.rotaciones} potreros" else ""
                    )
                }
            }
        }

        Text(
            text = "Potreros",
            style = MaterialTheme.typography.titleLarge,
            color = ColoresOperativos.tinta
        )
        if (detalle.estancias.isEmpty()) {
            TextoVacio("Sin estancias registradas.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                detalle.estancias.forEach { estancia ->
                    FilaHistorial(
                        titulo = "${estancia.diasDeEstancia()} días",
                        detalle = "${estancia.fechaEntrada.formatoCorto()} — " +
                            estancia.fechaSalida.formatoCortoOGuion()
                    )
                }
            }
        }
    }
}

/**
 * Lo que lleva costado el animal y a cuanto hay que venderlo.
 *
 * No esta en los diseños, que son de un modelo anterior sin costos. Se resuelve
 * con el mismo lenguaje: rejilla de dos columnas para los componentes del costo
 * y el numero que importa -- el precio minimo por kilo -- destacado aparte.
 */
@Composable
private fun SeccionPlata(uiState: DetalleAnimalUiState, unidad: UnidadPeso) {
    val rentabilidad = uiState.rentabilidad
    if (rentabilidad == null) {
        TextoVacio("Calculando lo que lleva costado…")
        return
    }

    val costo = rentabilidad.costo

    Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)) {
        RejillaCampos(
            datos = listOf(
                Dato("Costo de compra", costo.costoCompra.moneda()),
                Dato("Sanidad", costo.costoSanidad.moneda()),
                // Su parte del alimento echado en los potreros por los que
                // paso, repartido entre los que estaban ahi cada dia.
                Dato("Alimentación", costo.costoAlimentacion.moneda()),
                Dato("Costo total", costo.costoTotal.moneda())
            )
        )

        if (rentabilidad.vendido) {
            TarjetaTaurus {
                Text(
                    text = rentabilidad.margen?.moneda() ?: "—",
                    style = TipografiaTaurus.cifra,
                    color = if ((rentabilidad.margen ?: 0.0) < 0.0) {
                        ColoresOperativos.peligro
                    } else {
                        ColoresOperativos.ok
                    }
                )
                Text(
                    text = "Margen de la venta · " +
                        (rentabilidad.ingresoVenta?.moneda() ?: "—") + " cobrados",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tintaSuave
                )
            }
        } else {
            // El numero que hace falta con el comerciante delante.
            TarjetaTaurus {
                Text(
                    text = rentabilidad.precioMinimoKg?.moneda() ?: "—",
                    style = TipografiaTaurus.cifra,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = "Precio mínimo por " + unidad.abreviatura +
                        " para no perder plata",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tintaSuave
                )
            }
            Text(
                text = "Valor estimado hoy: " +
                    (rentabilidad.valorEstimado?.moneda() ?: "sin ventas para estimar"),
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave
            )
        }
    }
}

/** Fila de historial: el dato a la izquierda, cuando fue a la derecha. */
@Composable
private fun FilaHistorial(titulo: String, detalle: String) {
    TarjetaTaurus(relleno = Dimensiones.espacioLG) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                style = TipografiaTaurus.valorDato,
                color = ColoresOperativos.tinta
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tintaSuave
            )
        }
    }
}

@Composable
private fun TextoVacio(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = ColoresOperativos.tintaSuave
    )
}
