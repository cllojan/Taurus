package com.example.taurus.domain.usecase.inventario

import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.TipoInsumo
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.InventarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Insumo de almacen con su existencia calculada y su tipo resuelto.
 *
 * El stock no es un atributo de `insumo`: es la suma con signo de sus
 * `movimiento_inventario`, que son el libro mayor del almacen. Se calcula aqui
 * y no en la pantalla para que compras, tratamientos y suministros den
 * siempre la misma cifra.
 */
data class InsumoConStock(
    val insumo: Insumo,
    val tipo: TipoInsumo?,
    val stock: Double
) {
    val nombre: String get() = insumo.nombre
    val unidad: String get() = insumo.unidadMedida

    /**
     * Un insumo es de sanidad si su tipo lo clasifica asi o si tiene periodo
     * de retiro en carne, que solo tienen los productos veterinarios.
     */
    val esSanidad: Boolean
        get() = tipo?.categoria?.equals("Sanidad", ignoreCase = true) == true ||
            insumo.diasRetiroCarne != null ||
            insumo.requiereReceta

    /**
     * Exige un minimo declarado mayor que cero, igual que `v_stock_insumo`.
     * Con el minimo en cero -- el valor por defecto -- todo insumo recien
     * creado salia en rojo sin que nadie hubiera dicho cuanto hay que tener.
     */
    val bajoMinimo: Boolean
        get() = insumo.stockMinimo?.let { it > 0.0 && stock <= it } == true

    /** Aviso temprano: queda poco margen sobre el minimo de reposicion. */
    val cercaDelMinimo: Boolean
        get() = insumo.stockMinimo?.let { stock > it && stock <= it * 1.5 } == true

    /**
     * Avance de la barra de nivel, de 0f a 1f.
     *
     * La referencia es el doble del minimo, de modo que el minimo cae justo a
     * media barra: asi se ve de un vistazo si se esta por encima o por debajo
     * sin leer la cifra.
     */
    val proporcion: Float
        get() {
            val minimo = insumo.stockMinimo
            if (minimo == null || minimo <= 0.0) return if (stock > 0.0) 1f else 0f
            return (stock / (minimo * 2)).coerceIn(0.0, 1.0).toFloat()
        }
}

class ObtenerInsumosConStockUseCase(
    private val inventarioRepository: InventarioRepository,
    private val catalogoRepository: CatalogoRepository
) {
    operator fun invoke(): Flow<List<InsumoConStock>> =
        combine(
            inventarioRepository.observarInsumos(),
            inventarioRepository.observarMovimientos(),
            catalogoRepository.observarTiposInsumo()
        ) { insumos, movimientos, tipos ->
            val tiposPorId = tipos.associateBy { it.id }
            val stockPorInsumo = movimientos
                .groupBy { it.idInsumo }
                .mapValues { (_, lista) -> lista.sumOf { it.cantidadConSigno } }

            insumos
                .filter { it.activo }
                .map { insumo ->
                    InsumoConStock(
                        insumo = insumo,
                        tipo = insumo.idTipoInsumo?.let { tiposPorId[it] },
                        stock = stockPorInsumo[insumo.id] ?: 0.0
                    )
                }
                // Lo que falta primero: en el corral se consulta para reponer.
                .sortedWith(compareByDescending<InsumoConStock> { it.bajoMinimo }.thenBy { it.nombre })
        }
}
