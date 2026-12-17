package com.example.taurus.ui.feature.compras.captura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.PotreroConFinca
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.ui.components.BotonTactico
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.EstiloBoton
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.TecladoNumerico
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaTarjeta
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Paso 2 de la compra: captura rapida de pesos y precios del lote.
 *
 * La pantalla es una columna de filas con el codigo a la izquierda y una
 * casilla a la derecha, mas un teclado numerico propio fijo abajo. Se toca una
 * fila, se teclea, se pulsa "Siguiente" y se baja a la de abajo: la mano no
 * sale de la zona del pulgar y el teclado del sistema nunca aparece.
 */
@Composable
fun CapturaLoteScreen(
    uiState: CapturaLoteUiState,
    onColumnaCambiada: (ColumnaCaptura) -> Unit,
    onFilaSeleccionada: (String) -> Unit,
    onDigito: (Char) -> Unit,
    onBorrar: () -> Unit,
    onSiguiente: () -> Unit,
    onMismoValorParaTodos: (Boolean) -> Unit,
    onPotreroElegido: (String) -> Unit,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.cargando) {
        IndicadorCarga()
        return
    }
    val lote = uiState.lote ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColoresOperativos.lienzo)
    ) {
        FranjaLote(
            proveedor = lote.nombreProveedor,
            animales = lote.total,
            pesoTotal = lote.pesoTotalKg,
            monto = lote.montoCapturado,
            unidad = uiState.unidad
        )

        // Dos pasadas: todos los pesos y luego todos los precios. La de precios
        // se oculta cuando el precio no se teclea sino que se deriva del peso
        // o del total del lote.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioXS),
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            ChipFiltro(
                texto = ColumnaCaptura.PESOS.etiqueta,
                seleccionado = uiState.columna == ColumnaCaptura.PESOS,
                onClick = { onColumnaCambiada(ColumnaCaptura.PESOS) },
                modifier = Modifier.weight(1f)
            )
            if (uiState.precioSeCaptura) {
                ChipFiltro(
                    texto = ColumnaCaptura.PRECIOS.etiqueta,
                    seleccionado = uiState.columna == ColumnaCaptura.PRECIOS,
                    onClick = { onColumnaCambiada(ColumnaCaptura.PRECIOS) },
                    modifier = Modifier.weight(1f)
                )
            }
            // Tercera pasada: a que potrero entra cada uno. Se compran viejos y
            // jovenes juntos y se separan el mismo dia.
            ChipFiltro(
                texto = ColumnaCaptura.DESTINO.etiqueta,
                seleccionado = uiState.columna == ColumnaCaptura.DESTINO,
                onClick = { onColumnaCambiada(ColumnaCaptura.DESTINO) },
                modifier = Modifier.weight(1f)
            )
        }

        if (!uiState.precioSeCaptura) {
            Text(
                text = "El precio de cada animal se calcula solo: " +
                    lote.compra.modalidadPrecio?.etiqueta?.lowercase().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta,
                modifier = Modifier.padding(horizontal = Dimensiones.margen)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioXS),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = uiState.avance,
                style = MaterialTheme.typography.labelLarge,
                color = ColoresOperativos.tinta
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Mismo valor para todos",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresOperativos.tinta
                )
                Switch(
                    checked = uiState.mismoValorParaTodos,
                    onCheckedChange = onMismoValorParaTodos
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = Dimensiones.margen
            ),
            verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            items(uiState.animales, key = { it.id }) { animal ->
                FilaCaptura(
                    animal = animal,
                    valor = uiState.etiquetaDe(animal.id),
                    unidad = uiState.unidadDeLaColumna,
                    // El nombre de un potrero no cabe en el tamano de un peso.
                    valorGrande = uiState.columna != ColumnaCaptura.DESTINO,
                    activa = uiState.idActivo == animal.id,
                    onClick = { onFilaSeleccionada(animal.id) }
                )
            }
        }

        BotonTactico(
            texto = if (uiState.guardando) "Guardando..." else "Guardar lote",
            onClick = onGuardar,
            habilitado = uiState.puedeGuardar,
            estilo = EstiloBoton.PRIMARIO,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensiones.margen, vertical = Dimensiones.espacioXS)
        )

        if (uiState.columna == ColumnaCaptura.DESTINO) {
            SelectorPotrero(
                potreros = uiState.potreros,
                onPotreroElegido = onPotreroElegido
            )
        } else {
            TecladoNumerico(
                onDigito = onDigito,
                onBorrar = onBorrar,
                onTeclaAccion = onSiguiente,
                textoAccion = "Siguiente"
            )
        }
    }
}

