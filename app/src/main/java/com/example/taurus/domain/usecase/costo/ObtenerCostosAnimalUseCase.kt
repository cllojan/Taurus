package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.CostosDelHato
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.SanidadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Costo acumulado de cada animal del hato, observable.
 *
 * Junta los documentos que el calculo necesita y le pasa el trabajo a
 * [CalcularCostoAnimalUseCase], que es puro. La division es a proposito: aqui
 * vive el acceso a datos, que no se puede probar sin fakes, y alli la
 * aritmetica, que si.
 */
class ObtenerCostosAnimalUseCase(
    private val animalRepository: AnimalRepository,
    private val inventarioRepository: InventarioRepository,
    private val sanidadRepository: SanidadRepository,
    private val calcular: CalcularCostoAnimalUseCase
) {
    operator fun invoke(): Flow<CostosDelHato> =
        combine(
            animalRepository.observarAnimales(),
            animalRepository.observarEstancias(),
            inventarioRepository.observarSuministros(),
            inventarioRepository.observarMovimientos(),
            inventarioRepository.observarDetallesCompraInsumo()
        ) { animales, estancias, suministros, movimientos, detallesCompra ->
            Documentos(
                animales = animales,
                estancias = estancias,
                suministros = suministros,
                movimientos = movimientos,
                referencia = promedioPorInsumo(detallesCompra)
            )
        }
            // `combine` solo tiene sobrecargas hasta cinco flujos, asi que los
            // dos de sanidad se encadenan despues.
            .combine(sanidadRepository.observarTratamientos()) { documentos, tratamientos ->
                documentos.copy(tratamientos = tratamientos)
            }
            .combine(sanidadRepository.observarDetalles()) { documentos, detalles ->
                calcular(
                    animales = documentos.animales,
                    estancias = documentos.estancias,
                    suministros = documentos.suministros,
                    tratamientos = documentos.tratamientos,
                    detallesTratamiento = detalles,
                    movimientos = documentos.movimientos,
                    costoReferenciaInsumo = documentos.referencia
                )
            }

    private data class Documentos(
        val animales: List<Animal>,
        val estancias: List<Estancia>,
        val suministros: List<Suministro>,
        val movimientos: List<MovimientoInventario>,
        val referencia: Map<String, Double>,
        val tratamientos: List<Tratamiento> = emptyList()
    )
}
