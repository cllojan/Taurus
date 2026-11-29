package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.CostoEntity
import com.example.taurus.data.local.room.entidad.VentaAnimalEntity
import com.example.taurus.data.local.room.entidad.VentaEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Seccion 7 del modelo: comercial y costos. */
@Dao
interface ComercialDao {

    // --- venta ---

    @Query("SELECT * FROM venta WHERE id_explotacion = :idExplotacion AND anulado = 0 ORDER BY fecha DESC")
    fun observarVentas(idExplotacion: String): Flow<List<VentaEntity>>

    @Query("SELECT * FROM venta WHERE id_venta = :id")
    fun observarVenta(id: String): Flow<VentaEntity?>

    @Upsert
    suspend fun guardarVenta(venta: VentaEntity)

    @Query("DELETE FROM venta WHERE id_venta = :id")
    suspend fun eliminarVenta(id: String)

    // --- venta_animal ---

    @Query("SELECT * FROM venta_animal WHERE id_venta = :idVenta")
    fun observarAnimalesDeVenta(idVenta: String): Flow<List<VentaAnimalEntity>>

    @Query("SELECT * FROM venta_animal WHERE id_animal = :idAnimal LIMIT 1")
    suspend fun ventaDeAnimal(idAnimal: String): VentaAnimalEntity?

    @Query(
        """
        SELECT va.* FROM venta_animal AS va
        INNER JOIN venta AS v ON v.id_venta = va.id_venta
        WHERE v.id_explotacion = :idExplotacion AND v.anulado = 0
        """
    )
    fun observarDetallesVenta(idExplotacion: String): Flow<List<VentaAnimalEntity>>

    @Upsert
    suspend fun guardarVentaAnimal(detalle: VentaAnimalEntity)

    @Query("DELETE FROM venta_animal WHERE id_venta_animal = :id")
    suspend fun eliminarVentaAnimal(id: String)

    // --- costo ---

    @Query("SELECT * FROM costo WHERE id_explotacion = :idExplotacion AND anulado = 0 ORDER BY fecha DESC")
    fun observarCostos(idExplotacion: String): Flow<List<CostoEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(monto), 0.0) FROM costo
        WHERE id_explotacion = :idExplotacion AND anulado = 0 AND fecha >= :desde
        """
    )
    fun observarCostoTotalDesde(idExplotacion: String, desde: LocalDate): Flow<Double>

    @Upsert
    suspend fun guardarCosto(costo: CostoEntity)

    @Query("DELETE FROM costo WHERE id_costo = :id")
    suspend fun eliminarCosto(id: String)
}
