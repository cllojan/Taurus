package com.example.taurus.domain.usecase.dashboard

import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.ResumenFinca
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.repository.SanidadRepository
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Indicadores del tablero principal de la explotacion activa.
 *
 * Solo cuenta los animales que siguen en la finca (en engorde o listos para
 * venta): los vendidos, muertos o trasladados ya no son inventario.
 */
class ObtenerResumenFincaUseCase(
    private val animalRepository: AnimalRepository,
    private val explotacionRepository: ExplotacionRepository,
    private val pesajeRepository: PesajeRepository,
    private val sanidadRepository: SanidadRepository,
    private val inventarioRepository: InventarioRepository,
    private val calcularMetricas: CalcularMetricasAnimalUseCase
) {
    operator fun invoke(hoy: LocalDate = LocalDate.now()): Flow<ResumenFinca> {
        val inicioMes = hoy.withDayOfMonth(1)

        return combine(
            animalRepository.observarAnimales(),
            pesajeRepository.observarPesajes(),
            animalRepository.observarEstancias(),
            // El retiro viaja emparejado con la meta de la explotacion:
            // `combine` llega hasta cinco flujos y los cinco estan ocupados.
            combine(
                sanidadRepository.observarAnimalesEnRetiro(hoy),
                explotacionRepository.observarExplotacionActiva()
            ) { enRetiro, explotacion -> enRetiro to explotacion?.pesoMetaKg },
            inventarioRepository.observarCostoSuministrosDesde(inicioMes)
        ) { animales, pesajes, estancias, (enRetiro, pesoMeta), costoSuministros ->
            val enFinca = animales.filter { it.sigueEnFinca }
            val idsEnRetiro = enRetiro.toSet()
            val metricas = enFinca.map {
                calcularMetricas(
                    animal = it,
                    pesajes = pesajes,
                    hoy = hoy,
                    animalesEnRetiro = idsEnRetiro,
                    pesoMetaKg = pesoMeta
                )
            }

            // Un potrero cuenta como ocupado si tiene al menos una estancia abierta.
            val potrerosOcupados = estancias
                .filter { it.estaAbierta }
                .map { it.idPotrero }
                .distinct()
                .size

            ResumenFinca(
                totalAnimalesActivos = enFinca.size,
                potrerosOcupados = potrerosOcupados,
                pesoTotalKg = metricas.sumOf { it.pesoActualKg },
                pesoPromedioKg = metricas.map { it.pesoActualKg }.promedioOCero(),
                gdpPromedioKgDia = metricas.map { it.gdpKgDia }.promedioOCero(),
                // Derivado del peso meta, no de un estado marcado a mano: es el
                // animal que alcanzo su meta y no esta en periodo de retiro.
                animalesListosParaVenta = metricas.count { it.listoParaVenta },
                costoSuministrosMes = costoSuministros,
                animalesEnRetiro = idsEnRetiro.size,
                // El stock por insumo es un flujo por insumo; se deja fuera del
                // tablero hasta que exista la pantalla de inventario.
                insumosBajoMinimo = 0
            )
        }
    }
}

private fun List<Double>.promedioOCero(): Double = if (isEmpty()) 0.0 else average()
