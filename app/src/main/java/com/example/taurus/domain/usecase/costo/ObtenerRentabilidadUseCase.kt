package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.RentabilidadAnimal
import com.example.taurus.domain.model.RentabilidadHato
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.ComercialRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.usecase.pesaje.ObtenerPesoActualUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Rentabilidad del hato: que dejo lo vendido y que lleva puesto lo que sigue en
 * el potrero.
 *
 * Extiende `v_rentabilidad_animal`, que solo habla de animales ya vendidos
 * porque parte de `venta_animal`. La pregunta diaria es sobre los otros: a que
 * precio hay que vender este toro para no perder. Para contestarla hace falta
 * el peso de hoy, que tambien es derivado, y de ahi la dependencia de
 * [ObtenerPesoActualUseCase].
 */
class ObtenerRentabilidadUseCase(
    private val animalRepository: AnimalRepository,
    private val comercialRepository: ComercialRepository,
    private val pesajeRepository: PesajeRepository,
    private val obtenerCostosAnimal: ObtenerCostosAnimalUseCase,
    private val obtenerPesoActual: ObtenerPesoActualUseCase
) {
    operator fun invoke(hoy: LocalDate = LocalDate.now()): Flow<RentabilidadHato> =
        combine(
            animalRepository.observarAnimales(),
            pesajeRepository.observarPesajes(),
            comercialRepository.observarVentas(),
            comercialRepository.observarDetallesVenta(),
            comercialRepository.observarCostos()
        ) { animales, pesajes, ventas, detalles, costos ->
            Documentos(animales, pesajes, ventas, detalles, costos)
        }.combine(obtenerCostosAnimal()) { documentos, costosDelHato ->
            val salidas = salidasPorAnimal(documentos.ventas, documentos.detallesVenta)
            val referencia = precioReferenciaKg(salidas.values)

            val animales = documentos.animales.map { animal ->
                val salida = salidas[animal.id]
                RentabilidadAnimal(
                    animal = animal,
                    costo = costosDelHato.de(animal.id),
                    pesoKg = pesoParaValorar(animal, salida, documentos.pesajes),
                    pesoMedidoKg = obtenerPesoActual.de(animal.id, documentos.pesajes)?.pesoKg
                        ?: animal.pesoIngreso,
                    fechaVenta = salida?.fecha,
                    ingresoVenta = salida?.ingreso,
                    precioReferenciaKg = referencia,
                    hoy = hoy
                )
            }

            RentabilidadHato(
                // De mejor a peor margen: lo primero que se busca es cual deja
                // mas y cual esta dando perdida. Los que no tienen con que
                // calcularlo van al final.
                animales = animales.sortedWith(
                    compareByDescending<RentabilidadAnimal> { it.margenComparable != null }
                        .thenByDescending { it.margenComparable ?: 0.0 }
                ),
                gastosGenerales = documentos.costos.filterNot { it.anulado }.sumOf { it.monto },
                insumosSinPrecio = costosDelHato.insumosSinPrecio.size,
                precioReferenciaKg = referencia
            )
        }

    /** Venta de un animal, ya resuelta a los tres datos que importan. */
    private data class Salida(
        val fecha: LocalDate,
        val ingreso: Double?,
        val pesoVenta: Double?
    )

    /**
     * Un animal se vende una sola vez (clave candidata `venta_animal.id_animal`),
     * asi que el detalle se puede indexar por animal sin agregar nada.
     */
    private fun salidasPorAnimal(
        ventas: List<Venta>,
        detalles: List<VentaAnimal>
    ): Map<String, Salida> {
        val vigentes = ventas.filterNot { it.anulado }.associateBy { it.id }
        return detalles.mapNotNull { detalle ->
            val venta = vigentes[detalle.idVenta] ?: return@mapNotNull null
            detalle.idAnimal to Salida(
                fecha = venta.fecha,
                ingreso = detalle.subtotalEfectivo,
                pesoVenta = detalle.pesoVenta
            )
        }.toMap()
    }

    /**
     * Precio por kilo de las ventas ya hechas, para estimar lo que vale un
     * animal en pie.
     *
     * Es un promedio **ponderado por kilos** y no el promedio de los precios
     * por animal: un toro de 500 kg pesa mas en el precio real que un torete de
     * 200, y promediar precios los trataria igual. Null mientras no se haya
     * vendido nada con peso y monto conocidos: sin ventas no hay con que
     * estimar, y es mejor no mostrar cifra que mostrar una inventada.
     */
    private fun precioReferenciaKg(salidas: Collection<Salida>): Double? {
        val conDato = salidas.filter { it.ingreso != null && (it.pesoVenta ?: 0.0) > 0.0 }
        if (conDato.isEmpty()) return null

        val kilos = conDato.sumOf { it.pesoVenta!! }
        return if (kilos > 0.0) conDato.sumOf { it.ingreso!! } / kilos else null
    }

    /**
     * Peso con el que se valora el animal en DINERO: el facturado si se vendio,
     * y si no el ultimo medido.
     *
     * Para la plata el facturado es el numero correcto, porque es el que se
     * cobro -- aunque sea un acuerdo y no una medicion: el comprador regatea y
     * un toro de 250 kg se factura en 200. Para los kilos ganados NO se usa:
     * eso va por `pesoMedidoKg`.
     */
    private fun pesoParaValorar(animal: Animal, salida: Salida?, pesajes: List<Pesaje>): Double =
        salida?.pesoVenta
            ?: obtenerPesoActual.de(animal.id, pesajes)?.pesoKg
            ?: animal.pesoIngreso
            ?: 0.0

    private data class Documentos(
        val animales: List<Animal>,
        val pesajes: List<Pesaje>,
        val ventas: List<Venta>,
        val detallesVenta: List<VentaAnimal>,
        val costos: List<Costo>
    )
}
