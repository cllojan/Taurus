package com.example.taurus.ui.feature.rentabilidad

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.taurus.core.util.moneda
import com.example.taurus.domain.model.ConsumoInsumo
import com.example.taurus.domain.model.RentabilidadAnimal
import com.example.taurus.ui.components.ConmutadorSegmentado
import com.example.taurus.ui.theme.TipografiaTaurus
import com.example.taurus.ui.components.TarjetaMontada
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.FranjaCondicion
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaVacia
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.LocalUnidadPeso
import java.time.format.DateTimeFormatter

/**
 * Costos y rentabilidad: en que se fue la plata y que dejo.
 *
 * Tres vistas sobre lo mismo. **En pie** contesta la pregunta de todos los
 * dias: cuanto llevo puesto en este toro y a que precio lo tengo que vender
 * para no perder, que es el numero que hace falta justo antes de negociar.
 * **Vendidos** dice si el engorde dio plata de verdad, con los gastos generales
 * y las bajas restados aparte, porque esos no son de ningun animal. **Bodega**
 * dice en cual de las dos fincas se esta yendo el gasto corriente.
 */
@Composable
fun RentabilidadScreen(
    uiState: RentabilidadUiState,
    onVistaCambiada: (VistaDinero) -> Unit,
    onAnimalSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        Column(
            modifier = Modifier.padding(
                start = Dimensiones.margen,
                end = Dimensiones.margen,
                bottom = Dimensiones.espacioLG
            ),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioLG)
        ) {
            Encabezado(uiState)

            if (uiState.datoIncompleto) {
                FranjaDatoIncompleto(uiState.hato.insumosSinPrecio)
            }

            // Tres vistas de las que siempre hay una activa: es un conmutador,
            // no un filtro. Con chips el usuario puede dejarlas todas apagadas
            // y entonces la pantalla no sabe que enseñar.
            ConmutadorSegmentado(
                opciones = VistaDinero.entries.toList(),
                seleccionada = uiState.vista,
                onSeleccionar = onVistaCambiada,
                etiquetaDe = { it.etiqueta }
            )
        }

        if (uiState.vista == VistaDinero.BODEGA) {
            ListaBodega(uiState.consumo, Modifier.weight(1f))
        } else {
            ListaAnimales(uiState, onAnimalSeleccionado, Modifier.weight(1f))
        }
    }
}

/**
 * Aviso de que el costo sale por lo bajo.
 *
 * Un insumo que se aplico pero nunca se compro con precio entra como cero, asi
 * que el margen sale mejor de lo que es. Decirlo es mas importante que la cifra
 * misma: un margen optimista por falta de datos lleva a vender barato creyendo
 * que se gano.
 */
@Composable
private fun FranjaDatoIncompleto(insumosSinPrecio: Int) {
    FranjaCondicion(
        texto = "El costo sale por lo bajo",
        nivel = NivelEstado.ADVERTENCIA,
        detalle = if (insumosSinPrecio == 1) {
            "1 producto usado no tiene precio registrado"
        } else {
            "$insumosSinPrecio productos usados no tienen precio registrado"
        }
    )
}

@Composable
private fun Encabezado(uiState: RentabilidadUiState) {
    val hato = uiState.hato

    TarjetaMontada {
        when (uiState.vista) {
            VistaDinero.EN_PIE -> {
                Cifra(
                    rotulo = "Invertido en el potrero",
                    valor = hato.invertidoEnPie.moneda()
                )
                val estimado = hato.enPie.sumOf { it.valorEstimado ?: 0.0 }
                if (estimado > 0.0) {
                    FilaDato("Valor estimado hoy", estimado.moneda())
                    FilaDato("Margen si se vendiera", (estimado - hato.invertidoEnPie).moneda())
                }
                hato.precioReferenciaKg?.let {
                    FilaDato("Precio de referencia", "${it.moneda()} / kg")
                }
            }

            VistaDinero.VENDIDOS -> {
                Cifra(
                    rotulo = "Margen de lo vendido",
                    valor = hato.margenRealizado.moneda(),
                    color = colorDe(hato.margenRealizado)
                )
                FilaDato("Ingreso por ventas", hato.ingresoRealizado.moneda())
                FilaDato("Costo de lo vendido", hato.costoDeLoVendido.moneda())
                if (hato.gastosGenerales > 0.0) {
                    FilaDato("Gastos generales", "- ${hato.gastosGenerales.moneda()}")
                }
                if (hato.perdidaPorBajas > 0.0) {
                    FilaDato("Perdido en bajas", "- ${hato.perdidaPorBajas.moneda()}")
                }
                // La cifra de arriba dice si los animales dan plata; esta, si la
                // ganadería da plata. No son lo mismo y se confunden solas.
                Text(
                    text = "Margen de la operación: ${hato.margenDeLaOperacion.moneda()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorDe(hato.margenDeLaOperacion),
                    modifier = Modifier.padding(top = Dimensiones.espacioXS)
                )
            }

            VistaDinero.BODEGA -> {
                Cifra(
                    rotulo = "Consumo de bodega",
                    valor = uiState.costoDeBodega.moneda()
                )
                Text(
                    text = "Medicina, sal, balanceado y melaza que salieron de bodega.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tintaSuave
                )
            }
        }
    }
}

