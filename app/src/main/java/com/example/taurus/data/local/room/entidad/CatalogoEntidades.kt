package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Secciones 2 y 3 del modelo relacional: CATALOGOS y TERCEROS.
 *
 * Los catalogos con `id_explotacion` nulable admiten filas globales del sistema
 * (nulo) y filas propias de una explotacion. En esos tres casos el esquema no
 * declara clave candidata, asi que aqui tampoco hay indice unico: solo el
 * indice de la clave ajena.
 */

@Entity(
    tableName = "raza",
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
    indices = [Index(value = ["id_explotacion"]), Index(value = ["creado_por"])]
)
data class RazaEntity(
    @PrimaryKey @ColumnInfo(name = "id_raza") val idRaza: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "origen") val origen: String?,
    @ColumnInfo(name = "aptitud") val aptitud: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "categoria_animal",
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
    indices = [Index(value = ["id_explotacion"]), Index(value = ["creado_por"])]
)
data class CategoriaAnimalEntity(
    @PrimaryKey @ColumnInfo(name = "id_categoria") val idCategoria: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "sexo") val sexo: String?,
    @ColumnInfo(name = "edad_min_meses") val edadMinMeses: Int?,
    @ColumnInfo(name = "edad_max_meses") val edadMaxMeses: Int?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "tipo_evento",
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
    indices = [Index(value = ["id_explotacion"]), Index(value = ["creado_por"])]
)
data class TipoEventoEntity(
    @PrimaryKey @ColumnInfo(name = "id_tipo_evento") val idTipoEvento: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "descripcion") val descripcion: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "enfermedad",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class EnfermedadEntity(
    @PrimaryKey @ColumnInfo(name = "id_enfermedad") val idEnfermedad: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "tipo") val tipo: String?,
    @ColumnInfo(name = "es_notificable") val esNotificable: Boolean,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "tipo_insumo",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class TipoInsumoEntity(
    @PrimaryKey @ColumnInfo(name = "id_tipo_insumo") val idTipoInsumo: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "categoria") val categoria: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "categoria_costo",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class CategoriaCostoEntity(
    @PrimaryKey @ColumnInfo(name = "id_categoria_costo") val idCategoriaCosto: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "tipo") val tipo: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "proveedor",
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
    indices = [Index(value = ["id_explotacion"]), Index(value = ["creado_por"])]
)
data class ProveedorEntity(
    @PrimaryKey @ColumnInfo(name = "id_proveedor") val idProveedor: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "ruc") val ruc: String?,
    @ColumnInfo(name = "tipo") val tipo: String?,
    @ColumnInfo(name = "telefono") val telefono: String?,
    @ColumnInfo(name = "ubicacion") val ubicacion: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "cliente",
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
    indices = [Index(value = ["id_explotacion"]), Index(value = ["creado_por"])]
)
data class ClienteEntity(
    @PrimaryKey @ColumnInfo(name = "id_cliente") val idCliente: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "ruc") val ruc: String?,
    @ColumnInfo(name = "tipo") val tipo: String?,
    @ColumnInfo(name = "telefono") val telefono: String?,
    @ColumnInfo(name = "ubicacion") val ubicacion: String?,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)
