package com.example.taurus.domain.usecase.animal

import com.example.taurus.domain.model.AnimalConMetricas
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.repository.SanidadRepository
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/**
 * Ficha completa de un animal: quien es, donde ha estado y que le ha pasado.
 *
 * Reune las cinco relaciones que cuelgan de `animal` en el modelo: sus pesajes,
 * sus tratamientos, sus eventos de manejo y su historial de estancias.
 */
data class DetalleAnimal(
    val metricas: AnimalConMetricas,
    val pesajes: List<Pesaje>,
    val tratamientos: List<Tratamiento>,
    val eventos: List<EventoAnimal>,
    val estancias: List<Estancia>
) {
    /** Tratamientos cuyo periodo de retiro en carne sigue vigente. */
    fun tratamientosEnRetiro(hoy: LocalDate = LocalDate.now()): List<Tratamiento> =
        tratamientos.filter { it.enPeriodoDeRetiro(hoy) }
}

class ObtenerDetalleAnimalUseCase(
    private val animalRepository: AnimalRepository,
    private val pesajeRepository: PesajeRepository,
    private val sanidadRepository: SanidadRepository,
    private val catalogoRepository: CatalogoRepository,
    private val explotacionRepository: ExplotacionRepository,
    private val calcularMetricas: CalcularMetricasAnimalUseCase
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        idAnimal: String,
        hoy: LocalDate = LocalDate.now()
    ): Flow<DetalleAnimal?> =
        animalRepository.observarAnimal(idAnimal).flatMapLatest { animal ->
            if (animal == null) return@flatMapLatest flowOf(null)

            val base = combine(
                pesajeRepository.observarPesajesDeAnimal(idAnimal),
                sanidadRepository.observarTratamientosDeAnimal(idAnimal),
                animalRepository.observarEstanciasDeAnimal(idAnimal),
                explotacionRepository.observarPotreros(),
                catalogoRepository.observarRazas()
            ) { pesajes, tratamientos, estancias, potreros, razas ->
                val potreroActual = estancias
                    .firstOrNull { it.estaAbierta }
                    ?.let { abierta -> potreros.firstOrNull { it.id == abierta.idPotrero } }

                DetalleAnimal(
                    metricas = calcularMetricas(
                        animal = animal,
                        pesajes = pesajes,
                        hoy = hoy,
                        raza = animal.idRaza?.let { id -> razas.firstOrNull { it.id == id } },
                        potreroActual = potreroActual,
                        // El retiro se deduce de los tratamientos que esta
                        // pantalla ya tiene cargados: no hace falta volver a
                        // preguntarle a la base quien esta en retiro.
                        animalesEnRetiro = if (tratamientos.any { it.enPeriodoDeRetiro(hoy) }) {
                            setOf(animal.id)
                        } else {
                            emptySet()
                        }
                    ),
                    pesajes = pesajes.sortedByDescending { it.fecha },
                    tratamientos = tratamientos.sortedByDescending { it.fecha },
                    eventos = emptyList(),
                    estancias = estancias.sortedByDescending { it.fechaEntrada }
                )
            }

            // `combine` llega hasta cinco flujos, asi que los eventos de manejo
            // se agregan en un segundo paso en lugar de con un combine mayor.
            combine(base, animalRepository.observarEventosDeAnimal(idAnimal)) { detalle, eventos ->
                detalle.copy(eventos = eventos.sortedByDescending { it.fecha })
            }
        }
}
