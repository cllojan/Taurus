package com.example.taurus.domain.usecase.sanidad

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.SanidadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/** Insumo aplicado en un tratamiento, con el producto ya resuelto. */
data class InsumoAplicado(
    val detalle: TratamientoDetalle,
    val insumo: Insumo?
) {
    val nombreInsumo: String get() = insumo?.nombre ?: "Insumo eliminado"
}

/**
 * Tratamiento con todo lo que la pantalla de sanidad necesita mostrar: el
 * animal, la enfermedad del catalogo y los insumos aplicados.
 */
data class TratamientoDetallado(
    val tratamiento: Tratamiento,
    val animal: Animal?,
    val enfermedad: Enfermedad?,
    val insumosAplicados: List<InsumoAplicado>
) {
    fun enRetiro(hoy: LocalDate = LocalDate.now()): Boolean = tratamiento.enPeriodoDeRetiro(hoy)

    val nombreEnfermedad: String get() = enfermedad?.nombre ?: tratamiento.motivo ?: "Sin diagnostico"
}

class ObtenerTratamientosUseCase(
    private val sanidadRepository: SanidadRepository,
    private val animalRepository: AnimalRepository,
    private val catalogoRepository: CatalogoRepository,
    private val inventarioRepository: InventarioRepository
) {
    operator fun invoke(): Flow<List<TratamientoDetallado>> =
        combine(
            sanidadRepository.observarTratamientos(),
            sanidadRepository.observarDetalles(),
            animalRepository.observarAnimales(),
            catalogoRepository.observarEnfermedades(),
            inventarioRepository.observarInsumos()
        ) { tratamientos, detalles, animales, enfermedades, insumos ->
            val animalesPorId = animales.associateBy { it.id }
            val enfermedadesPorId = enfermedades.associateBy { it.id }
            val insumosPorId = insumos.associateBy { it.id }
            val detallesPorTratamiento = detalles.groupBy { it.idTratamiento }

            tratamientos
                .sortedByDescending { it.fecha }
                .map { tratamiento ->
                    TratamientoDetallado(
                        tratamiento = tratamiento,
                        animal = animalesPorId[tratamiento.idAnimal],
                        enfermedad = tratamiento.idEnfermedad?.let { enfermedadesPorId[it] },
                        insumosAplicados = detallesPorTratamiento[tratamiento.id]
                            .orEmpty()
                            .map { InsumoAplicado(it, insumosPorId[it.idInsumo]) }
                    )
                }
        }
}
