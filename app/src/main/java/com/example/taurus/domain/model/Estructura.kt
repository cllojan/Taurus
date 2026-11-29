package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.Instant

/*
 * Seccion 1 de MODELO-RELACIONAL.md: ESTRUCTURA Y SEGURIDAD.
 *
 * Convenciones de todo el paquete:
 * - La clave primaria es `id`, un UUID en texto que genera el dispositivo con
 *   [nuevoId] al construir el objeto. No existe un "id vacio" que signifique
 *   "sin persistir": la fila tiene identidad desde que nace, que es lo que
 *   permite registrar sin señal en varios telefonos a la vez.
 * - Las claves ajenas se nombran `idXxx` y son nulables cuando el esquema lo
 *   permite (catalogos compartidos entre explotaciones, por ejemplo).
 * - `creadoPor` es la clave ajena a `personal(id_personal)`.
 */

/**
 * `explotacion`: la unidad de negocio raiz. Todo lo demas cuelga de ella, asi
 * que el modelo soporta varias explotaciones en la misma base de datos.
 *
 * Clave candidata: [ruc].
 */
data class Explotacion(
    val id: String = nuevoId(),
    val nombre: String,
    val propietario: String? = null,
    val ruc: String? = null,
    val ubicacion: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `tipo_finca`: catalogo de tipos de finca (cria, engorde, leche...).
 *
 * Con [idExplotacion] nulo es un tipo global del sistema, compartido por todas
 * las explotaciones; con valor, uno propio de esa explotacion. De ahi que la
 * clave candidata sea [nombre] en el primer caso y (idExplotacion, nombre) en
 * el segundo.
 */
data class TipoFinca(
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
 * `finca`: predio fisico de una explotacion.
 * Clave candidata: (idExplotacion, nombre).
 */
data class Finca(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val idTipoFinca: String? = null,
    val nombre: String,
    val ubicacion: String? = null,
    val areaHa: Double? = null,
    val activa: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `potrero`: division de una finca donde pastan los animales. Es la unidad de
 * manejo sobre la que se registran estancias y suministros de alimento.
 *
 * Clave candidata: (idFinca, nombre).
 */
data class Potrero(
    val id: String = nuevoId(),
    val idFinca: String,
    val nombre: String,
    val areaHa: Double? = null,
    val tipoPasto: String? = null,
    val capacidadAnimales: Int? = null,
    val activo: Boolean = true,
    val creadoPor: String? = null,
    val auditoria: Auditoria = Auditoria()
) {
    /**
     * Carga animal del potrero en cabezas por hectarea, o null si falta el area.
     */
    fun cargaAnimalPorHa(animalesPresentes: Int): Double? =
        areaHa?.takeIf { it > 0.0 }?.let { animalesPresentes / it }
}

/**
 * `personal`: persona que trabaja en la explotacion. Es el sujeto de las
 * columnas `creado_por` y de los registros que requieren responsable (pesajes,
 * tratamientos, suministros).
 *
 * Clave candidata: (idExplotacion, cedula).
 */
data class Personal(
    val id: String = nuevoId(),
    val idExplotacion: String,
    val cedula: String,
    val nombres: String,
    val apellidos: String,
    val tipo: TipoPersonal = TipoPersonal.TRABAJADOR,
    val registroProfesional: String? = null,
    val telefono: String? = null,
    val activo: Boolean = true,
    val auditoria: Auditoria = Auditoria()
) {
    val nombreCompleto: String get() = "$nombres $apellidos".trim()

    /** Solo un veterinario con registro puede firmar tratamientos. */
    val puedeFirmarTratamientos: Boolean
        get() = tipo == TipoPersonal.VETERINARIO_EXTERNO && !registroProfesional.isNullOrBlank()
}

/**
 * `rol`: perfil de permisos del sistema. Clave candidata: [nombre].
 */
data class Rol(
    val id: String = nuevoId(),
    val nombre: String,
    val descripcion: String? = null,
    val activo: Boolean = true,
    val auditoria: Auditoria = Auditoria()
)

/**
 * `usuario`: credenciales de acceso de un [Personal].
 *
 * Claves candidatas: [idPersonal] (una sola cuenta por persona) y [username].
 * [passwordHash] guarda el hash, nunca la contrasena en claro.
 */
data class Usuario(
    val id: String = nuevoId(),
    val idPersonal: String,
    val idRol: String,
    val username: String,
    val passwordHash: String,
    val activo: Boolean = true,
    val ultimoAcceso: Instant? = null,
    val auditoria: Auditoria = Auditoria()
)
