package com.example.taurus.ui.feature.configuracion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.ui.components.CampoTaurus
import com.example.taurus.ui.components.ChipFiltro
import com.example.taurus.ui.components.FilaDato
import com.example.taurus.ui.components.IndicadorCarga
import com.example.taurus.ui.components.PantallaFormulario
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.TipografiaTaurus

/**
 * Configuracion de la explotacion: peso meta y unidad de peso.
 *
 * Las dos son del negocio, no del telefono, asi que valen para quien sea que
 * abra la app en esta ganaderia.
 */
@Composable
fun ConfiguracionScreen(
    uiState: ConfiguracionUiState,
    onUnidadCambiada: (UnidadPeso) -> Unit,
    onTextoCambiado: (String) -> Unit,
    onGuardarMeta: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.cargando) {
        IndicadorCarga(modifier)
        return
    }

    PantallaFormulario(
        textoAccion = if (uiState.guardando) "Guardando..." else "Guardar peso meta",
        onAccion = onGuardarMeta,
        habilitado = uiState.puedeGuardarMeta,
        modifier = modifier
    ) {
        // --- Unidad de peso ---

        Text(
            text = "Cómo se dicen los pesos",
            style = MaterialTheme.typography.titleLarge,
            color = ColoresOperativos.tinta
        )
        // Con una sola unidad no hay nada que elegir y el selector no se dibuja.
        // Aparece solo en cuanto el catálogo tenga una segunda: esta pantalla no
        // hay que tocarla.
        if (uiState.permiteElegirUnidad) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)) {
                uiState.unidades.forEach { unidad ->
                    ChipFiltro(
                        texto = unidad.etiqueta,
                        seleccionado = uiState.unidad == unidad,
                        onClick = { onUnidadCambiada(unidad) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            // Lo importante de este ajuste es lo que NO hace: nada se recalcula
            // ni se vuelve a capturar. Decirlo evita el miedo a tocarlo.
            Text(
                text = "Cambia solo cómo se muestran y cómo se teclean. Ningún peso " +
                    "guardado se modifica: se siguen guardando en kilogramos, así que " +
                    "puedes cambiar de unidad cuando quieras sin perder nada.",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta
            )
        } else {
            Text(
                text = "Los pesos se dicen en ${uiState.unidad.etiqueta.lowercase()} " +
                    "(${uiState.unidad.abreviatura}), y así se guardan.",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta
            )
        }

        // --- Peso meta ---

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColoresOperativos.lienzoApoyo)
                .padding(Dimensiones.espacioSM)
        ) {
            Text(
                text = "Peso meta de la explotación",
                style = TipografiaTaurus.rotuloDato,
                color = ColoresOperativos.tintaSuave
            )
            Text(
                text = uiState.metaFormateada ?: "Sin definir",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ColoresOperativos.tinta
            )
            Text(
                text = "Es la misma para todos los animales. Un toro se puede " +
                    "vender antes de llegar o después de pasarla: la meta " +
                    "orienta la decisión, no la obliga.",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta
            )
        }

        CampoTaurus(
            valor = uiState.texto,
            onValorChange = onTextoCambiado,
            rotulo = uiState.unidad.rotuloCon("Peso meta"),
            marcador = uiState.unidad.aTexto(250.0),
            numerico = true,
            soporte = "A cuántos ${uiState.unidad.etiqueta.lowercase()} se quiere " +
                "llevar los toros"
        )

        FilaDato("Animales en el hato", uiState.enElHato.toString())

        // La consecuencia de la cifra, mientras se teclea.
        uiState.yaLaPasarian?.let { cuantos ->
            FilaDato(
                etiqueta = "Ya pasarían esa meta",
                valor = when (cuantos) {
                    0 -> "ninguno"
                    1 -> "1 animal"
                    else -> "$cuantos animales"
                }
            )
        }

        if (uiState.metaKg == null) {
            Text(
                text = "Mientras no haya meta, ningún animal aparece como listo " +
                    "para venta. No se inventa una por defecto: una meta " +
                    "supuesta marcaría animales como listos sin que nadie lo " +
                    "haya decidido.",
                style = MaterialTheme.typography.bodySmall,
                color = ColoresOperativos.tinta,
                modifier = Modifier.padding(top = Dimensiones.espacioXS)
            )
        }
    }
}
