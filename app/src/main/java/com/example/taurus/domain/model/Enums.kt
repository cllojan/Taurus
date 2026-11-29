package com.example.taurus.domain.model

/**
 * Enumeraciones del modelo.
 *
 * **[valor] es exactamente el literal que acepta el tipo correspondiente de
 * PostgreSQL**, y por eso va en minuscula: `sexo_animal` es `('M','H')`,
 * `estado_animal` es `('activo','vendido','muerto','descartado')`, y asi con
 * los nueve tipos enumerados del esquema. [etiqueta] es el texto que ve el
 * usuario y puede cambiarse sin consecuencias.
 *
 * Esa distincion no es cosmetica. SQLite no valida nada: guardaria
 * `"EN_ENGORDE"` sin protestar y la fila se aceptaria en el potrero. Horas
 * despues, al sincronizar, el `CHECK` de PostgreSQL la rechaza y el registro
 * se pierde o aterriza en la pantalla de conflictos. Mientras el literal local
 * y el del servidor no sean el mismo, cada fila es una bomba de tiempo.
 *
 * Tres enumeraciones que existian aqui se eliminaron porque el esquema no las
 * admite y no describian nada real:
 *
 * - `EstadoAnimal.TRASLADADO` y `OrigenAnimal.TRASPASO`: el animal pertenece a
 *   la **explotacion**, no a una finca. Pasar de desarrollo a engorde es una
 *   [Estancia] nueva, no una salida del hato ni un origen distinto.
 * - `EstadoAnimal.LISTO_PARA_VENTA`: es un dato **derivado** (peso actual
 *   contra `peso_meta_kg`, con el periodo de retiro como veto), no un estado
 *   del ciclo de vida. Lo resuelve `v_animal_estado` y, en la app,
 *   [AnimalConMetricas]. Como valor de `estado` obligaba a que toda consulta
 *   de "sigue en el hato" recordara dos valores, y dependia de que alguien se
 *   acordara de cambiarlo.
 * - `TipoMovimiento.BAJA`: dar de baja producto vencido es una `salida` sin
 *   documento de origen, que el esquema ya admite.
 */
interface ValorPersistido {
    val valor: String
}

/** `animal.sexo`, `categoria_animal.sexo` — tipo `sexo_animal`. */
enum class Sexo(override val valor: String, val etiqueta: String) : ValorPersistido {
    MACHO("M", "Macho"),
    HEMBRA("H", "Hembra");

