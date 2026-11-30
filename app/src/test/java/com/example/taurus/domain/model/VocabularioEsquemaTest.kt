package com.example.taurus.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fija el vocabulario persistido de cada enumeracion contra los literales que
 * acepta el esquema de PostgreSQL (`taurus-db/db/01_esquema.sql`).
 *
 * Esta prueba existe porque es el unico error del proyecto que **nadie detecta
 * al compilar**. SQLite no valida los valores de una columna de texto: si
 * alguien renombra un valor aqui, la app sigue compilando, sigue guardando en
 * el potrero y la fila se rechaza horas despues al sincronizar, cuando ya no
 * hay a quien preguntarle que quiso escribir.
 *
 * Y hay un segundo sitio igual de fragil: los literales escritos a mano dentro
 * de las consultas `@Query` de los DAO (`estado = 'activo'`,
 * `tipo IN ('entrada','ajuste')`). Ahi la comparacion la hace SQLite dentro de
 * una cadena, asi que tampoco salta nada. Si esta prueba se rompe, hay que
 * revisar tambien esas consultas.
 *
 * Si el esquema cambia, se cambia esta prueba primero y el codigo despues.
 */
class VocabularioEsquemaTest {

    /** `CREATE TYPE sexo_animal AS ENUM ('M', 'H')`. */
    @Test
    fun `sexo_animal`() {
        assertEquals(listOf("M", "H"), Sexo.entries.map { it.valor })
    }

    /** `CREATE TYPE estado_animal AS ENUM ('activo','vendido','muerto','descartado')`. */
    @Test
    fun `estado_animal`() {
        assertEquals(
            listOf("activo", "vendido", "muerto", "descartado"),
            EstadoAnimal.entries.map { it.valor }
        )
    }

    /** `CREATE TYPE origen_animal AS ENUM ('comprado','nacido_finca')`. */
    @Test
    fun `origen_animal`() {
        assertEquals(
            listOf("comprado", "nacido_finca"),
            OrigenAnimal.entries.map { it.valor }
        )
    }

    /** `CREATE TYPE metodo_peso AS ENUM ('ojo','cinta','bascula')`. */
    @Test
    fun `metodo_peso`() {
        assertEquals(listOf("ojo", "cinta", "bascula"), MetodoPeso.entries.map { it.valor })
    }

    /** `CREATE TYPE modalidad_precio AS ENUM ('por_animal','por_kilo','precio_lote')`. */
    @Test
    fun `unidad_peso`() {
        // Hoy solo kilogramos. Si se agrega una unidad al catalogo de la app
        // hay que agregarla tambien al tipo de PostgreSQL, y esta prueba es la
        // que lo recuerda: falla hasta que las dos listas coincidan.
        assertEquals(listOf("kg"), UnidadPeso.entries.map { it.valor })
    }

    @Test
    fun `modalidad_precio`() {
        assertEquals(
            listOf("por_animal", "por_kilo", "precio_lote"),
            ModalidadPrecio.entries.map { it.valor }
        )
    }

    /**
     * `CREATE TYPE tipo_movimiento AS ENUM ('entrada','salida','ajuste')`.
     *
     * El signo tiene que coincidir con el `CASE` de `v_stock_insumo`, de
     * `fn_validar_stock` y de `InventarioDao.observarStock`: entrada y ajuste
     * suman, salida resta.
     */
    @Test
    fun `tipo_movimiento`() {
        assertEquals(
            listOf("entrada", "salida", "ajuste"),
            TipoMovimiento.entries.map { it.valor }
        )
        assertEquals(1, TipoMovimiento.ENTRADA.signo)
        assertEquals(-1, TipoMovimiento.SALIDA.signo)
        assertEquals(1, TipoMovimiento.AJUSTE.signo)
    }

    /** `CREATE TYPE tipo_personal AS ENUM ('propietario','trabajador','veterinario_externo')`. */
    @Test
    fun `tipo_personal`() {
        assertEquals(
            listOf("propietario", "trabajador", "veterinario_externo"),
            TipoPersonal.entries.map { it.valor }
        )
    }

    /** `CREATE TYPE motivo_baja AS ENUM ('muerte','robo','descarte','otro')`. */
    @Test
    fun `motivo_baja`() {
        assertEquals(
            listOf("muerte", "robo", "descarte", "otro"),
            MotivoBaja.entries.map { it.valor }
        )
    }

    /** `CREATE TYPE estado_tratamiento AS ENUM ('en_curso','finalizado','suspendido')`. */
    @Test
    fun `estado_tratamiento`() {
        assertEquals(
            listOf("en_curso", "finalizado", "suspendido"),
            EstadoTratamiento.entries.map { it.valor }
        )
    }

    /** `categoria_costo.tipo CHECK (tipo IN ('fijo','variable'))`. */
    @Test
    fun `tipo_costo`() {
        assertEquals(listOf("fijo", "variable"), TipoCosto.entries.map { it.valor })
    }

    /**
     * Ningun literal persistido va en mayuscula ni con espacios.
     *
     * Vale tambien para las columnas que en el esquema son `VARCHAR` libre
     * (`raza.aptitud`, `tratamiento_detalle.via_aplicacion`): no las protege un
     * `CHECK`, asi que dos escrituras del mismo valor conviven sin que nada
     * proteste y luego los filtros no cuadran.
     */
    @Test
    fun `todos los literales persistidos son minusculas sin espacios`() {
        val todos: List<ValorPersistido> =
            Sexo.entries + EstadoAnimal.entries + OrigenAnimal.entries +
                MetodoPeso.entries + ModalidadPrecio.entries + TipoMovimiento.entries +
                TipoPersonal.entries + MotivoBaja.entries + EstadoTratamiento.entries +
                ViaAplicacion.entries + AptitudRaza.entries + TipoCosto.entries

        // 'M' y 'H' de sexo_animal son la unica excepcion: el esquema los
        // define en mayuscula.
        val excepciones = setOf("M", "H")

        todos.map { it.valor }
            .filterNot { it in excepciones }
            .forEach { valor ->
                assertEquals("'$valor' deberia ir en minuscula", valor.lowercase(), valor)
                assertTrue("'$valor' no puede llevar espacios", !valor.contains(' '))
                assertTrue("un literal persistido no puede estar vacio", valor.isNotBlank())
            }
    }

    /** `desde()` tiene que reconocer su propio literal, y nada mas. */
    @Test
    fun `desde reconoce el literal del esquema y rechaza el resto`() {
        assertEquals(EstadoAnimal.ACTIVO, EstadoAnimal.desde("activo"))
        assertEquals(null, EstadoAnimal.desde("EN_ENGORDE"))
        assertEquals(null, EstadoAnimal.desde("ACTIVO"))
        assertEquals(null, EstadoAnimal.desde(null))

        assertEquals(Sexo.MACHO, Sexo.desde("M"))
        assertEquals(null, Sexo.desde("MACHO"))

        assertEquals(MetodoPeso.OJO, MetodoPeso.desde("ojo"))
        assertEquals(null, MetodoPeso.desde("ESTIMADO"))
    }
}
