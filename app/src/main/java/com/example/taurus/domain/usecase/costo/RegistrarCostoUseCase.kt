package com.example.taurus.domain.usecase.costo

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.CategoriaCosto
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ComercialRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Registra un gasto que **no** es de un animal en particular.
 *
 * El jornal del vaquero, la limpieza de potreros, el flete al matadero: gastos
 * de la operacion que no se pueden imputar a un animal concreto. Van a `costo`
 * con su categoria, y de ahi saldra el reparto cuando se calcule la
 * rentabilidad real de la ganaderia.
 *
 * `id_finca` es opcional a proposito: un jornal es de una finca, pero un flete
 * puede ser de la explotacion entera.
 */
class RegistrarCostoUseCase(
    private val comercialRepository: ComercialRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        idCategoriaCosto: String,
        fecha: LocalDate,
        monto: Double,
        descripcion: String? = null,
        idFinca: String? = null
    ): Resultado<String> {
        if (monto < 0.0) {
            return Resultado.Error("El monto no puede ser negativo")
        }
        if (monto == 0.0) {
            return Resultado.Error("Indica el monto del gasto")
        }
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha del gasto no puede estar en el futuro")
        }

        return try {
            val costo = Costo(
                idExplotacion = animalRepository.idExplotacionActiva(),
                idFinca = idFinca,
                idCategoriaCosto = idCategoriaCosto,
                fecha = fecha,
                descripcion = descripcion?.trim()?.takeIf { it.isNotBlank() },
                monto = monto
            )
            Resultado.Exito(comercialRepository.guardarCosto(costo))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar el gasto", e)
        }
    }
}

/** Gasto con su categoria y su finca ya resueltas, para la lista. */
data class CostoConDetalle(
    val costo: Costo,
    val categoria: CategoriaCosto? = null,
    val nombreFinca: String? = null
) {
    val nombreCategoria: String get() = categoria?.nombre ?: "Sin categoria"
}

/** Historial de gastos generales, lo mas reciente primero. */
class ObtenerCostosUseCase(
    private val comercialRepository: ComercialRepository,
    private val catalogoRepository: CatalogoRepository,
    private val explotacionRepository: ExplotacionRepository
) {
    operator fun invoke(): Flow<List<CostoConDetalle>> =
        combine(
            comercialRepository.observarCostos(),
            catalogoRepository.observarCategoriasCosto(),
            explotacionRepository.observarFincas()
        ) { costos, categorias, fincas ->
            val categoriaPorId = categorias.associateBy { it.id }
            val fincaPorId = fincas.associateBy { it.id }

            costos
                .filterNot { it.anulado }
                .sortedByDescending { it.fecha }
                .map { costo ->
                    CostoConDetalle(
                        costo = costo,
                        categoria = categoriaPorId[costo.idCategoriaCosto],
                        nombreFinca = costo.idFinca?.let { fincaPorId[it]?.nombre }
                    )
                }
        }
}
