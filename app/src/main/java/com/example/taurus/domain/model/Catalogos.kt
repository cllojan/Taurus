package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId

/*
 * Seccion 2 de MODELO-RELACIONAL.md: CATALOGOS.
 *
 * Los catalogos con `id_explotacion` nulable ([Raza], [CategoriaAnimal],
 * [TipoEvento]) admiten filas globales del sistema y filas propias de una
 * explotacion. [Enfermedad], [TipoInsumo] y [CategoriaCosto] son siempre
 * globales: su clave candidata es el nombre.
 */

/** `raza`: catalogo de razas. */
data class Raza(
    val id: String = nuevoId(),
    val idExplotacion: String? = null,
    val nombre: String,
    val origen: String? = null,
    val aptitud: AptitudRaza? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    val esGlobal: Boolean get() = idExplotacion == null
}

/**
 * `categoria_animal`: clasificacion por sexo y rango de edad (ternero, novillo,
 * vaca...). [edadMinMeses] y [edadMaxMeses] delimitan el rango; un extremo nulo
 * significa abierto por ese lado.
 */
data class CategoriaAnimal(
    val id: String = nuevoId(),
    val idExplotacion: String? = null,
    val nombre: String,
    val sexo: Sexo? = null,
    val edadMinMeses: Int? = null,
    val edadMaxMeses: Int? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /** Indica si un animal de [edadMeses] y [sexoAnimal] cae en esta categoria. */
    fun incluye(edadMeses: Long?, sexoAnimal: Sexo?): Boolean {
        if (sexo != null && sexoAnimal != sexo) return false
        if (edadMeses == null) return edadMinMeses == null && edadMaxMeses == null
        if (edadMinMeses != null && edadMeses < edadMinMeses) return false
        if (edadMaxMeses != null && edadMeses > edadMaxMeses) return false
        return true
    }
}

/** `tipo_evento`: catalogo de eventos de manejo que se registran sobre un animal. */
data class TipoEvento(
    val id: String = nuevoId(),
    val idExplotacion: String? = null,
    val nombre: String,
    val descripcion: String? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    val esGlobal: Boolean get() = idExplotacion == null
}

/**
 * `enfermedad`: catalogo sanitario global. Clave candidata: [nombre].
 * [esNotificable] marca las enfermedades de declaracion obligatoria.
 */
data class Enfermedad(
    val id: String = nuevoId(),
    val nombre: String,
    val tipo: String? = null,
    val esNotificable: Boolean = false,
    val activo: Boolean = true,
    val auditoria: Auditoria = Auditoria()
)

/** `tipo_insumo`: catalogo global de tipos de insumo. Clave candidata: [nombre]. */
data class TipoInsumo(
    val id: String = nuevoId(),
    val nombre: String,
    val categoria: String? = null,
    val activo: Boolean = true,
    val auditoria: Auditoria = Auditoria()
)

/** `categoria_costo`: catalogo global de categorias de costo. Clave candidata: [nombre]. */
data class CategoriaCosto(
    val id: String = nuevoId(),
    val nombre: String,
    val tipo: TipoCosto? = null,
    val activo: Boolean = true,
    val auditoria: Auditoria = Auditoria()
)
