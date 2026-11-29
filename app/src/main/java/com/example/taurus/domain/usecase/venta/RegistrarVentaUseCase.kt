package com.example.taurus.domain.usecase.venta

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.ComercialRepository
import kotlinx.coroutines.flow.first

/**
 * Registra una venta con los animales que la componen.
 *
 * En el modelo relacional una venta es cabecera (`venta`) mas detalle
 * (`venta_animal`), asi que una sola factura puede llevar varias cabezas. Este
 * caso de uso cuadra la cabecera con su detalle: calcula los totales a partir de
 * las lineas para que `cantidad_animales`, `peso_total` y `monto_total` no
 * puedan contradecir lo facturado.
 *
 * Marcar los animales como vendidos y cerrar sus estancias lo hace el
 * repositorio dentro de una transaccion, porque son escrituras que deben
 * ocurrir juntas.
 */
class RegistrarVentaUseCase(
    private val comercialRepository: ComercialRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(venta: Venta, detalles: List<VentaAnimal>): Resultado<String> {
        if (detalles.isEmpty()) {
            return Resultado.Error("Agrega al menos un animal a la venta")
        }
        if (detalles.any { (it.pesoVenta ?: 0.0) <= 0.0 }) {
            return Resultado.Error("El peso de venta debe ser mayor a cero")
        }
        if (venta.modalidadPrecio == ModalidadPrecio.POR_KILO &&
            detalles.any { (it.precioKg ?: 0.0) <= 0.0 }
        ) {
            return Resultado.Error("En venta por kilo, el precio por kilo es obligatorio")
        }

        val repetidos = detalles.groupBy { it.idAnimal }.filterValues { it.size > 1 }
        if (repetidos.isNotEmpty()) {
            return Resultado.Error("Hay un animal repetido en el detalle de la venta")
        }

        return try {
            val animales = animalRepository.observarAnimales().first().associateBy { it.id }

            detalles.forEach { detalle ->
                val animal = animales[detalle.idAnimal]
                    ?: return Resultado.Error("Uno de los animales de la venta no existe")
                if (!animal.sigueEnFinca) {
                    return Resultado.Error(
                        "El animal ${animal.etiquetaVisible} ya salio del inventario " +
                            "(${animal.estado.etiqueta})"
                    )
                }
            }

            // Los subtotales del detalle manda sobre lo que venga en la cabecera.
            val conSubtotales = detalles.map { it.copy(subtotal = it.subtotalEfectivo) }
            val cabecera = venta.copy(
                cantidadAnimales = conSubtotales.size,
                pesoTotal = conSubtotales.sumOf { it.pesoVenta ?: 0.0 },
                montoTotal = conSubtotales.sumOf { it.subtotal ?: 0.0 }
            )

            Resultado.Exito(comercialRepository.registrarVenta(cabecera, conSubtotales))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar la venta", e)
        }
    }
}
