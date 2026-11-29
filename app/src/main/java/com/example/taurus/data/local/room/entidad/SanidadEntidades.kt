package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/*
 * Seccion 5 del modelo relacional: SANIDAD.
 */

@Entity(
    tableName = "tratamiento",
    foreignKeys = [
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EnfermedadEntity::class,
            parentColumns = ["id_enfermedad"],
            childColumns = ["id_enfermedad"],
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
        Index(value = ["id_enfermedad"]),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"]),
        // El tablero consulta "animales en periodo de retiro" por esta columna.
        Index(value = ["fecha_fin_retiro_carne"])
    ]
)
data class TratamientoEntity(
    @PrimaryKey @ColumnInfo(name = "id_tratamiento") val idTratamiento: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "id_enfermedad") val idEnfermedad: String?,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "motivo") val motivo: String?,
    @ColumnInfo(name = "sintomas") val sintomas: String?,
    @ColumnInfo(name = "estado") val estado: String,
    @ColumnInfo(name = "fecha_fin_retiro_carne") val fechaFinRetiroCarne: LocalDate?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

/** Detalle de una cabecera: se borra con ella (CASCADE). */
@Entity(
    tableName = "tratamiento_detalle",
    foreignKeys = [
        ForeignKey(
            entity = TratamientoEntity::class,
            parentColumns = ["id_tratamiento"],
            childColumns = ["id_tratamiento"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InsumoEntity::class,
            parentColumns = ["id_insumo"],
            childColumns = ["id_insumo"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["id_tratamiento"]), Index(value = ["id_insumo"])]
)
data class TratamientoDetalleEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_tratamiento_detalle") val idTratamientoDetalle: String,
    @ColumnInfo(name = "id_tratamiento") val idTratamiento: String,
    @ColumnInfo(name = "id_insumo") val idInsumo: String,
    @ColumnInfo(name = "dosis") val dosis: Double?,
    @ColumnInfo(name = "unidad") val unidad: String?,
    @ColumnInfo(name = "via_aplicacion") val viaAplicacion: String?,
    @ColumnInfo(name = "cantidad_usada") val cantidadUsada: Double?,
    @Embedded val auditoria: AuditoriaEmbebida
)
