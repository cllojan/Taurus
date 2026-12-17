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
/**
 * Como convierte y como se escribe una unidad de peso.
 *
 * Es el MECANISMO, separado del catalogo de unidades que la finca puede elegir
 * ([UnidadPeso]). La separacion no es decorativa: hoy la app trabaja solo en
 * kilogramos, cuyo factor es 1, y con un unico factor de 1 la conversion queda
 * **sin poder probarse** -- multiplicar por uno no demuestra nada. Teniendo la
 * escala aparte, las pruebas la ejercitan con un factor de verdad, y queda
 * demostrado que el dia que se agregue una unidad el mecanismo funciona.
 *
 * Sin esto, la extensibilidad seria una promesa sin respaldo: el codigo estaria
 * listo y nadie sabria si sirve hasta el dia que hiciera falta.
 */
data class EscalaPeso(
    /** Como se escribe junto al numero: "kg", "@". */
    val abreviatura: String,
    /** Cuantos kilogramos vale una unidad de esta medida. */
    val enKilogramos: Double,
    /** Decimales con que se muestra un peso en esta unidad. */
    val decimales: Int,
    /**
     * Decimales con que se muestra una ganancia diaria.
     *
     * Van aparte porque una ganancia es mucho mas chica que un peso y el mismo
     * redondeo la borra: 0,8 kg/dia en una unidad de 11 kg son 0,07, y con dos
     * decimales el dato se pierde. Cada unidad nueva tiene que elegir el suyo
     * mirando la magnitud, y eso es criterio, no aritmetica.
     */
    val decimalesPorDia: Int
) {
    init {
        require(enKilogramos > 0.0) { "Una unidad de peso vale mas que cero kilogramos" }
        require(abreviatura.isNotBlank()) { "Una unidad de peso necesita abreviatura" }
    }

    /** De kilogramos a esta unidad: lo que se muestra. */
    fun desdeKilogramos(kg: Double): Double = kg / enKilogramos

    /** De esta unidad a kilogramos: lo que se guarda. */
    fun aKilogramos(valor: Double): Double = valor * enKilogramos

    /**
     * Un peso guardado en kg, escrito en esta unidad: "340.5 kg", "30.03 @".
     *
     * Con `decimales = 0` sale entero, sin el ".0" de arrastre.
     */
    fun formatear(pesoKg: Double, decimales: Int = this.decimales): String {
        val valor = redondear(desdeKilogramos(pesoKg), decimales)
        val texto = if (decimales == 0) valor.toLong().toString() else valor.toString()
        return "$texto $abreviatura"
    }

    /** Una ganancia diaria guardada en kg/dia, escrita en esta unidad. */
    fun formatearPorDia(kgPorDia: Double): String =
        "${redondear(desdeKilogramos(kgPorDia), decimalesPorDia)} $abreviatura/dia"

    /** Como rotular un campo que pide un peso: "Peso de ingreso (kg)". */
    fun rotuloCon(texto: String): String = "$texto ($abreviatura)"

    /**
     * Lo tecleado por el usuario, llevado a kilogramos para guardar.
     *
     * Null -- y no cero -- cuando no es un numero: un cero guardaria un animal
     * de cero kilos sin avisar.
     */
    fun texto(entrada: String): Double? =
        entrada.replace(',', '.').toDoubleOrNull()?.let { aKilogramos(it) }

    /** Un peso guardado en kg, como texto editable en esta unidad y sin unidad. */
    fun aTexto(pesoKg: Double, decimales: Int = this.decimales): String =
        redondear(desdeKilogramos(pesoKg), decimales).let { valor ->
            if (valor == valor.toLong().toDouble()) valor.toLong().toString() else valor.toString()
        }

    private companion object {
        fun redondear(valor: Double, decimales: Int): Double {
            var factor = 1.0
            repeat(decimales) { factor *= 10 }
            return kotlin.math.round(valor * factor) / factor
        }
    }
}