/**
 * La cifra protagonista de la vista, con su rotulo debajo.
 *
 * El rotulo va **debajo** y en tinta suave. Antes iba encima y en mayuscula
 * sostenida, asi que lo primero que leia el ojo era "INVERTIDO EN EL POTRERO" y
 * no la cantidad. El principio del sistema es el contrario: el dato manda.
 */
@Composable
private fun Cifra(rotulo: String, valor: String, color: Color = ColoresOperativos.tinta) {
    Text(text = valor, style = TipografiaTaurus.cifra, color = color)
    Text(
        text = rotulo,
        style = TipografiaTaurus.rotuloDato,
        color = ColoresOperativos.tintaSuave
    )
}

@Composable
private fun ListaAnimales(
    uiState: RentabilidadUiState,
    onAnimalSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val animales = uiState.animales
    if (animales.isEmpty()) {
        PantallaVacia(
            titulo = if (uiState.vista == VistaDinero.EN_PIE) {
                "Sin animales en el potrero"
            } else {
                "Todavía no se ha vendido nada"
            },
            descripcion = if (uiState.vista == VistaDinero.EN_PIE) {
                "Registra una compra y aquí se ve cuánto llevas invertido en cada animal."
            } else {
                "Al registrar la primera venta se puede calcular el margen real " +
                    "y el precio de referencia por kilo."
            },
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Dimensiones.margen),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        items(animales, key = { it.animal.id }) { fila ->
            FilaRentabilidad(fila = fila, onClick = { onAnimalSeleccionado(fila.animal.id) })
        }
    }
}

@Composable
private fun FilaRentabilidad(fila: RentabilidadAnimal, onClick: () -> Unit) {
    val unidad = LocalUnidadPeso.current
    val formato = DateTimeFormatter.ofPattern("d MMM yyyy")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .background(ColoresOperativos.lienzoApoyo)
            .clickable(onClick = onClick)
            .padding(Dimensiones.rellenoTarjeta),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioSM)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fila.animal.etiquetaVisible,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ColoresOperativos.tinta
            )
            Text(
                text = buildString {
                    if (fila.pesoKg > 0.0) append(unidad.formatear(fila.pesoKg))
                    if (fila.vendido) {
                        if (isNotEmpty()) append(" · ")
                        append("vendido ${fila.fechaVenta?.format(formato)}")
                    }
                    if (fila.dias > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("${fila.dias} días")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            if (fila.vendido) {
                val margen = fila.margen ?: 0.0
                Text(
                    text = margen.moneda(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorDe(margen),
                    textAlign = TextAlign.End
                )
                Text(
                    text = "costó ${fila.costoTotal.moneda()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tinta
                )
            } else {
                Text(
                    text = fila.costoTotal.moneda(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColoresOperativos.tinta,
                    textAlign = TextAlign.End
                )
                // El numero que se necesita con el comerciante delante.
                Text(
                    text = fila.precioMinimoKg
                        ?.let { "mín ${it.moneda()} / kg" }
                        ?: "sin costo registrado",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tinta
                )
            }
        }
    }
}

@Composable
private fun ListaBodega(consumo: List<ConsumoInsumo>, modifier: Modifier = Modifier) {
    if (consumo.isEmpty()) {
        PantallaVacia(
            titulo = "Sin salidas de bodega",
            descripcion = "Al curar un animal o entregar alimento se descuenta del " +
                "inventario, y aquí se ve cuánto costó.",
            modifier = modifier
        )
        return
    }

    val formatoMes = DateTimeFormatter.ofPattern("MMMM yyyy")

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Dimensiones.margen),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        items(consumo, key = { "${it.idFinca}-${it.idInsumo}-${it.mes}" }) { linea ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FormaTarjeta)
                    .background(ColoresOperativos.lienzoApoyo)
                    .padding(Dimensiones.rellenoTarjeta)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = linea.nombreInsumo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColoresOperativos.tinta
                    )
                    Text(
                        text = linea.costo.moneda(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColoresOperativos.tinta
                    )
                }
                Text(
                    text = "${linea.nombreFinca} · ${linea.mes.format(formatoMes)} · " +
                        "${linea.cantidad} ${linea.unidad}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tinta
                )
            }
        }
    }
}

/** Verde si deja plata, rojo si la pierde. Es lo primero que se mira. */
@Composable
@ReadOnlyComposable
private fun colorDe(monto: Double): Color =
    if (monto < 0.0) ColoresOperativos.peligro else ColoresOperativos.ok
