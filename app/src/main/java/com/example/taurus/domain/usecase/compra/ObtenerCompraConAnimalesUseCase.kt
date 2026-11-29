package com.example.taurus.domain.usecase.compra

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.TerceroRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Una compra con sus animales y el avance de la captura.
 *
 * Es el modelo de lectura del paso 2: dice cuantas fichas faltan por llenar,
 * que es el dato que permite retomar un lote a medio cargar sin tener que
 * revisarlo animal por animal.
 */
data class CompraConAnimales(
    val compra: Compra,
    val proveedor: Proveedor? = null,
    val animales: List<Animal> = emptyList()
) {
    val total: Int get() = animales.size

    val conPeso: Int get() = animales.count { it.pesoIngreso != null }

    val conPrecio: Int get() = animales.count { it.precioCompra != null }

    /** Falta peso o precio en al menos un animal. */
    val incompleta: Boolean get() = conPeso < total || conPrecio < total

    val pesoTotalKg: Double get() = animales.mapNotNull { it.pesoIngreso }.sum()

    val montoCapturado: Double get() = animales.mapNotNull { it.precioCompra }.sum()

    /**
     * Precio por kilo efectivo del lote. Es la cifra con la que se compara una
     * compra contra otra, y contra lo que pide el mercado.
     */
    val precioPorKgEfectivo: Double?
        get() = if (pesoTotalKg > 0.0 && montoCapturado > 0.0) {
            montoCapturado / pesoTotalKg
        } else {
            null
        }

    /** El precio se teclea por animal; en las otras modalidades es derivado. */
    val precioSeCaptura: Boolean
        get() = compra.modalidadPrecio == ModalidadPrecio.POR_ANIMAL

    val nombreProveedor: String get() = proveedor?.nombre ?: "Sin proveedor"
}

class ObtenerCompraConAnimalesUseCase(
    private val animalRepository: AnimalRepository,
    private val terceroRepository: TerceroRepository
) {
    operator fun invoke(idCompra: String): Flow<CompraConAnimales?> =
        combine(
            animalRepository.observarCompra(idCompra),
            animalRepository.observarAnimalesDeCompra(idCompra),
            terceroRepository.observarProveedores()
        ) { compra, animales, proveedores ->
            compra?.let {
                CompraConAnimales(
                    compra = it,
                    proveedor = it.idProveedor?.let { id -> proveedores.firstOrNull { p -> p.id == id } },
                    animales = animales
                )
            }
        }
}

/** Historial de compras, con su proveedor y su avance de captura resueltos. */
class ObtenerComprasUseCase(
    private val animalRepository: AnimalRepository,
    private val terceroRepository: TerceroRepository
) {
    operator fun invoke(): Flow<List<CompraConAnimales>> =
        combine(
            animalRepository.observarCompras(),
            animalRepository.observarAnimales(),
            terceroRepository.observarProveedores()
        ) { compras, animales, proveedores ->
            val porCompra = animales.groupBy { it.idCompra }
            val proveedorPorId = proveedores.associateBy { it.id }

            compras
                .filterNot { it.anulado }
                .sortedByDescending { it.fecha }
                .map { compra ->
                    CompraConAnimales(
                        compra = compra,
                        proveedor = compra.idProveedor?.let { proveedorPorId[it] },
                        animales = porCompra[compra.id].orEmpty().sortedBy { it.codigoInterno }
                    )
                }
        }
}
