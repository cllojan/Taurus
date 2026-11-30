package com.example.taurus.domain.usecase.venta

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.ComercialRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Registra una venta con los animales que la componen.
 *
 * En el modelo relacional una venta es cabecera (`venta`) mas detalle
 * (`venta_animal`), asi que una sola factura lleva varias cabezas.
 *
 * Recibe un [BorradorVenta] -- numeros crudos -- y no entidades ya armadas.
 * Antes recibia la `Venta` y sus `VentaAnimal` construidos por el ViewModel,
 * que para eso tenia que calcular los subtotales y hasta inventar un
 * `idVenta = ""` que luego se reemplazaba. Ahora el reparto lo hace
 * [CalcularCuentaVentaUseCase], que es puro y esta probado, y aqui solo quedan
 * las validaciones y el armado de las filas.
 *
 * Marcar los animales como vendidos y cerrar sus estancias lo hace el
 * repositorio dentro de una transaccion, porque son escrituras que deben
 * ocurrir juntas.
 */
class RegistrarVentaUseCase(
    private val comercialRepository: ComercialRepository,
    private val animalRepository: AnimalRepository,
    private val calcularCuenta: CalcularCuentaVentaUseCase
) {
    suspend operator fun invoke(
        borrador: BorradorVenta,
        idCliente: String? = null,
        fecha: LocalDate = LocalDate.now(),
        metodoPeso: MetodoPeso? = null,
        observaciones: String? = null
    ): Resultado<String> {
        if (borrador.lineas.isEmpty()) {
            return Resultado.Error("Agrega al menos un animal a la venta")
        }
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha de la venta no puede estar en el futuro")
        }

        val repetidos = borrador.lineas.groupBy { it.idAnimal }.filterValues { it.size > 1 }
        if (repetidos.isNotEmpty()) {
            return Resultado.Error("Hay un animal repetido en el detalle de la venta")
        }

        val cuenta = calcularCuenta(borrador)

        if (cuenta.sinPeso > 0) {
            return Resultado.Error("El peso de venta debe ser mayor a cero")
        }
        if (borrador.modalidadPrecio == ModalidadPrecio.POR_KILO &&
            (borrador.precioPorKilo ?: 0.0) <= 0.0
        ) {
            return Resultado.Error("En venta por kilo, el precio por kilo es obligatorio")
        }
        if (cuenta.sinPrecio > 0) {
            // Una factura a medias cuadraria con un total que no es el acordado.
            return Resultado.Error("Falta el precio de al menos un animal de la venta")
        }
        if (cuenta.montoTotal <= 0.0) {
            return Resultado.Error("Indica cuanto se cobro por la venta")
        }

        return try {
            val animales = animalRepository.observarAnimales().first().associateBy { it.id }

            cuenta.subtotales.forEach { linea ->
                val animal = animales[linea.idAnimal]
                    ?: return Resultado.Error("Uno de los animales de la venta no existe")
                if (!animal.sigueEnFinca) {
                    return Resultado.Error(
                        "El animal ${animal.etiquetaVisible} ya salio del inventario " +
                            "(${animal.estado.etiqueta})"
                    )
                }
            }

            val venta = Venta(
                idExplotacion = animalRepository.idExplotacionActiva(),
                idCliente = idCliente,
                fecha = fecha,
                modalidadPrecio = borrador.modalidadPrecio,
                // Los tres totales se derivan del detalle, nunca se teclean:
                // PostgreSQL rechaza con un trigger diferido una cabecera que no
                // cuadre con sus filas.
                cantidadAnimales = cuenta.cantidadAnimales,
                pesoTotal = cuenta.pesoTotal,
                montoTotal = cuenta.montoTotal,
                // Una nota en blanco se guarda como nula y no como cadena vacia:
                // en el historial "sin nota" y "nota vacia" son lo mismo, y dos
                // representaciones del mismo hecho obligan a toda consulta a
                // recordar las dos.
                observaciones = observaciones?.trim()?.takeIf { it.isNotBlank() }
            )

            val detalles = cuenta.subtotales.map { linea ->
                VentaAnimal(
                    idVenta = venta.id,
                    idAnimal = linea.idAnimal,
                    pesoVenta = linea.pesoKg,
                    // El mismo para todo el grupo: la forma de pesar no cambia
                    // de un animal al siguiente. Null si no se declaro.
                    metodoPeso = metodoPeso,
                    precioKg = linea.precioKg,
                    subtotal = linea.subtotal
                )
            }

            Resultado.Exito(comercialRepository.registrarVenta(venta, detalles))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar la venta", e)
        }
    }
}
