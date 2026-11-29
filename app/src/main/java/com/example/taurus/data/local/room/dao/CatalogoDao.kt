package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.CategoriaAnimalEntity
import com.example.taurus.data.local.room.entidad.CategoriaCostoEntity
import com.example.taurus.data.local.room.entidad.ClienteEntity
import com.example.taurus.data.local.room.entidad.EnfermedadEntity
import com.example.taurus.data.local.room.entidad.ProveedorEntity
import com.example.taurus.data.local.room.entidad.RazaEntity
import com.example.taurus.data.local.room.entidad.TipoEventoEntity
import com.example.taurus.data.local.room.entidad.TipoInsumoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Secciones 2 y 3 del modelo: catalogos y terceros.
 *
 * Los catalogos con `id_explotacion` nulable devuelven tanto las filas globales
 * (nulo) como las propias de la explotacion consultada.
 */
@Dao
interface CatalogoDao {

    // --- raza ---

    @Query(
        """
        SELECT * FROM raza
        WHERE id_explotacion = :idExplotacion OR id_explotacion IS NULL
        ORDER BY nombre
        """
    )
    fun observarRazas(idExplotacion: String): Flow<List<RazaEntity>>

    @Upsert
    suspend fun guardarRaza(raza: RazaEntity)

    @Query("DELETE FROM raza WHERE id_raza = :id")
    suspend fun eliminarRaza(id: String)

    // --- categoria_animal ---

    @Query(
        """
        SELECT * FROM categoria_animal
        WHERE id_explotacion = :idExplotacion OR id_explotacion IS NULL
        ORDER BY edad_min_meses, nombre
        """
    )
    fun observarCategoriasAnimal(idExplotacion: String): Flow<List<CategoriaAnimalEntity>>

    @Upsert
    suspend fun guardarCategoriaAnimal(categoria: CategoriaAnimalEntity)

    @Query("DELETE FROM categoria_animal WHERE id_categoria = :id")
    suspend fun eliminarCategoriaAnimal(id: String)

    // --- tipo_evento ---

    @Query(
        """
        SELECT * FROM tipo_evento
        WHERE id_explotacion = :idExplotacion OR id_explotacion IS NULL
        ORDER BY nombre
        """
    )
    fun observarTiposEvento(idExplotacion: String): Flow<List<TipoEventoEntity>>

    @Upsert
    suspend fun guardarTipoEvento(tipoEvento: TipoEventoEntity)

    @Query("DELETE FROM tipo_evento WHERE id_tipo_evento = :id")
    suspend fun eliminarTipoEvento(id: String)

    // --- enfermedad ---

    @Query("SELECT * FROM enfermedad ORDER BY nombre")
    fun observarEnfermedades(): Flow<List<EnfermedadEntity>>

    @Upsert
    suspend fun guardarEnfermedad(enfermedad: EnfermedadEntity)

    @Query("DELETE FROM enfermedad WHERE id_enfermedad = :id")
    suspend fun eliminarEnfermedad(id: String)

    // --- tipo_insumo ---

    @Query("SELECT * FROM tipo_insumo ORDER BY nombre")
    fun observarTiposInsumo(): Flow<List<TipoInsumoEntity>>

    @Upsert
    suspend fun guardarTipoInsumo(tipoInsumo: TipoInsumoEntity)

    @Query("DELETE FROM tipo_insumo WHERE id_tipo_insumo = :id")
    suspend fun eliminarTipoInsumo(id: String)

    // --- categoria_costo ---

    @Query("SELECT * FROM categoria_costo ORDER BY nombre")
    fun observarCategoriasCosto(): Flow<List<CategoriaCostoEntity>>

    @Upsert
    suspend fun guardarCategoriaCosto(categoria: CategoriaCostoEntity)

    @Query("DELETE FROM categoria_costo WHERE id_categoria_costo = :id")
    suspend fun eliminarCategoriaCosto(id: String)

    // --- proveedor ---

    @Query("SELECT * FROM proveedor WHERE id_explotacion = :idExplotacion ORDER BY nombre")
    fun observarProveedores(idExplotacion: String): Flow<List<ProveedorEntity>>

    @Upsert
    suspend fun guardarProveedor(proveedor: ProveedorEntity)

    @Query("DELETE FROM proveedor WHERE id_proveedor = :id")
    suspend fun eliminarProveedor(id: String)

    // --- cliente ---

    @Query("SELECT * FROM cliente WHERE id_explotacion = :idExplotacion ORDER BY nombre")
    fun observarClientes(idExplotacion: String): Flow<List<ClienteEntity>>

    @Upsert
    suspend fun guardarCliente(cliente: ClienteEntity)

    @Query("DELETE FROM cliente WHERE id_cliente = :id")
    suspend fun eliminarCliente(id: String)
}
