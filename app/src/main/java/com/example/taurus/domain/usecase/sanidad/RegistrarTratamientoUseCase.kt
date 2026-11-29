package com.example.taurus.domain.usecase.sanidad

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.SanidadRepository
import kotlinx.coroutines.flow.first

/**
 * Registra un tratamiento con los insumos aplicados.
 *
 * Calcula `fecha_fin_retiro_carne` a partir de los dias de retiro de los
 * insumos usados: manda el mas restrictivo, porque el animal no puede ir a
 * faena hasta que todos los productos hayan salido de su organismo. Es el dato
 * que protege la inocuidad de la carne, asi que se deriva aqui en vez de
 * pedirselo a quien captura el tratamiento.
 */
class RegistrarTratamientoUseCase(
    private val sanidadRepository: SanidadRepository,
    private val inventarioRepository: InventarioRepository
) {
    suspend operator fun invoke(
        tratamiento: Tratamiento,
        detalles: List<TratamientoDetalle>
    ): Resultado<String> {
        if (detalles.isEmpty()) {
            return Resultado.Error("Indica al menos un insumo aplicado")
        }
        if (detalles.any { (it.cantidadUsada ?: 0.0) < 0.0 }) {
            return Resultado.Error("La cantidad usada no puede ser negativa")
        }

        return try {
            val insumos = inventarioRepository.observarInsumos().first().associateBy { it.id }

            val desconocido = detalles.firstOrNull { it.idInsumo !in insumos }
            if (desconocido != null) {
                return Resultado.Error("Hay un insumo que ya no existe en el inventario")
            }

            val conRetiro = tratamiento.copy(
                fechaFinRetiroCarne = tratamiento.fechaFinRetiroCarne
                    ?: calcularFinDeRetiro(tratamiento, detalles, insumos)
            )

            Resultado.Exito(sanidadRepository.guardarTratamientoCompleto(conRetiro, detalles))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar el tratamiento", e)
        }
    }

    /** Fecha mas lejana entre los periodos de retiro de los insumos aplicados. */
    private fun calcularFinDeRetiro(
        tratamiento: Tratamiento,
        detalles: List<TratamientoDetalle>,
        insumos: Map<String, Insumo>
    ) = detalles
        .mapNotNull { insumos[it.idInsumo]?.diasRetiroCarne }
        .filter { it > 0 }
        .maxOrNull()
        ?.let { tratamiento.fecha.plusDays(it.toLong()) }
}
