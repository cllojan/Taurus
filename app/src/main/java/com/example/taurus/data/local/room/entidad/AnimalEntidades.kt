package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/*
 * Seccion 4 del modelo relacional: ANIMALES Y TRAZABILIDAD.
 */

@Entity(
    tableName = "compra",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ProveedorEntity::class,
            parentColumns = ["id_proveedor"],
            childColumns = ["id_proveedor"],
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
        Index(value = ["id_explotacion"]),
        Index(value = ["id_proveedor"]),
        Index(value = ["creado_por"]),
        Index(value = ["fecha"])
    ]
)
data class CompraEntity(
    @PrimaryKey @ColumnInfo(name = "id_compra") val idCompra: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_proveedor") val idProveedor: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "modalidad_precio") val modalidadPrecio: String?,
    @ColumnInfo(name = "cantidad_animales") val cantidadAnimales: Int?,
    @ColumnInfo(name = "peso_total") val pesoTotal: Double?,
    @ColumnInfo(name = "monto_total") val montoTotal: Double?,
    @ColumnInfo(name = "precio_acordado_kg") val precioAcordadoKg: Double?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

/**
 * `id_madre` e `id_padre` son claves ajenas recursivas sobre esta misma tabla.
 * Se borran con SET NULL y no con RESTRICT: perder la ficha de un progenitor no
 * debe impedir borrarla ni invalidar a la cria, solo deja la genealogia abierta.
 *
 * El indice unico de `arete` aprovecha que SQLite considera distintos los NULL,
 * de modo que equivale a la clave candidata parcial del esquema (unico solo
 * cuando el arete esta presente).
 */
@Entity(
    tableName = "animal",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RazaEntity::class,
            parentColumns = ["id_raza"],
            childColumns = ["id_raza"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CompraEntity::class,
            parentColumns = ["id_compra"],
            childColumns = ["id_compra"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_madre"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_padre"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["creado_por"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_explotacion", "codigo_interno"], unique = true),
        Index(value = ["id_explotacion", "arete"], unique = true),
        Index(value = ["id_raza"]),
        Index(value = ["id_compra"]),
        Index(value = ["id_madre"]),
        Index(value = ["id_padre"]),
        Index(value = ["creado_por"]),
        Index(value = ["estado"])
    ]
)
data class AnimalEntity(
    @PrimaryKey @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "codigo_interno") val codigoInterno: String,
    @ColumnInfo(name = "arete") val arete: String?,
    @ColumnInfo(name = "marca") val marca: String?,
    @ColumnInfo(name = "apodo") val apodo: String?,
    @ColumnInfo(name = "chip") val chip: String?,
    @ColumnInfo(name = "id_raza") val idRaza: String?,
    @ColumnInfo(name = "id_compra") val idCompra: String?,
    @ColumnInfo(name = "id_madre") val idMadre: String?,
    @ColumnInfo(name = "id_padre") val idPadre: String?,
    @ColumnInfo(name = "sexo") val sexo: String,
    @ColumnInfo(name = "fecha_nacimiento") val fechaNacimiento: LocalDate?,
    @ColumnInfo(name = "edad_estimada_ingreso_meses") val edadEstimadaIngresoMeses: Int?,
    @ColumnInfo(name = "origen") val origen: String?,
    @ColumnInfo(name = "fecha_ingreso") val fechaIngreso: LocalDate,
    @ColumnInfo(name = "peso_ingreso") val pesoIngreso: Double?,
    @ColumnInfo(name = "precio_compra") val precioCompra: Double?,
    @ColumnInfo(name = "estado") val estado: String,
    @ColumnInfo(name = "fecha_salida") val fechaSalida: LocalDate?,
    @ColumnInfo(name = "motivo_salida") val motivoSalida: String?,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "estancia",
    foreignKeys = [
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PotreroEntity::class,
            parentColumns = ["id_potrero"],
            childColumns = ["id_potrero"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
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
        Index(value = ["id_animal"]),
        Index(value = ["id_potrero"]),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"]),
        Index(value = ["fecha_salida"])
    ]
)
data class EstanciaEntity(
    @PrimaryKey @ColumnInfo(name = "id_estancia") val idEstancia: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_potrero") val idPotrero: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha_entrada") val fechaEntrada: LocalDate,
    @ColumnInfo(name = "fecha_salida") val fechaSalida: LocalDate?,
    @ColumnInfo(name = "motivo") val motivo: String?,
    @ColumnInfo(name = "id_movimiento_grupo") val idMovimientoGrupo: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "pesaje",
    foreignKeys = [
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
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
        Index(value = ["id_animal", "fecha"], unique = true),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"])
    ]
)
data class PesajeEntity(
    @PrimaryKey @ColumnInfo(name = "id_pesaje") val idPesaje: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "peso_kg") val pesoKg: Double,
    @ColumnInfo(name = "metodo") val metodo: String?,
    @ColumnInfo(name = "condicion_corporal") val condicionCorporal: Double?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "evento_animal",
    foreignKeys = [
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TipoEventoEntity::class,
            parentColumns = ["id_tipo_evento"],
            childColumns = ["id_tipo_evento"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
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
        Index(value = ["id_animal"]),
        Index(value = ["id_tipo_evento"]),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"])
    ]
)
data class EventoAnimalEntity(
    @PrimaryKey @ColumnInfo(name = "id_evento") val idEvento: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_tipo_evento") val idTipoEvento: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "baja_animal",
    foreignKeys = [
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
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
        Index(value = ["id_animal"], unique = true),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"])
    ]
)
data class BajaAnimalEntity(
    @PrimaryKey @ColumnInfo(name = "id_baja") val idBaja: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "motivo") val motivo: String,
    @ColumnInfo(name = "causa_probable") val causaProbable: String?,
    @ColumnInfo(name = "peso_estimado") val pesoEstimado: Double?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)