/**
 * `explotacion.unidad_peso` — tipo `unidad_peso`.
 *
 * Catalogo de unidades en que la finca puede decir los pesos. **No cambia como
 * se guardan**: en la base todo peso esta en kilogramos, siempre, porque el
 * esquema lo define asi y porque una base que mezcla unidades miente en cuanto
 * alguien cambia la preferencia. La unidad solo decide como se muestra y como
 * se interpreta lo que se teclea.
 *
 * ## Como agregar una unidad
 *
 * **Una linea aqui, y un valor en el tipo `unidad_peso` de PostgreSQL.** Nada
 * mas: las veintiuna presentaciones y las seis entradas de peso de la app la
 * siguen solas, porque todas pasan por aqui, y el selector de configuracion
 * aparece por si mismo en cuanto exista mas de una. En Room no hace falta
 * migracion: la columna es texto.
 *
 * Por ejemplo, la arroba de 25 libras que se usa en Ecuador:
 *
 * ```
 * ARROBA("arroba", "Arrobas", EscalaPeso("@", 11.3398, 2, 3)),
 * ```
 *
 * Lo unico que pide pensar es [EscalaPeso.decimalesPorDia], porque depende de
 * la magnitud de la unidad y no se deduce del factor.
 *
 * ## Lo que no se resuelve agregando una unidad
 *
 * El precio sigue siendo **por kilo** en toda la app (`venta_animal.precio_kg`,
 * `compra.precio_acordado_kg`, la modalidad `por_kilo`). Si alguna vez se
 * negocia por otra unidad, mostrar el peso en esa unidad y el precio por kilo
 * pone dos numeros juntos que invitan a multiplicarse mal. Esa parte es trabajo
 * aparte y hay que hacerla el mismo dia.
 */
enum class UnidadPeso(
    override val valor: String,
    val etiqueta: String,
    val escala: EscalaPeso
) : ValorPersistido {

    KILOGRAMO("kg", "Kilogramos", EscalaPeso("kg", 1.0, 1, 2));

    val abreviatura: String get() = escala.abreviatura

    // Delegaciones: existen para que las pantallas hablen con la unidad y no
    // tengan que conocer la escala. Al agregar una unidad no se toca nada de
    // esto.
    fun desdeKilogramos(kg: Double): Double = escala.desdeKilogramos(kg)

    fun aKilogramos(valor: Double): Double = escala.aKilogramos(valor)

    fun formatear(pesoKg: Double, decimales: Int = escala.decimales): String =
        escala.formatear(pesoKg, decimales)

    fun formatearPorDia(kgPorDia: Double): String = escala.formatearPorDia(kgPorDia)

    fun rotuloCon(texto: String): String = escala.rotuloCon(texto)

    fun texto(entrada: String): Double? = escala.texto(entrada)

    fun aTexto(pesoKg: Double, decimales: Int = escala.decimales): String =
        escala.aTexto(pesoKg, decimales)

    companion object {
        fun desde(valor: String?): UnidadPeso? = entries.firstOrNull { it.valor == valor }
    }
}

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
enum class MetodoPeso(
    override val valor: String,
    val etiqueta: String,
    /**
     * El rotulo de una sola palabra, para el conmutador de la pantalla de
     * pesaje: tres opciones en el ancho de un telefono no admiten "Cinta
     * bovinométrica" sin partir el texto.
     */
    val etiquetaCorta: String
) : ValorPersistido {
    // El orden es el del tipo `metodo_peso` de PostgreSQL, y no el que
    // conviene a la pantalla. Es un contrato con el esquema, no una
    // preferencia: la pantalla de pesaje los ordena a su gusto en su lista.
    OJO("ojo", "A ojo", "Ojo"),
    CINTA("cinta", "Cinta bovinométrica", "Cinta"),
    BASCULA("bascula", "Báscula", "Báscula");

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
