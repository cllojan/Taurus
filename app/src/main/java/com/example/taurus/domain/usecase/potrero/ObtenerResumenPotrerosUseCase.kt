package com.example.taurus.domain.usecase.potrero

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.ResumenPotrero
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.usecase.alimentacion.ObtenerSuministrosUseCase
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Indicadores de cada potrero: cuantos animales tiene, como vienen de peso y
 * cuanto alimento han consumido.
 *
 * Sustituye al antiguo resumen por lote. Los animales de un potrero no son un
 * campo del animal sino los que tienen una [Estancia] abierta en el, asi que el
 * agrupamiento se hace por ahi.
 */
class ObtenerResumenPotrerosUseCase(
    private val explotacionRepository: ExplotacionRepository,
    private val animalRepository: AnimalRepository,
    private val pesajeRepository: PesajeRepository,
    private val obtenerSuministros: ObtenerSuministrosUseCase,
    private val calcularMetricas: CalcularMetricasAnimalUseCase
) {
    operator fun invoke(): Flow<List<ResumenPotrero>> =
        combine(
            explotacionRepository.observarPotreros(),
            explotacionRepository.observarFincas(),
            animalRepository.observarAnimales(),
            animalRepository.observarEstancias(),
            pesajeRepository.observarPesajes()
        ) { potreros, fincas, animales, estancias, pesajes ->
            Datos(potreros, fincas, animales, estancias, pesajes)
        }.combine(
            // Las entregas viajan emparejadas con la meta de la explotacion:
            // `combine` llega hasta cinco flujos y los cinco estan ocupados.
            combine(
                obtenerSuministros(),
                explotacionRepository.observarExplotacionActiva()
            ) { suministros, explotacion -> suministros to explotacion?.pesoMetaKg }
        ) { datos, (suministros, pesoMeta) ->
            val fincasPorId = datos.fincas.associateBy { it.id }
            val animalesPorId = datos.animales.associateBy { it.id }
            val suministrosPorPotrero = suministros.groupBy { it.suministro.idPotrero }

            // Solo las estancias abiertas: el historico no ocupa potrero.
            val animalesPorPotrero = datos.estancias
                .filter { it.estaAbierta }
                .groupBy({ it.idPotrero }) { it.idAnimal }

            datos.potreros.sortedBy { it.nombre }.map { potrero ->
                val metricas = animalesPorPotrero[potrero.id]
                    .orEmpty()
                    .mapNotNull { animalesPorId[it] }
                    .map { calcularMetricas(it, datos.pesajes, pesoMetaKg = pesoMeta) }

                val entregas = suministrosPorPotrero[potrero.id].orEmpty()

                ResumenPotrero(
                    potrero = potrero,
                    finca = fincasPorId[potrero.idFinca],
                    totalAnimales = metricas.size,
                    pesoPromedioKg = metricas.map { it.pesoActualKg }.promedioOCero(),
                    gdpPromedioKgDia = metricas.map { it.gdpKgDia }.promedioOCero(),
                    kgGanadosTotal = metricas.sumOf { it.gananciaTotalKg },
                    cantidadSuministrada = entregas.sumOf { it.suministro.cantidad },
                    costoSuministros = entregas.sumOf { it.costo }
                )
            }
        }

    /**
     * Agrupa los cinco primeros flujos para poder encadenar un sexto:
     * `combine` solo tiene sobrecargas hasta cinco.
     */
    private data class Datos(
        val potreros: List<Potrero>,
        val fincas: List<Finca>,
        val animales: List<Animal>,
        val estancias: List<Estancia>,
        val pesajes: List<Pesaje>
    )
}

internal fun List<Double>.promedioOCero(): Double = if (isEmpty()) 0.0 else average()
