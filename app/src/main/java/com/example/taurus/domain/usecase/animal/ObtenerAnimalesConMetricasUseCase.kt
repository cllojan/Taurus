package com.example.taurus.domain.usecase.animal

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.repository.SanidadRepository
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Inventario de animales con su peso actual, su GDP y las relaciones que la
 * lista necesita resueltas: la raza del catalogo y el potrero donde esta el
 * animal segun su estancia abierta.
 *
 * Las cinco consultas se combinan en memoria en lugar de hacer un JOIN en SQL
 * porque son flujos independientes: si cambia un pesaje o se mueve un animal de
 * potrero, la lista se recalcula sola sin volver a pedir el resto.
 */
class ObtenerAnimalesConMetricasUseCase(
    private val animalRepository: AnimalRepository,
    private val pesajeRepository: PesajeRepository,
    private val catalogoRepository: CatalogoRepository,
    private val explotacionRepository: ExplotacionRepository,
    private val sanidadRepository: SanidadRepository,
    private val calcularMetricas: CalcularMetricasAnimalUseCase
) {
    operator fun invoke(hoy: LocalDate = LocalDate.now()): Flow<List<AnimalConMetricas>> =
        combine(
            animalRepository.observarAnimales(),
            pesajeRepository.observarPesajes(),
            catalogoRepository.observarRazas(),
            animalRepository.observarEstancias(),
            explotacionRepository.observarPotreros()
        ) { animales, pesajes, razas, estancias, potreros ->
            Datos(animales, pesajes, razas, estancias, potreros)
        // La meta de kilos vive en `explotacion`: una sola para todos los
        // animales. Viaja emparejada con otro flujo porque `combine` solo
        // tiene sobrecargas tipadas hasta cinco.
        }.combine(
            combine(
                sanidadRepository.observarAnimalesEnRetiro(hoy),
                explotacionRepository.observarExplotacionActiva()
            ) { enRetiro, explotacion -> enRetiro to explotacion?.pesoMetaKg }
        ) { datos, (enRetiro, pesoMeta) ->
            val razasPorId = datos.razas.associateBy { it.id }
            val potrerosPorId = datos.potreros.associateBy { it.id }
            // Estancia abierta de cada animal: donde esta ahora mismo.
            val potreroPorAnimal = datos.estancias
                .filter { it.estaAbierta }
                .associate { it.idAnimal to it.idPotrero }
            val idsEnRetiro = enRetiro.toSet()

            datos.animales
                .sortedBy { it.codigoInterno }
                .map { animal ->
                    calcularMetricas(
                        animal = animal,
                        pesajes = datos.pesajes,
                        hoy = hoy,
                        raza = animal.idRaza?.let { razasPorId[it] },
                        potreroActual = potreroPorAnimal[animal.id]?.let { potrerosPorId[it] },
                        animalesEnRetiro = idsEnRetiro,
                        pesoMetaKg = pesoMeta
                    )
                }
        }

    /**
     * Agrupa los cinco primeros flujos para poder encadenar un sexto: `combine`
     * solo tiene sobrecargas tipadas hasta cinco.
     */
    private data class Datos(
        val animales: List<Animal>,
        val pesajes: List<Pesaje>,
        val razas: List<Raza>,
        val estancias: List<Estancia>,
        val potreros: List<Potrero>
    )
}
