package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.LocalDate

/*
 * Seccion 5 de MODELO-RELACIONAL.md: SANIDAD.
 */

/**
 * `tratamiento`: cabecera de un tratamiento sanitario aplicado a un [Animal].
 *
 * [fechaFinRetiroCarne] es el dato critico para la inocuidad: hasta esa fecha
 * el animal no puede ir a faena. Se calcula a partir de los dias de retiro
 * (`insumo.dias_retiro_carne`) de los insumos usados en [TratamientoDetalle].
 */
data class Tratamiento(
    val id: String = nuevoId(),
    val idAnimal: String,
    val idEnfermedad: String? = null,
    val idPersonal: String? = null,
    val fecha: LocalDate,
    val motivo: String? = null,
    val sintomas: String? = null,
    val estado: EstadoTratamiento = EstadoTratamiento.EN_CURSO,
    val fechaFinRetiroCarne: LocalDate? = null,
    val observaciones: String? = null,
    val anulado: Boolean = false,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** El animal esta en periodo de retiro: no puede destinarse a consumo. */
    fun enPeriodoDeRetiro(hoy: LocalDate = LocalDate.now()): Boolean =
        !anulado && fechaFinRetiroCarne?.isAfter(hoy) == true
}

/**
 * `tratamiento_detalle`: cada insumo aplicado en un [Tratamiento], con su dosis
 * y la cantidad descontada del inventario.
 *
 * [cantidadUsada] esta en la unidad de medida del [Insumo] y es lo que genera
 * el [MovimientoInventario] de salida; [dosis] y [unidad] describen la
 * prescripcion tal como la indico el veterinario.
 */
data class TratamientoDetalle(
    val id: String = nuevoId(),
    val idTratamiento: String,
    val idInsumo: String,
    val dosis: Double? = null,
    val unidad: String? = null,
    val viaAplicacion: ViaAplicacion? = null,
    val cantidadUsada: Double? = null,
    val auditoria: Auditoria = Auditoria()
)
