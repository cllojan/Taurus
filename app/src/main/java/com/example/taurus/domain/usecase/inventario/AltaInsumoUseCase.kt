package com.example.taurus.domain.usecase.inventario

import com.example.taurus.core.common.Resultado
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.repository.InventarioRepository
import java.time.LocalDate

/** Lo que se captura al dar de alta un producto de almacen. */
data class DatosAltaInsumo(
    val nombre: String,
    val unidadMedida: String,
    val idTipoInsumo: String? = null,
    val principioActivo: String? = null,
    val stockMinimo: Double? = null,
    val diasRetiroCarne: Int? = null,
    val existenciaInicial: Double? = null,
    val costoUnitario: Double? = null
)

/**
 * Crea un insumo y, si se indica, su existencia inicial.
 *
 * La existencia no se escribe como un campo del insumo: el stock es la suma de
 * los movimientos de almacen, asi que lo que ya hay en la bodega entra como una
 * compra con su detalle, igual que cualquier reposicion. Asi la cifra que se ve
 * en Insumos siempre tiene un documento detras.
 */
class AltaInsumoUseCase(
    private val inventarioRepository: InventarioRepository,
    private val sesion: SesionActiva
) {
    suspend operator fun invoke(datos: DatosAltaInsumo): Resultado<String> {
        if (datos.nombre.isBlank()) {
            return Resultado.Error("El nombre del insumo es obligatorio")
        }
        if (datos.unidadMedida.isBlank()) {
            return Resultado.Error("Indica la unidad de medida (kg, ml, dosis...)")
        }
        if (datos.existenciaInicial != null && datos.existenciaInicial < 0.0) {
            return Resultado.Error("La existencia inicial no puede ser negativa")
        }

        val idExplotacion = sesion.idExplotacion.value
            ?: return Resultado.Error("No hay explotación activa")

        return try {
            val idInsumo = inventarioRepository.guardarInsumo(
                Insumo(
                    idExplotacion = idExplotacion,
                    idTipoInsumo = datos.idTipoInsumo,
                    nombre = datos.nombre.trim(),
                    principioActivo = datos.principioActivo?.trim()?.takeIf { it.isNotBlank() },
                    unidadMedida = datos.unidadMedida.trim(),
                    stockMinimo = datos.stockMinimo,
                    diasRetiroCarne = datos.diasRetiroCarne
                )
            )

            val inicial = datos.existenciaInicial
            if (inicial != null && inicial > 0.0) {
                val hoy = LocalDate.now()
                // La cabecera se nombra antes de guardarla: con llaves UUID el
                // id lo pone el dispositivo, asi que el detalle ya puede
                // apuntar a su compra sin esperar a que la base asigne nada.
                val compra = CompraInsumo(
                    idExplotacion = idExplotacion,
                    fecha = hoy,
                    montoTotal = datos.costoUnitario?.let { it * inicial }
                )
                inventarioRepository.registrarCompraInsumo(
                    compra = compra,
                    detalles = listOf(
                        CompraInsumoDetalle(
                            idCompraInsumo = compra.id,
                            idInsumo = idInsumo,
                            cantidad = inicial,
                            costoUnitario = datos.costoUnitario
                        )
                    )
                )
            }

            Resultado.Exito(idInsumo)
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el insumo", e)
        }
    }
}
