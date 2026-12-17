package com.example.taurus.ui.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.taurus.core.util.moneda
import com.example.taurus.domain.model.ResumenPotrero
import com.example.taurus.ui.components.AccesoBento
import com.example.taurus.ui.components.FranjaAlerta
import com.example.taurus.ui.components.FranjaCondicion
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.NivelEstado
import com.example.taurus.ui.components.RejillaBento
import com.example.taurus.ui.components.TarjetaMontada
import com.example.taurus.ui.components.TarjetaTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.LocalUnidadPeso
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Tablero de la explotacion. Solo renderiza [DashboardUiState]; no calcula nada.
 *
 * Es la pantalla que abre la app, y por eso es la que mas sigue al sistema de
 * diseño: cabecera verde con el saludo, **tarjeta montada** con el resumen del
 * hato, rejilla de accesos y franjas de alerta.
 *
 * Antes eran ocho tarjetas de cifra iguales en cuatro filas. Ocho numeros del
 * mismo tamaño no son una jerarquia: son una tabla, y obligan a leerlos todos
 * para encontrar el que importa. Ahora el conteo del hato manda, las dos cifras
 * de seguimiento van debajo en la misma tarjeta, y lo que condiciona el trabajo
 * del dia -- animales en retiro -- sale como franja pulsable.
 */
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier,
    accesos: List<AccesoBento> = emptyList(),
    onEnRetiro: (() -> Unit)? = null,
    onInsumosBajoMinimo: (() -> Unit)? = null
) {
    // Kilogramos o arrobas, segun configuracion. Los pesos llegan siempre
    // en kilogramos y se escriben en la unidad que eligio la finca.
    val unidad = LocalUnidadPeso.current

    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    val resumen = uiState.resumen

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimensiones.margen,
            end = Dimensiones.margen,
            bottom = Dimensiones.zonaPulgar
        ),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.entreSecciones)
    ) {
        // Tarjeta montada: se le sube 60dp a la cabecera verde y la tapa. Es el
        // unico sitio de la pantalla con sombra.
        item {
            TarjetaMontada {
                Text(
                    text = "Tu hato",
                    style = MaterialTheme.typography.titleLarge,
                    color = ColoresOperativos.tinta
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ColumnaCifra(
                        valor = resumen.totalAnimalesActivos.toString(),
                        rotulo = "En el hato",
                        modifier = Modifier.weight(1f)
                    )
                    Separador()
                    ColumnaCifra(
                        valor = resumen.animalesListosParaVenta.toString(),
                        rotulo = "Listos",
                        modifier = Modifier.weight(1f)
                    )
                    Separador()
                    ColumnaCifra(
                        valor = resumen.potrerosOcupados.toString(),
                        rotulo = "Potreros",
                        tinte = ColoresOperativos.ok,
                        modifier = Modifier.weight(1f)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimensiones.borde)
                        .background(ColoresOperativos.lienzoApoyo)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimensiones.medianil)
                ) {
                    DatoBreve(
                        rotulo = "Peso promedio",
                        valor = unidad.formatear(resumen.pesoPromedioKg),
                        modifier = Modifier.weight(1f)
                    )
                    DatoBreve(
                        rotulo = "Ganancia diaria",
                        valor = unidad.formatearPorDia(resumen.gdpPromedioKgDia),
                        tinte = ColoresOperativos.ok,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Debajo de la tarjeta y no encima: la tarjeta montada tiene que ser
        // lo primero que dibuja la pantalla, porque es lo que le tapa a la
        // cabecera verde el tramo que no reserva.
        if (uiState.error != null) {
            item {
                FranjaCondicion(
                    texto = "No se pudo cargar todo el resumen",
                    nivel = NivelEstado.PELIGRO,
                    detalle = uiState.error
                )
            }
        }

        if (accesos.isNotEmpty()) {
            item { RejillaBento(accesos = accesos) }
        }

        // Alertas: lo que condiciona lo que se puede hacer hoy. Cada una es un
        // boton que lleva al sitio donde se resuelve, no un aviso que leer.
        val hayAlertas = resumen.animalesEnRetiro > 0 || resumen.insumosBajoMinimo > 0
        if (hayAlertas) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                    if (resumen.animalesEnRetiro > 0) {
                        FranjaAlerta(
                            texto = textoRetiro(resumen.animalesEnRetiro),
                            nivel = NivelEstado.ADVERTENCIA,
                            onClick = { onEnRetiro?.invoke() },
                            icono = IconosTaurus.espera
                        )
                    }
                    if (resumen.insumosBajoMinimo > 0) {
                        FranjaAlerta(
                            texto = textoBajoMinimo(resumen.insumosBajoMinimo),
                            nivel = NivelEstado.PELIGRO,
                            onClick = { onInsumosBajoMinimo?.invoke() },
                            icono = IconosTaurus.problema
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(Dimensiones.medianil)) {
                Text(
                    text = "Gasto en alimento del mes",
                    style = MaterialTheme.typography.titleLarge,
                    color = ColoresOperativos.tinta
                )
                TarjetaTaurus {
                    Text(
                        text = resumen.costoSuministrosMes.moneda(),
                        style = TipografiaTaurus.cifra,
                        color = ColoresOperativos.tinta
                    )
                    Text(
                        text = "Salidas de almacén a potrero",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColoresOperativos.tintaSuave
                    )
                }
            }
        }

        if (uiState.potrerosConAnimales.isNotEmpty()) {
            item {
                Text(
                    text = "Potreros ocupados",
                    style = MaterialTheme.typography.titleLarge,
                    color = ColoresOperativos.tinta
                )
            }

            items(uiState.potrerosConAnimales, key = { it.potrero.id }) { resumenPotrero ->
                FilaPotrero(resumenPotrero)
            }
        }
    }
}

/** Una de las tres columnas del resumen: la cifra arriba, el rotulo debajo. */
@Composable
private fun ColumnaCifra(
    valor: String,
    rotulo: String,
    modifier: Modifier = Modifier,
    tinte: Color = ColoresOperativos.tinta
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(text = valor, style = TipografiaTaurus.cifraColumna, color = tinte)
        Text(
            text = rotulo,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave
        )
    }
}

/** Linea vertical entre dos columnas de cifra. */
@Composable
private fun Separador() {
    Box(
        modifier = Modifier
            .padding(horizontal = Dimensiones.espacioSM)
            .width(Dimensiones.borde)
            .height(Dimensiones.espacio2XL)
            .background(ColoresOperativos.lienzoApoyo)
    )
}

/** Rotulo arriba, valor debajo: el par de la mitad inferior de la tarjeta. */
@Composable
private fun DatoBreve(
    rotulo: String,
    valor: String,
    modifier: Modifier = Modifier,
    tinte: Color = ColoresOperativos.tinta
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        Text(
            text = rotulo,
            style = TipografiaTaurus.rotuloDato,
            color = ColoresOperativos.tintaSuave
        )
        Text(text = valor, style = TipografiaTaurus.valorDato, color = tinte)
    }
}

