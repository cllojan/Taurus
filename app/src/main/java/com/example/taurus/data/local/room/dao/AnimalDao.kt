package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.AnimalEntity
import com.example.taurus.data.local.room.entidad.BajaAnimalEntity
import com.example.taurus.data.local.room.entidad.CompraEntity
import com.example.taurus.data.local.room.entidad.EstanciaEntity
import com.example.taurus.data.local.room.entidad.EventoAnimalEntity
import com.example.taurus.data.local.room.entidad.PesajeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Seccion 4 del modelo: animales y trazabilidad.
 *
 * Las consultas de pesaje y estancia excluyen las filas anuladas, porque una
 * fila anulada se conserva por auditoria pero no debe entrar en ningun calculo.
 */
@Dao
interface AnimalDao {

    // --- compra ---

    @Query("SELECT * FROM compra WHERE id_explotacion = :idExplotacion ORDER BY fecha DESC")
    fun observarCompras(idExplotacion: String): Flow<List<CompraEntity>>

    @Upsert
    suspend fun guardarCompra(compra: CompraEntity)

    @Query("DELETE FROM compra WHERE id_compra = :id")
    suspend fun eliminarCompra(id: String)

    @Query("SELECT * FROM compra WHERE id_compra = :id")
    fun observarCompra(id: String): Flow<CompraEntity?>

    // --- animal ---

    /** Animales que entraron con esa compra, en el orden en que se crearon. */
    @Query("SELECT * FROM animal WHERE id_compra = :idCompra ORDER BY codigo_interno")
    fun observarAnimalesDeCompra(idCompra: String): Flow<List<AnimalEntity>>

    /**
     * Ultimo codigo interno emitido con ese prefijo, para seguir la numeracion.
     *
     * Ordena por texto y no por numero, que es correcto porque el secuencial va
     * con ceros delante y ancho fijo (`A-2026-0009` < `A-2026-0010`). Si se
     * cambia el formato hay que revisar esto.
     */
    @Query(
        """
        SELECT codigo_interno FROM animal
        WHERE id_explotacion = :idExplotacion
          AND codigo_interno LIKE :prefijo || '%'
        ORDER BY codigo_interno DESC
        LIMIT 1
        """
    )
    suspend fun ultimoCodigoConPrefijo(idExplotacion: String, prefijo: String): String?

    @Query("SELECT * FROM animal WHERE id_explotacion = :idExplotacion ORDER BY codigo_interno")
    fun observarAnimales(idExplotacion: String): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animal WHERE id_animal = :id")
    fun observarAnimal(id: String): Flow<AnimalEntity?>

    @Query("SELECT * FROM animal WHERE id_animal = :id")
    suspend fun animalPorId(id: String): AnimalEntity?

    /** Animales con una estancia abierta en el potrero indicado. */
    @Query(
        """
        SELECT a.* FROM animal AS a
        INNER JOIN estancia AS e ON e.id_animal = a.id_animal
        WHERE e.id_potrero = :idPotrero AND e.fecha_salida IS NULL AND e.anulado = 0
        ORDER BY a.codigo_interno
        """
    )
    fun observarAnimalesDePotrero(idPotrero: String): Flow<List<AnimalEntity>>

    // `excluyendoId` es el propio animal cuando se esta editando, y nulo
    // cuando es un alta. El `IS NULL OR` es necesario: comparar con NULL en SQL
    // no da ni verdadero ni falso, asi que sin el la consulta no contaria nada
    // y todo codigo repetido pasaria.
    @Query(
        """
        SELECT COUNT(*) FROM animal
        WHERE id_explotacion = :idExplotacion
          AND codigo_interno = :codigoInterno
          AND (:excluyendoId IS NULL OR id_animal <> :excluyendoId)
        """
    )
    suspend fun contarPorCodigoInterno(
        idExplotacion: String,
        codigoInterno: String,
        excluyendoId: String?
    ): Int

    // El arete solo es unico entre los animales que SIGUEN EN EL HATO, igual
    // que el indice parcial del esquema de PostgreSQL. En la practica el arete
    // de un animal que se va vuelve a la caja y se reutiliza; si la app lo
    // bloqueara, rechazaria en el corral un alta que el servidor si acepta.
    @Query(
        """
        SELECT COUNT(*) FROM animal
        WHERE id_explotacion = :idExplotacion
          AND arete = :arete
          AND estado = 'activo'
          AND (:excluyendoId IS NULL OR id_animal <> :excluyendoId)
        """
    )
    suspend fun contarPorArete(idExplotacion: String, arete: String, excluyendoId: String?): Int