/**
 * Los potreros, en el lugar del teclado numerico.
 *
 * Mismo gesto que capturar un peso: se toca la fila y se toca el valor. Cada
 * toque asigna el potrero y salta al animal siguiente, asi que separar un lote
 * de diez es tocar potrero diez veces y no abrir diez desplegables.
 *
 * Con "Mismo valor para todos" puesto, un solo toque manda el lote completo a
 * un potrero: es el camino para el caso normal, en que todos van al mismo
 * sitio.
 */
@Composable
private fun SelectorPotrero(
    potreros: List<PotreroConFinca>,
    onPotreroElegido: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.espacioXS),
        verticalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
    ) {
        // Agrupados por finca, porque la finca es la etapa: elegir un potrero de
        // Engorde en vez de uno de Desarrollo es pasar el animal a engorde.
        potreros.groupBy { it.nombreFinca }.forEach { (finca, deLaFinca) ->
            Text(
                text = finca,
                style = TipografiaTaurus.rotuloDato,
                color = ColoresOperativos.tintaSuave
            )
            deLaFinca.chunked(2).forEach { pareja ->
                Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                    pareja.forEach { potrero ->
                        BotonTactico(
                            texto = potrero.nombre,
                            onClick = { onPotreroElegido(potrero.id) },
                            estilo = EstiloBoton.SECUNDARIO,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Relleno para que un potrero solo no ocupe el ancho entero.
                    if (pareja.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** Resumen del lote, siempre visible: a quien se le compro y como va la suma. */
@Composable
private fun FranjaLote(
    proveedor: String,
    animales: Int,
    pesoTotal: Double,
    monto: Double,
    unidad: UnidadPeso
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoApoyo)
            .padding(Dimensiones.margen)
    ) {
        Text(
            text = proveedor,
            style = MaterialTheme.typography.labelSmall,
            color = ColoresOperativos.tinta
        )
        Text(
            text = buildString {
                append("$animales animales")
                if (pesoTotal > 0) append(" · " + unidad.formatear(pesoTotal, decimales = 0))
                if (monto > 0) append(" · $${"%.2f".format(monto)}")
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ColoresOperativos.tinta
        )
    }
}

/**
 * Una fila del lote: el codigo ya asignado y la casilla del valor.
 *
 * La fila activa se marca con borde de 3px en verde y no con sombra, porque
 * bajo sol directo una sombra no se ve. La casilla vacia muestra un guion para
 * que se distinga de un cero tecleado.
 */
@Composable
private fun FilaCaptura(
    animal: Animal,
    valor: String,
    unidad: String,
    activa: Boolean,
    onClick: () -> Unit,
    valorGrande: Boolean = true
) {
    // La fila activa se marca con el contenedor primario, no con un recuadro
    // verde: bajo sol el relleno se ve de lejos y el borde de 2dp no.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimensiones.filaAlto)
            .clip(FormaTarjeta)
            .background(
                if (activa) ColoresOperativos.okContenedor else ColoresOperativos.lienzoApoyo
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensiones.rellenoTarjeta),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = animal.codigoInterno,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = ColoresOperativos.tinta,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valor.ifBlank { "—" },
            fontSize = if (valorGrande) 22.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (valor.isBlank()) ColoresOperativos.tintaSuave else ColoresOperativos.tinta
        )
        Text(
            text = " $unidad",
            style = MaterialTheme.typography.bodyMedium,
            color = ColoresOperativos.tinta
        )
    }
}
