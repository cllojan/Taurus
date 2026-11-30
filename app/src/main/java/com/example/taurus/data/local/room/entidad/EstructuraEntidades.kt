package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/*
 * Seccion 1 del modelo relacional: ESTRUCTURA Y SEGURIDAD.
 *
 * Criterios de toda la capa:
 * - Una entidad por relacion, con el nombre de tabla y de columna del esquema
 *   de PostgreSQL, para que SQLite y Postgres tengan el mismo diccionario.
 * - Las claves ajenas se declaran con `foreignKeys` y se indexan: SQLite exige
 *   el indice para que el borrado del padre no haga un barrido de tabla.
 * - Borrado: RESTRICT hacia padres y catalogos (no se pierde historico en
 *   silencio) y CASCADE solo de una cabecera a su detalle.
 * - Los atributos de dominio cerrado (sexo, estado, tipo...) se guardan como
 *   TEXT igual que en el esquema; el enum aparece al mapear a dominio.
 */

@Entity(
    tableName = "explotacion",
    indices = [Index(value = ["ruc"], unique = true)]
)
data class ExplotacionEntity(
    @PrimaryKey @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "propietario") val propietario: String?,
    @ColumnInfo(name = "ruc") val ruc: String?,
    @ColumnInfo(name = "ubicacion") val ubicacion: String?,
    @ColumnInfo(name = "peso_meta_kg") val pesoMetaKg: Double?,
    @ColumnInfo(name = "unidad_peso") val unidadPeso: String,
    @Embedded val auditoria: AuditoriaEmbebida
)

/**
 * La clave candidata real es parcial: `nombre` cuando `id_explotacion` es nulo y
 * `(id_explotacion, nombre)` cuando no lo es. SQLite trata cada NULL como
 * distinto, asi que el indice unico de abajo solo cubre el segundo caso; la
 * unicidad de los tipos globales la valida el caso de uso.
 */
@Entity(
    tableName = "tipo_finca",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["creado_por"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_explotacion", "nombre"], unique = true),
        Index(value = ["creado_por"])
    ]
)
data class TipoFincaEntity(
    @PrimaryKey @ColumnInfo(name = "id_tipo_finca") val idTipoFinca: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "descripcion") val descripcion: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "finca",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TipoFincaEntity::class,
            parentColumns = ["id_tipo_finca"],
            childColumns = ["id_tipo_finca"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["creado_por"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_explotacion", "nombre"], unique = true),
        Index(value = ["id_tipo_finca"]),
        Index(value = ["creado_por"])
    ]
)
data class FincaEntity(
    @PrimaryKey @ColumnInfo(name = "id_finca") val idFinca: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_tipo_finca") val idTipoFinca: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "ubicacion") val ubicacion: String?,
    @ColumnInfo(name = "area_ha") val areaHa: Double?,
    @ColumnInfo(name = "activa") val activa: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "potrero",
    foreignKeys = [
        ForeignKey(
            entity = FincaEntity::class,
            parentColumns = ["id_finca"],
            childColumns = ["id_finca"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["creado_por"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_finca", "nombre"], unique = true),
        Index(value = ["creado_por"])
    ]
)
data class PotreroEntity(
    @PrimaryKey @ColumnInfo(name = "id_potrero") val idPotrero: String,
    @ColumnInfo(name = "id_finca") val idFinca: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "area_ha") val areaHa: Double?,
    @ColumnInfo(name = "tipo_pasto") val tipoPasto: String?,
    @ColumnInfo(name = "capacidad_animales") val capacidadAnimales: Int?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "personal",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["id_explotacion", "cedula"], unique = true)]
)
data class PersonalEntity(
    @PrimaryKey @ColumnInfo(name = "id_personal") val idPersonal: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "cedula") val cedula: String,
    @ColumnInfo(name = "nombres") val nombres: String,
    @ColumnInfo(name = "apellidos") val apellidos: String,
    @ColumnInfo(name = "tipo") val tipo: String?,
    @ColumnInfo(name = "registro_profesional") val registroProfesional: String?,
    @ColumnInfo(name = "telefono") val telefono: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "rol",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class RolEntity(
    @PrimaryKey @ColumnInfo(name = "id_rol") val idRol: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "descripcion") val descripcion: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "usuario",
    foreignKeys = [
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RolEntity::class,
            parentColumns = ["id_rol"],
            childColumns = ["id_rol"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_personal"], unique = true),
        Index(value = ["username"], unique = true),
        Index(value = ["id_rol"])
    ]
)
data class UsuarioEntity(
    @PrimaryKey @ColumnInfo(name = "id_usuario") val idUsuario: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String,
    @ColumnInfo(name = "id_rol") val idRol: String,
    @ColumnInfo(name = "username") val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "ultimo_acceso") val ultimoAcceso: Instant?,
    @Embedded val auditoria: AuditoriaEmbebida
)