    @Upsert
    suspend fun guardarAnimal(animal: AnimalEntity)

    @Query("DELETE FROM animal WHERE id_animal = :id")
    suspend fun eliminarAnimal(id: String)

    // --- estancia ---

    @Query(
        """
        SELECT e.* FROM estancia AS e
        INNER JOIN animal AS a ON a.id_animal = e.id_animal
        WHERE a.id_explotacion = :idExplotacion AND e.anulado = 0
        ORDER BY e.fecha_entrada DESC
        """
    )
    fun observarEstancias(idExplotacion: String): Flow<List<EstanciaEntity>>

    @Query(
        """
        SELECT * FROM estancia
        WHERE id_animal = :idAnimal AND anulado = 0
        ORDER BY fecha_entrada DESC
        """
    )
    fun observarEstanciasDeAnimal(idAnimal: String): Flow<List<EstanciaEntity>>

    @Query(
        """
        SELECT * FROM estancia
        WHERE id_animal = :idAnimal AND fecha_salida IS NULL AND anulado = 0
        ORDER BY fecha_entrada DESC LIMIT 1
        """
    )
    suspend fun estanciaAbiertaDe(idAnimal: String): EstanciaEntity?

    @Upsert
    suspend fun guardarEstancia(estancia: EstanciaEntity)

    @Query("DELETE FROM estancia WHERE id_estancia = :id")
    suspend fun eliminarEstancia(id: String)

    // --- pesaje ---

    @Query(
        """
        SELECT p.* FROM pesaje AS p
        INNER JOIN animal AS a ON a.id_animal = p.id_animal
        WHERE a.id_explotacion = :idExplotacion AND p.anulado = 0
        ORDER BY p.fecha DESC
        """
    )
    fun observarPesajes(idExplotacion: String): Flow<List<PesajeEntity>>

    @Query("SELECT * FROM pesaje WHERE id_animal = :idAnimal AND anulado = 0 ORDER BY fecha DESC")
    fun observarPesajesDeAnimal(idAnimal: String): Flow<List<PesajeEntity>>

    @Query(
        """
        SELECT * FROM pesaje
        WHERE id_animal = :idAnimal AND fecha = :fecha
        LIMIT 1
        """
    )
    suspend fun pesajeDelDia(idAnimal: String, fecha: java.time.LocalDate): PesajeEntity?

    @Upsert
    suspend fun guardarPesaje(pesaje: PesajeEntity)

    @Query("DELETE FROM pesaje WHERE id_pesaje = :id")
    suspend fun eliminarPesaje(id: String)

    // --- evento_animal ---

    @Query(
        """
        SELECT ev.* FROM evento_animal AS ev
        INNER JOIN animal AS a ON a.id_animal = ev.id_animal
        WHERE a.id_explotacion = :idExplotacion
        ORDER BY ev.fecha DESC
        """
    )
    fun observarEventos(idExplotacion: String): Flow<List<EventoAnimalEntity>>

    @Query("SELECT * FROM evento_animal WHERE id_animal = :idAnimal ORDER BY fecha DESC")
    fun observarEventosDeAnimal(idAnimal: String): Flow<List<EventoAnimalEntity>>

    @Upsert
    suspend fun guardarEvento(evento: EventoAnimalEntity)

    @Query("DELETE FROM evento_animal WHERE id_evento = :id")
    suspend fun eliminarEvento(id: String)

    // --- baja_animal ---

    @Query(
        """
        SELECT b.* FROM baja_animal AS b
        INNER JOIN animal AS a ON a.id_animal = b.id_animal
        WHERE a.id_explotacion = :idExplotacion
        ORDER BY b.fecha DESC
        """
    )
    fun observarBajas(idExplotacion: String): Flow<List<BajaAnimalEntity>>

    @Query("SELECT * FROM baja_animal WHERE id_animal = :idAnimal LIMIT 1")
    suspend fun bajaDeAnimal(idAnimal: String): BajaAnimalEntity?

    @Upsert
    suspend fun guardarBaja(baja: BajaAnimalEntity)

    @Query("DELETE FROM baja_animal WHERE id_baja = :id")
    suspend fun eliminarBaja(id: String)
}