/** "1 animal en periodo de retiro", en singular cuando es uno. */
private fun textoRetiro(cantidad: Int): String = if (cantidad == 1) {
    "1 animal en periodo de retiro: no puede ir a faena"
} else {
    "$cantidad animales en periodo de retiro: no pueden ir a faena"
}

/** "Ivermectina bajo mínimo" lo dice la lista; aqui se cuenta cuantos van. */
private fun textoBajoMinimo(cantidad: Int): String = if (cantidad == 1) {
    "1 insumo bajo el mínimo"
} else {
    "$cantidad insumos bajo el mínimo"
}

@Composable
private fun FilaPotrero(resumen: ResumenPotrero) {
    val unidad = LocalUnidadPeso.current

    TarjetaTaurus(relleno = Dimensiones.espacioLG) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioMD)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = resumen.potrero.nombre,
                    style = TipografiaTaurus.valorDato,
                    color = ColoresOperativos.tinta
                )
                Text(
                    text = "${resumen.totalAnimales} animales · " +
                        unidad.formatearPorDia(resumen.gdpPromedioKgDia),
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tintaSuave
                )
            }
            Text(
                text = unidad.formatear(resumen.pesoPromedioKg),
                style = MaterialTheme.typography.titleLarge,
                color = ColoresOperativos.tinta
            )
        }

        if (resumen.sobrecupo > 0) {
            Text(
                text = "${resumen.sobrecupo} por encima de la capacidad",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.peligro,
                modifier = Modifier.padding(top = Dimensiones.espacioSM)
            )
        }
    }
}