    companion object {
        fun desde(valor: String?): Sexo? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `animal.estado` — tipo `estado_animal`.
 *
 * Es el **ciclo de vida**: responde "¿sigue en el hato?" y nada mas. El
 * esquema lo amarra con `ck_animal_estado_salida`, que exige `fecha_salida`
 * nula si y solo si el estado es [ACTIVO].
 */
enum class EstadoAnimal(override val valor: String, val etiqueta: String) : ValorPersistido {
    ACTIVO("activo", "En el hato"),
    VENDIDO("vendido", "Vendido"),
    MUERTO("muerto", "Muerto"),
    DESCARTADO("descartado", "Descartado");

    /** Sigue formando parte del inventario de la explotacion. */
    val estaEnFinca: Boolean get() = this == ACTIVO

    companion object {
        fun desde(valor: String?): EstadoAnimal? = entries.firstOrNull { it.valor == valor }
    }
}

/** `animal.origen` — tipo `origen_animal`. */
enum class OrigenAnimal(override val valor: String, val etiqueta: String) : ValorPersistido {
    COMPRADO("comprado", "Compra"),
    NACIDO_FINCA("nacido_finca", "Nacido en la finca");

    companion object {
        fun desde(valor: String?): OrigenAnimal? = entries.firstOrNull { it.valor == valor }
    }
}

/** `compra.modalidad_precio`, `venta.modalidad_precio` — tipo `modalidad_precio`. */
enum class ModalidadPrecio(override val valor: String, val etiqueta: String) : ValorPersistido {
    POR_ANIMAL("por_animal", "Por animal"),
    POR_KILO("por_kilo", "Por kilo"),
    PRECIO_LOTE("precio_lote", "Precio del lote");

    companion object {
        fun desde(valor: String?): ModalidadPrecio? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `pesaje.metodo`, `venta_animal.metodo_peso` — tipo `metodo_peso`.
 *
 * [OJO] existe porque hoy se pesa a ojo y pronto habra bascula: guardar con
 * que metodo se midio permite comparar despues la estimacion contra el peso
 * real en vez de tener que descartar el historial.
 */
enum class MetodoPeso(override val valor: String, val etiqueta: String) : ValorPersistido {
    OJO("ojo", "A ojo"),
    CINTA("cinta", "Cinta bovinometrica"),
    BASCULA("bascula", "Bascula");

    companion object {
        fun desde(valor: String?): MetodoPeso? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `personal.tipo` — tipo `tipo_personal`.
 *
 * No incluye "administrador": eso es un **rol de acceso**, que vive en la
 * tabla `rol`, no una clase de trabajador. Y el vaquero entra como
 * [TRABAJADOR], que es como lo nombra la operacion real.
 */
enum class TipoPersonal(override val valor: String, val etiqueta: String) : ValorPersistido {
    PROPIETARIO("propietario", "Propietario"),
    TRABAJADOR("trabajador", "Trabajador"),
    VETERINARIO_EXTERNO("veterinario_externo", "Veterinario externo");

    companion object {
        fun desde(valor: String?): TipoPersonal? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `baja_animal.motivo` — tipo `motivo_baja`.
 *
 * El matiz (sacrificio de emergencia, extravio) va en
 * `baja_animal.causa_probable`, que es texto libre. El motivo es el que decide
 * el estado del animal en `fn_aplicar_baja_animal`, asi que su conjunto de
 * valores tiene que ser el del esquema.
 */
enum class MotivoBaja(override val valor: String, val etiqueta: String) : ValorPersistido {
    MUERTE("muerte", "Muerte"),
    ROBO("robo", "Robo"),
    DESCARTE("descarte", "Descarte"),
    OTRO("otro", "Otro");

    companion object {
        fun desde(valor: String?): MotivoBaja? = entries.firstOrNull { it.valor == valor }
    }
}

/** `tratamiento.estado` — tipo `estado_tratamiento`. */
enum class EstadoTratamiento(override val valor: String, val etiqueta: String) : ValorPersistido {
    EN_CURSO("en_curso", "En curso"),
    FINALIZADO("finalizado", "Finalizado"),
    SUSPENDIDO("suspendido", "Suspendido");

    companion object {
        fun desde(valor: String?): EstadoTratamiento? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `tratamiento_detalle.via_aplicacion`.
 *
 * En el esquema es `VARCHAR(40)` libre y no un tipo enumerado, asi que aqui se
 * acota a lo que se usa de verdad. Los literales siguen en minuscula para no
 * tener dos escrituras del mismo valor en la misma columna.
 */
enum class ViaAplicacion(override val valor: String, val etiqueta: String) : ValorPersistido {
    INTRAMUSCULAR("intramuscular", "Intramuscular"),
    SUBCUTANEA("subcutanea", "Subcutanea"),
    INTRAVENOSA("intravenosa", "Intravenosa"),
    ORAL("oral", "Oral"),
    TOPICA("topica", "Topica"),
    INTRAMAMARIA("intramamaria", "Intramamaria");

    companion object {
        fun desde(valor: String?): ViaAplicacion? = entries.firstOrNull { it.valor == valor }
    }
}

/**
 * `movimiento_inventario.tipo` — tipo `tipo_movimiento`.
 *
 * [signo] es como la cantidad afecta al saldo, y coincide con el `CASE` de
 * `v_stock_insumo` y de `fn_validar_stock`: un [AJUSTE] suma, y para restar
 * existencias se usa [SALIDA] sin documento de origen.
 */
enum class TipoMovimiento(
    override val valor: String,
    val etiqueta: String,
    val signo: Int
) : ValorPersistido {
    ENTRADA("entrada", "Entrada", 1),
    SALIDA("salida", "Salida", -1),
    AJUSTE("ajuste", "Ajuste de inventario", 1);

    companion object {
        fun desde(valor: String?): TipoMovimiento? = entries.firstOrNull { it.valor == valor }
    }
}

/** `raza.aptitud`. `VARCHAR(30)` libre en el esquema; se acota aqui. */
enum class AptitudRaza(override val valor: String, val etiqueta: String) : ValorPersistido {
    CARNE("carne", "Carne"),
    LECHE("leche", "Leche"),
    DOBLE_PROPOSITO("doble_proposito", "Doble proposito");

    companion object {
        fun desde(valor: String?): AptitudRaza? = entries.firstOrNull { it.valor == valor }
    }
}

/** `categoria_costo.tipo`. El esquema lo restringe con `CHECK (tipo IN ('fijo','variable'))`. */
enum class TipoCosto(override val valor: String, val etiqueta: String) : ValorPersistido {
    FIJO("fijo", "Fijo"),
    VARIABLE("variable", "Variable");

    companion object {
        fun desde(valor: String?): TipoCosto? = entries.firstOrNull { it.valor == valor }
    }
}
