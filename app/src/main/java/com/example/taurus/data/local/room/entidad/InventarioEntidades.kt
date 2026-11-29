package com.example.taurus.data.local.room.entidad

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/*
 * Seccion 6 del modelo relacional: INSUMOS, INVENTARIO Y ALIMENTACION.
 */

@Entity(
    tableName = "insumo",
    foreignKeys = [
        ForeignKey(
            entity = ExplotacionEntity::class,
            parentColumns = ["id_explotacion"],
            childColumns = ["id_explotacion"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TipoInsumoEntity::class,
            parentColumns = ["id_tipo_insumo"],
            childColumns = ["id_tipo_insumo"],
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
        Index(value = ["id_tipo_insumo"]),
        Index(value = ["creado_por"])
    ]
)
data class InsumoEntity(
    @PrimaryKey @ColumnInfo(name = "id_insumo") val idInsumo: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_tipo_insumo") val idTipoInsumo: String?,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "principio_activo") val principioActivo: String?,
    @ColumnInfo(name = "unidad_medida") val unidadMedida: String,
    @ColumnInfo(name = "presentacion") val presentacion: String?,
    @ColumnInfo(name = "stock_minimo") val stockMinimo: Double?,
    @ColumnInfo(name = "dias_retiro_carne") val diasRetiroCarne: Int?,
    @ColumnInfo(name = "requiere_receta") val requiereReceta: Boolean,
    @ColumnInfo(name = "activo") val activo: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "compra_insumo",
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
        Index(value = ["creado_por"])
    ]
)
data class CompraInsumoEntity(
    @PrimaryKey @ColumnInfo(name = "id_compra_insumo") val idCompraInsumo: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_proveedor") val idProveedor: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "monto_total") val montoTotal: Double?,
    @ColumnInfo(name = "numero_factura") val numeroFactura: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

@Entity(
    tableName = "compra_insumo_detalle",
    foreignKeys = [
        ForeignKey(
            entity = CompraInsumoEntity::class,
            parentColumns = ["id_compra_insumo"],
            childColumns = ["id_compra_insumo"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InsumoEntity::class,
            parentColumns = ["id_insumo"],
            childColumns = ["id_insumo"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_compra_insumo", "id_insumo"], unique = true),
        Index(value = ["id_insumo"])
    ]
)
data class CompraInsumoDetalleEntity(
    @PrimaryKey
    @ColumnInfo(name = "id_compra_insumo_detalle") val idCompraInsumoDetalle: String,
    @ColumnInfo(name = "id_compra_insumo") val idCompraInsumo: String,
    @ColumnInfo(name = "id_insumo") val idInsumo: String,
    @ColumnInfo(name = "cantidad") val cantidad: Double,
    @ColumnInfo(name = "costo_unitario") val costoUnitario: Double?,
    @ColumnInfo(name = "lote_fabricante") val loteFabricante: String?,
    @ColumnInfo(name = "fecha_vencimiento") val fechaVencimiento: LocalDate?,
    @ColumnInfo(name = "subtotal") val subtotal: Double?,
    @Embedded val auditoria: AuditoriaEmbebida
)

/**
 * `suministro` se declara antes de `movimiento_inventario` solo por legibilidad:
 * el movimiento apunta a el, no al contrario.
 */
@Entity(
    tableName = "suministro",
    foreignKeys = [
        ForeignKey(
            entity = PotreroEntity::class,
            parentColumns = ["id_potrero"],
            childColumns = ["id_potrero"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = InsumoEntity::class,
            parentColumns = ["id_insumo"],
            childColumns = ["id_insumo"],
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
        Index(value = ["id_potrero"]),
        Index(value = ["id_insumo"]),
        Index(value = ["id_personal"]),
        Index(value = ["creado_por"]),
        Index(value = ["fecha"])
    ]
)
data class SuministroEntity(
    @PrimaryKey @ColumnInfo(name = "id_suministro") val idSuministro: String,
    @ColumnInfo(name = "id_potrero") val idPotrero: String,
    @ColumnInfo(name = "id_insumo") val idInsumo: String,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "cantidad") val cantidad: Double,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)

/**
 * Las tres claves ajenas de origen se borran con CASCADE: si desaparece el
 * documento que movio el stock, su asiento no debe quedar huerfano.
 */
@Entity(
    tableName = "movimiento_inventario",
    foreignKeys = [
        ForeignKey(
            entity = InsumoEntity::class,
            parentColumns = ["id_insumo"],
            childColumns = ["id_insumo"],
            onDelete = ForeignKey.RESTRICT
        ),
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
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["id_personal"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CompraInsumoDetalleEntity::class,
            parentColumns = ["id_compra_insumo_detalle"],
            childColumns = ["id_compra_insumo_detalle"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TratamientoDetalleEntity::class,
            parentColumns = ["id_tratamiento_detalle"],
            childColumns = ["id_tratamiento_detalle"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SuministroEntity::class,
            parentColumns = ["id_suministro"],
            childColumns = ["id_suministro"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonalEntity::class,
            parentColumns = ["id_personal"],
            childColumns = ["creado_por"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["id_insumo", "fecha"]),
        Index(value = ["id_explotacion"]),
        Index(value = ["id_finca"]),
        Index(value = ["id_personal"]),
        Index(value = ["id_compra_insumo_detalle"]),
        Index(value = ["id_tratamiento_detalle"]),
        Index(value = ["id_suministro"]),
        Index(value = ["creado_por"])
    ]
)
data class MovimientoInventarioEntity(
    @PrimaryKey @ColumnInfo(name = "id_movimiento") val idMovimiento: String,
    @ColumnInfo(name = "id_insumo") val idInsumo: String,
    @ColumnInfo(name = "id_explotacion") val idExplotacion: String,
    @ColumnInfo(name = "id_finca") val idFinca: String?,
    @ColumnInfo(name = "id_personal") val idPersonal: String?,
    @ColumnInfo(name = "fecha") val fecha: LocalDate,
    @ColumnInfo(name = "tipo") val tipo: String,
    @ColumnInfo(name = "cantidad") val cantidad: Double,
    @ColumnInfo(name = "costo_unitario") val costoUnitario: Double?,
    @ColumnInfo(name = "id_compra_insumo_detalle") val idCompraInsumoDetalle: String?,
    @ColumnInfo(name = "id_tratamiento_detalle") val idTratamientoDetalle: String?,
    @ColumnInfo(name = "id_suministro") val idSuministro: String?,
    @ColumnInfo(name = "observaciones") val observaciones: String?,
    @ColumnInfo(name = "anulado") val anulado: Boolean,
    @ColumnInfo(name = "creado_por") val creadoPor: String?,
    @Embedded val auditoria: AuditoriaEmbebida
)
