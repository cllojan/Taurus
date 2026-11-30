package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.CompraInsumoDetalleEntity
import com.example.taurus.data.local.room.entidad.CompraInsumoEntity
import com.example.taurus.data.local.room.entidad.InsumoEntity
import com.example.taurus.data.local.room.entidad.MovimientoInventarioEntity
import com.example.taurus.data.local.room.entidad.SuministroEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Seccion 6 del modelo: insumos, inventario y alimentacion.
 */
@Dao
interface InventarioDao {

    // --- insumo ---

    @Query("SELECT * FROM insumo WHERE id_explotacion = :idExplotacion ORDER BY nombre")
    fun observarInsumos(idExplotacion: String): Flow<List<InsumoEntity>>

    @Query("SELECT * FROM insumo WHERE id_insumo = :id")
    suspend fun insumoPorId(id: String): InsumoEntity?

    @Upsert
    suspend fun guardarInsumo(insumo: InsumoEntity)

    @Query("DELETE FROM insumo WHERE id_insumo = :id")
    suspend fun eliminarInsumo(id: String)

    // --- compra_insumo ---

    @Query("SELECT * FROM compra_insumo WHERE id_explotacion = :idExplotacion ORDER BY fecha DESC")
    fun observarComprasInsumo(idExplotacion: String): Flow<List<CompraInsumoEntity>>

    @Upsert
    suspend fun guardarCompraInsumo(compra: CompraInsumoEntity)

    @Query("DELETE FROM compra_insumo WHERE id_compra_insumo = :id")
    suspend fun eliminarCompraInsumo(id: String)

    @Query("SELECT * FROM compra_insumo_detalle WHERE id_compra_insumo = :idCompraInsumo")
    fun observarDetallesDeCompra(idCompraInsumo: String): Flow<List<CompraInsumoDetalleEntity>>

    /**
     * Todas las lineas de compra de la explotacion, para derivar el costo de
     * referencia de cada insumo.
     *
     * Excluye las facturas anuladas: una compra anulada no debe mover el
     * promedio con el que se valora lo que se gasto en los animales.
     */
    @Query(
        """
        SELECT d.* FROM compra_insumo_detalle AS d
        INNER JOIN compra_insumo AS c ON c.id_compra_insumo = d.id_compra_insumo
        WHERE c.id_explotacion = :idExplotacion AND c.anulado = 0
        """
    )
    fun observarDetallesCompraInsumo(
        idExplotacion: String
    ): Flow<List<CompraInsumoDetalleEntity>>

    /** Ultimo costo unitario conocido de un insumo, para valorar salidas. */
    @Query(
        """
        SELECT d.costo_unitario FROM compra_insumo_detalle AS d
        INNER JOIN compra_insumo AS c ON c.id_compra_insumo = d.id_compra_insumo
        WHERE d.id_insumo = :idInsumo AND c.anulado = 0 AND d.costo_unitario IS NOT NULL
        ORDER BY c.fecha DESC LIMIT 1
        """
    )
    suspend fun ultimoCostoUnitario(idInsumo: String): Double?

    @Upsert
    suspend fun guardarDetalleCompraInsumo(detalle: CompraInsumoDetalleEntity)

    @Query("DELETE FROM compra_insumo_detalle WHERE id_compra_insumo_detalle = :id")
    suspend fun eliminarDetalleCompraInsumo(id: String)

    // --- movimiento_inventario ---

    @Query(
        """
        SELECT * FROM movimiento_inventario
        WHERE id_explotacion = :idExplotacion AND anulado = 0
        ORDER BY fecha DESC
        """
    )
    fun observarMovimientos(idExplotacion: String): Flow<List<MovimientoInventarioEntity>>

    @Query(
        """
        SELECT * FROM movimiento_inventario
        WHERE id_insumo = :idInsumo AND anulado = 0
        ORDER BY fecha DESC
        """
    )
    fun observarMovimientosDeInsumo(idInsumo: String): Flow<List<MovimientoInventarioEntity>>

    /**
     * Stock actual de un insumo: el saldo del libro de movimientos. Las
     * entradas y los ajustes suman, las salidas restan.
     *
     * Los literales son los de `tipo_movimiento` en PostgreSQL, en minuscula, y
     * tienen que coincidir con [TipoMovimiento.valor]. Es la pareja mas fragil
     * del proyecto: aqui los compara SQLite dentro de una cadena de texto, asi
     * que si divergen el compilador no dice nada y el `CASE` se va por el
     * `ELSE` -- cada entrada contaria como salida y el stock saldria negativo.
     * El `CASE` replica el de `v_stock_insumo` y el de `fn_validar_stock`.
     */
    @Query(
        """
        SELECT COALESCE(SUM(
            CASE WHEN tipo IN ('entrada', 'ajuste') THEN cantidad ELSE -cantidad END
        ), 0.0)
        FROM movimiento_inventario
        WHERE id_insumo = :idInsumo AND anulado = 0
        """
    )
    fun observarStock(idInsumo: String): Flow<Double>

    @Upsert
    suspend fun guardarMovimiento(movimiento: MovimientoInventarioEntity)

    @Query("DELETE FROM movimiento_inventario WHERE id_movimiento = :id")
    suspend fun eliminarMovimiento(id: String)

    // --- suministro ---

    @Query(
        """
        SELECT s.* FROM suministro AS s
        INNER JOIN potrero AS p ON p.id_potrero = s.id_potrero
        INNER JOIN finca AS f ON f.id_finca = p.id_finca
        WHERE f.id_explotacion = :idExplotacion AND s.anulado = 0
        ORDER BY s.fecha DESC
        """
    )
    fun observarSuministros(idExplotacion: String): Flow<List<SuministroEntity>>

    @Query("SELECT * FROM suministro WHERE id_potrero = :idPotrero AND anulado = 0 ORDER BY fecha DESC")
    fun observarSuministrosDePotrero(idPotrero: String): Flow<List<SuministroEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(m.cantidad * COALESCE(m.costo_unitario, 0.0)), 0.0)
        FROM movimiento_inventario AS m
        INNER JOIN suministro AS s ON s.id_suministro = m.id_suministro
        INNER JOIN potrero AS p ON p.id_potrero = s.id_potrero
        INNER JOIN finca AS f ON f.id_finca = p.id_finca
        WHERE f.id_explotacion = :idExplotacion
          AND m.anulado = 0
          AND m.fecha >= :desde
        """
    )
    fun observarCostoSuministrosDesde(idExplotacion: String, desde: LocalDate): Flow<Double>

    @Upsert
    suspend fun guardarSuministro(suministro: SuministroEntity)

    @Query("DELETE FROM suministro WHERE id_suministro = :id")
    suspend fun eliminarSuministro(id: String)
}
