package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.TratamientoDetalleEntity
import com.example.taurus.data.local.room.entidad.TratamientoEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Seccion 5 del modelo: sanidad. */
@Dao
interface SanidadDao {

    @Query(
        """
        SELECT t.* FROM tratamiento AS t
        INNER JOIN animal AS a ON a.id_animal = t.id_animal
        WHERE a.id_explotacion = :idExplotacion AND t.anulado = 0
        ORDER BY t.fecha DESC
        """
    )
    fun observarTratamientos(idExplotacion: String): Flow<List<TratamientoEntity>>

    @Query("SELECT * FROM tratamiento WHERE id_animal = :idAnimal AND anulado = 0 ORDER BY fecha DESC")
    fun observarTratamientosDeAnimal(idAnimal: String): Flow<List<TratamientoEntity>>

    /**
     * Animales que no pueden ir a faena porque su periodo de retiro en carne
     * aun no ha terminado.
     */
    /*
     * Devuelve QUIENES estan en retiro, no cuantos. El numero se saca contando
     * la lista, pero la lista permite ademas marcar cada animal en pantalla y
     * derivar "listo para venta" -- que un animal en retiro no puede estar,
     * aunque haya alcanzado su peso meta. Con solo el COUNT habia que hacer una
     * segunda consulta para lo mismo.
     *
     * La comparacion es estricta (`> :hoy`): el retiro termina EL DIA
     * `fecha_fin_retiro_carne`, igual que en fn_validar_retiro_venta y en la
     * vista v_animal_estado.
     */
    @Query(
        """
        SELECT DISTINCT t.id_animal FROM tratamiento AS t
        INNER JOIN animal AS a ON a.id_animal = t.id_animal
        WHERE a.id_explotacion = :idExplotacion
          AND t.anulado = 0
          AND t.fecha_fin_retiro_carne IS NOT NULL
          AND t.fecha_fin_retiro_carne > :hoy
        """
    )
    fun observarAnimalesEnRetiro(idExplotacion: String, hoy: LocalDate): Flow<List<String>>

    @Upsert
    suspend fun guardarTratamiento(tratamiento: TratamientoEntity)

    @Query("DELETE FROM tratamiento WHERE id_tratamiento = :id")
    suspend fun eliminarTratamiento(id: String)

    // --- tratamiento_detalle ---

    @Query("SELECT * FROM tratamiento_detalle WHERE id_tratamiento = :idTratamiento")
    fun observarDetallesDeTratamiento(idTratamiento: String): Flow<List<TratamientoDetalleEntity>>

    @Query(
        """
        SELECT td.* FROM tratamiento_detalle AS td
        INNER JOIN tratamiento AS t ON t.id_tratamiento = td.id_tratamiento
        INNER JOIN animal AS a ON a.id_animal = t.id_animal
        WHERE a.id_explotacion = :idExplotacion
        """
    )
    fun observarDetalles(idExplotacion: String): Flow<List<TratamientoDetalleEntity>>

    @Upsert
    suspend fun guardarDetalle(detalle: TratamientoDetalleEntity)

    @Query("DELETE FROM tratamiento_detalle WHERE id_tratamiento_detalle = :id")
    suspend fun eliminarDetalle(id: String)
}
