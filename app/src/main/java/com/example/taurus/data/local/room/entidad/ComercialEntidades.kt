package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/*
 * Seccion 7 del modelo relacional: COMERCIAL Y COSTOS.
 */

@Entity(
    tableName = "venta",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id_cliente"],
            childColumns = ["id_cliente"],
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
        Index(value = ["id_cliente"]),
        Index(value = ["creado_por"]),
        Index(value = ["fecha"])
    ]
)
data class VentaEntity(
    @PrimaryKey @ColumnInfo(name = "id_venta") val idVenta: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_cliente") val idCliente: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "modalidad_precio") val modalidadPrecio: String?,
    @ColumnInfo(name = "cantidad_animales") val cantidadAnimales: Int?,
    @ColumnInfo(name = "peso_total") val pesoTotal: Double?,
    @ColumnInfo(name = "monto_total") val montoTotal: Double?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

/** Un animal se vende una sola vez: `id_animal` es clave candidata. */
@Entity(
    tableName = "venta_animal",
    foreignKeys = [
        ForeignKey(
            entity = VentaEntity::class,
            parentColumns = ["id_venta"],
            childColumns = ["id_venta"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["id_animal"],
            childColumns = ["id_animal"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_animal"], unique = true),
        Index(value = ["id_venta"])
    ]
)
data class VentaAnimalEntity(
    @PrimaryKey @ColumnInfo(name = "id_venta_animal") val idVentaAnimal: String,
    @ColumnInfo(name = "id_venta") val idVenta: String,
    @ColumnInfo(name = "id_animal") val idAnimal: String,
    @ColumnInfo(name = "peso_venta") val pesoVenta: Double?,
    @ColumnInfo(name = "metodo_peso") val metodoPeso: String?,
    @ColumnInfo(name = "precio_kg") val precioKg: Double?,
    @ColumnInfo(name = "subtotal") val subtotal: Double?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "costo",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = FincaEntity::class,
            parentColumns = ["id_finca"],
            childColumns = ["id_finca"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CategoriaCostoEntity::class,
            parentColumns = ["id_categoria_costo"],
            childColumns = ["id_categoria_costo"],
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
        Index(value = ["id_explotacion", "fecha"]),
        Index(value = ["id_finca"]),
        Index(value = ["id_categoria_costo"]),
        Index(value = ["creado_por"])
    ]
)
data class CostoEntity(
    @PrimaryKey @ColumnInfo(name = "id_costo") val idCosto: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_finca") val idFinca: String?,
    @ColumnInfo(name = "id_categoria_costo") val idCategoriaCosto: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "descripcion") val descripcion: String?,
    @ColumnInfo(name = "monto") val monto: Double,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)
