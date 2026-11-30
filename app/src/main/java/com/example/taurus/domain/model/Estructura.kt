package com.example.taurus.domain.model

import com.example.taurus.core.util.nuevoId
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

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
    /**
     * A cuantos kilos se quiere llevar los toros.
     *
     * Es UNA constante de la operacion, no un dato de cada animal. Estuvo en
     * [Animal] y era un error de modelado: nadie decide que un toro llegue a
     * 250 kg y otro a 200 -- la meta es la misma para todos. Repetida en cada
     * fila solo abria la puerta a que una quedara distinta por descuido.
     *
     * Que un animal se venda antes de alcanzarla, o despues de pasarla, es lo
     * normal: la meta orienta la decision de venta, no la condiciona.
     *
     * Null mientras no se haya definido. La app no inventa una por defecto: una
     * meta inventada haria que animales aparecieran "listos para venta" sin que
     * nadie lo haya decidido.
     */
    val pesoMetaKg: Double? = null,
    /**
     * Unidad en que esta finca dice los pesos: kilogramos o arrobas.
     *
     * Es preferencia de la explotacion y no del telefono, para que dos personas
     * mirando la misma app no discutan con numeros distintos. Los pesos se
     * siguen guardando en kilogramos: esto solo cambia como se muestran y como
     * se lee lo que se teclea.
     */
    val unidadPeso: UnidadPeso = UnidadPeso.KILOGRAMO,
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

/**
 * Un [Potrero] con la [Finca] a la que pertenece.
 *
 * No es una tabla: es el cruce que necesita cualquier pantalla donde se elige
 * un potrero. La finca de un potrero es fija -- un potrero no se muda de finca
 * --, pero no esta en la fila de `potrero` mas que como clave ajena, asi que
 * mostrar las dos cosas juntas obliga a cruzar.
 *
 * Importa porque la finca es la ETAPA: Desarrollo o Engorde. Mover un animal a
 * un potrero de la otra finca es, en este modelo, el pase a engorde -- no hay
 * otra operacion para eso. Quien elige el potrero esta eligiendo la etapa, y
 * tiene que verlo.
 */
data class PotreroConFinca(
    val potrero: Potrero,
    val finca: Finca?
) {
    val id: String get() = potrero.id
    val nombre: String get() = potrero.nombre
    val activo: Boolean get() = potrero.activo

    /** "Finca eliminada" y no una cadena vacia: el hueco tiene que verse. */
    val nombreFinca: String get() = finca?.nombre ?: "Finca eliminada"

    /** Como se lee en un desplegable: "Engorde A · Finca Engorde". */
    val etiqueta: String get() = "$nombre · $nombreFinca"
}

/**
 * Un tramo de la vida del animal en una etapa: Desarrollo o Engorde.
 *
 * La etapa no es un atributo del animal ni una operacion que alguien registre:
 * es la finca del potrero en que esta. Esto es el tramo derivado de sus
 * [Estancia], con las seguidas en la misma finca ya juntadas -- rotar entre tres
 * potreros de Desarrollo es seguir en desarrollo, no cambiar de etapa tres
 * veces.
 */
data class PasoPorEtapa(
    val nombreFinca: String,
    val desde: LocalDate,
    /** Null mientras siga en esta etapa. */
    val hasta: LocalDate? = null,
    /** Los potreros por los que paso dentro de la etapa, en orden. */
    val potreros: List<String> = emptyList(),
    val hoy: LocalDate = LocalDate.now()
) {
    val abierto: Boolean get() = hasta == null

    val dias: Long get() = ChronoUnit.DAYS.between(desde, hasta ?: hoy).coerceAtLeast(0)

    /** Cuantos potreros distintos pisó dentro de la etapa. */
    val rotaciones: Int get() = potreros.distinct().size
}
