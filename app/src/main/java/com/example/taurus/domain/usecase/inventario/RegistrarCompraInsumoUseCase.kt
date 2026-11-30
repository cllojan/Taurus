package com.example.taurus.domain.usecase.inventario

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.InventarioRepository
import java.time.LocalDate

/** Una linea de la factura de insumos. */
data class LineaCompraInsumo(
    val idInsumo: String,
    val cantidad: Double,
    val costoUnitario: Double? = null,
    val loteFabricante: String? = null,
    val fechaVencimiento: LocalDate? = null
) {
    val subtotal: Double? get() = costoUnitario?.let { cantidad * it }
}

/**
 * Registra una compra de insumos y mete la mercaderia al inventario.
 *
 * Es la reposicion de bodega: medicinas, balanceado, sal, melaza y vitaminas,
 * todas filas de `insumo` y por tanto todas con la misma mecanica de stock.
 *
 * Hasta ahora solo se podia cargar stock al **crear** un insumo, con la
 * cantidad inicial del alta. Reponer un producto que ya existia no tenia via, y
 * el stock se quedaba congelado en lo que se declaro el primer dia -- bajando
 * con cada tratamiento y sin subir nunca.
 *
 * El repositorio genera los `movimiento_inventario` de entrada dentro de la
 * misma transaccion que la factura, igual que hace el trigger
 * `fn_inventario_por_compra_insumo` en PostgreSQL: una compra sin su movimiento
 * seria stock perdido.
 */
class RegistrarCompraInsumoUseCase(
    private val inventarioRepository: InventarioRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        lineas: List<LineaCompraInsumo>,
        fecha: LocalDate = LocalDate.now(),
        idProveedor: String? = null,
        numeroFactura: String? = null
    ): Resultado<String> {
        if (lineas.isEmpty()) {
            return Resultado.Error("Agrega al menos un producto a la compra")
        }
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha de la compra no puede estar en el futuro")
        }
        lineas.firstOrNull { it.cantidad <= 0.0 }?.let {
            return Resultado.Error("La cantidad de cada producto debe ser mayor a cero")
        }
        lineas.firstOrNull { (it.costoUnitario ?: 0.0) < 0.0 }?.let {
            return Resultado.Error("El costo unitario no puede ser negativo")
        }
        // El mismo insumo dos veces en la misma factura choca con
        // uq_compra_insumo_item en el esquema.
        val repetido = lineas.groupBy { it.idInsumo }.filterValues { it.size > 1 }
        if (repetido.isNotEmpty()) {
            return Resultado.Error("Hay un producto repetido en la compra")
        }

        return try {
            val compra = CompraInsumo(
                idExplotacion = animalRepository.idExplotacionActiva(),
                idProveedor = idProveedor,
                fecha = fecha,
                // El total se deriva de las lineas: no se teclea aparte para
                // que no pueda contradecir al detalle.
                montoTotal = lineas.mapNotNull { it.subtotal }.sum().takeIf { it > 0.0 },
                numeroFactura = numeroFactura?.trim()?.takeIf { it.isNotBlank() }
            )

            val detalles = lineas.map { linea ->
                CompraInsumoDetalle(
                    idCompraInsumo = compra.id,
                    idInsumo = linea.idInsumo,
                    cantidad = linea.cantidad,
                    costoUnitario = linea.costoUnitario,
                    loteFabricante = linea.loteFabricante?.trim()?.takeIf { it.isNotBlank() },
                    fechaVencimiento = linea.fechaVencimiento,
                    subtotal = linea.subtotal
                )
            }

            Resultado.Exito(inventarioRepository.registrarCompraInsumo(compra, detalles))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar la compra de insumos", e)
        }
    }
}
