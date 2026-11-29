package com.example.taurus.data.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.taurus.data.local.room.entidad.ExplotacionEntity
import com.example.taurus.data.local.room.entidad.FincaEntity
import com.example.taurus.data.local.room.entidad.PersonalEntity
import com.example.taurus.data.local.room.entidad.PotreroEntity
import com.example.taurus.data.local.room.entidad.RolEntity
import com.example.taurus.data.local.room.entidad.TipoFincaEntity
import com.example.taurus.data.local.room.entidad.UsuarioEntity
import kotlinx.coroutines.flow.Flow

/**
 * Seccion 1 del modelo: estructura de la explotacion.
 *
 * `@Upsert` inserta cuando la clave primaria vale 0 y actualiza en caso
 * contrario, asi que vale para crear y para editar; devuelve el id asignado.
 */
@Dao
interface EstructuraDao {

    // --- explotacion ---

    @Query("SELECT * FROM explotacion ORDER BY nombre")
    fun observarExplotaciones(): Flow<List<ExplotacionEntity>>

    @Query("SELECT * FROM explotacion WHERE id_explotacion = :id")
    fun observarExplotacion(id: String): Flow<ExplotacionEntity?>

    @Query("SELECT * FROM explotacion ORDER BY id_explotacion LIMIT 1")
    suspend fun primeraExplotacion(): ExplotacionEntity?

    @Upsert
    suspend fun guardarExplotacion(explotacion: ExplotacionEntity)

    @Query("DELETE FROM explotacion WHERE id_explotacion = :id")
    suspend fun eliminarExplotacion(id: String)

    // --- tipo_finca ---

    @Query(
        """
        SELECT * FROM tipo_finca
        WHERE id_explotacion = :idExplotacion OR id_explotacion IS NULL
        ORDER BY nombre
        """
    )
    fun observarTiposFinca(idExplotacion: String): Flow<List<TipoFincaEntity>>

    @Upsert
    suspend fun guardarTipoFinca(tipoFinca: TipoFincaEntity)

    @Query("DELETE FROM tipo_finca WHERE id_tipo_finca = :id")
    suspend fun eliminarTipoFinca(id: String)

    // --- finca ---

    @Query("SELECT * FROM finca WHERE id_explotacion = :idExplotacion ORDER BY nombre")
    fun observarFincas(idExplotacion: String): Flow<List<FincaEntity>>

    @Query("SELECT * FROM finca WHERE id_finca = :id")
    fun observarFinca(id: String): Flow<FincaEntity?>

    @Upsert
    suspend fun guardarFinca(finca: FincaEntity)

    @Query("DELETE FROM finca WHERE id_finca = :id")
    suspend fun eliminarFinca(id: String)

    // --- potrero ---

    /** Potreros de todas las fincas de una explotacion. */
    @Query(
        """
        SELECT p.* FROM potrero AS p
        INNER JOIN finca AS f ON f.id_finca = p.id_finca
        WHERE f.id_explotacion = :idExplotacion
        ORDER BY p.nombre
        """
    )
    fun observarPotreros(idExplotacion: String): Flow<List<PotreroEntity>>

    @Query("SELECT * FROM potrero WHERE id_finca = :idFinca ORDER BY nombre")
    fun observarPotrerosDeFinca(idFinca: String): Flow<List<PotreroEntity>>

    @Upsert
    suspend fun guardarPotrero(potrero: PotreroEntity)

    @Query("DELETE FROM potrero WHERE id_potrero = :id")
    suspend fun eliminarPotrero(id: String)

    // --- personal / rol / usuario ---

    @Query("SELECT * FROM personal WHERE id_explotacion = :idExplotacion ORDER BY apellidos, nombres")
    fun observarPersonal(idExplotacion: String): Flow<List<PersonalEntity>>

    @Query("SELECT * FROM personal WHERE id_personal = :id")
    fun observarPersona(id: String): Flow<PersonalEntity?>

    @Upsert
    suspend fun guardarPersonal(personal: PersonalEntity)

    @Query("DELETE FROM personal WHERE id_personal = :id")
    suspend fun eliminarPersonal(id: String)

    @Query("SELECT * FROM rol ORDER BY nombre")
    fun observarRoles(): Flow<List<RolEntity>>

    @Upsert
    suspend fun guardarRol(rol: RolEntity)

    @Query("DELETE FROM rol WHERE id_rol = :id")
    suspend fun eliminarRol(id: String)

    @Query("SELECT * FROM usuario WHERE username = :username LIMIT 1")
    suspend fun usuarioPorNombre(username: String): UsuarioEntity?

    @Query("SELECT * FROM usuario WHERE id_personal = :idPersonal LIMIT 1")
    fun observarUsuarioDePersona(idPersonal: String): Flow<UsuarioEntity?>

    @Upsert
    suspend fun guardarUsuario(usuario: UsuarioEntity)

    @Query("DELETE FROM usuario WHERE id_usuario = :id")
    suspend fun eliminarUsuario(id: String)
}
