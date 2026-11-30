package com.example.taurus.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * La conversion de unidades de peso.
 *
 * Hoy la app trabaja **solo en kilogramos**, cuyo factor es 1. Eso hace que la
 * conversion no se pueda probar con las unidades que existen: multiplicar por
 * uno no demuestra nada, y una prueba que no demuestra nada es peor que ninguna
 * porque da confianza falsa.
 *
 * Por eso el mecanismo se prueba con [EscalaPeso] y un factor de verdad -- el
 * de la arroba de 25 libras, que es la unidad que probablemente se agregue --
 * aunque ninguna unidad del catalogo lo use todavia. Asi queda demostrado que
 * el dia que se agregue, funciona; y si alguien rompe la conversion mientras
 * tanto, estas pruebas lo dicen hoy y no ese dia.
 *
 * Un error aqui no se veria: si al teclear 30 arrobas se guardaran 30 kilos, la
 * ficha diria "30 kg" y nadie notaria nada hasta que el animal pareciera haber
 * adelgazado 310 kilos.
 */
class UnidadPesoTest {

    /** La arroba ecuatoriana de 25 libras. No esta en el catalogo: es el ensayo. */
    private val arroba = EscalaPeso(abreviatura = "@", enKilogramos = 11.3398, decimales = 2, decimalesPorDia = 3)

    private val kilo = UnidadPeso.KILOGRAMO.escala

    // ------------------------------------------------ El catalogo de hoy

    @Test
    fun `hoy la unica unidad es el kilogramo`() {
        assertEquals(listOf("kg"), UnidadPeso.entries.map { it.valor })
        assertEquals(UnidadPeso.KILOGRAMO, UnidadPeso.desde("kg"))
        assertNull(UnidadPeso.desde("arroba"))
        assertNull(UnidadPeso.desde(null))
    }

    @Test
    fun `en kilogramos no se convierte nada`() {
        assertEquals(340.0, kilo.desdeKilogramos(340.0), 0.001)
        assertEquals(340.0, kilo.aKilogramos(340.0), 0.001)
        assertEquals("340.0 kg", kilo.formatear(340.0))
        assertEquals(340.0, kilo.texto("340")!!, 0.001)
    }

    /**
     * Invariantes que debe cumplir **cualquier** unidad que se agregue.
     *
     * Es la red para el dia que alguien sume una linea al catalogo: si pone un
     * factor en cero, una abreviatura vacia o un literal con mayusculas -- que
     * PostgreSQL rechazaria horas despues, al sincronizar --, falla aqui.
     */
    @Test
    fun `toda unidad del catalogo es usable`() {
        UnidadPeso.entries.forEach { unidad ->
            assertTrue("${unidad.name}: el factor debe ser mayor a cero", unidad.escala.enKilogramos > 0.0)
            assertTrue("${unidad.name}: falta abreviatura", unidad.abreviatura.isNotBlank())
            assertTrue("${unidad.name}: decimales negativos", unidad.escala.decimales >= 0)
            assertTrue("${unidad.name}: decimales por dia negativos", unidad.escala.decimalesPorDia >= 0)
            // El literal viaja a un tipo enumerado de PostgreSQL.
            assertEquals("${unidad.name}: el literal va en minuscula", unidad.valor.lowercase(), unidad.valor)
            assertTrue("${unidad.name}: el literal no lleva espacios", !unidad.valor.contains(" "))
            // Y se puede volver a leer de la base.
            assertEquals(unidad, UnidadPeso.desde(unidad.valor))
        }
    }

    @Test
    fun `una escala sin sentido no se puede construir`() {
        assertThrows(IllegalArgumentException::class.java) {
            EscalaPeso("x", enKilogramos = 0.0, decimales = 1, decimalesPorDia = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EscalaPeso("x", enKilogramos = -5.0, decimales = 1, decimalesPorDia = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EscalaPeso("  ", enKilogramos = 1.0, decimales = 1, decimalesPorDia = 2)
        }
    }

    // ------------------------------- El mecanismo, con un factor de verdad

    @Test
    fun `convierte en los dos sentidos`() {
        assertEquals(11.3398, arroba.aKilogramos(1.0), 0.0001)
        assertEquals(1.0, arroba.desdeKilogramos(11.3398), 0.0001)
    }

    @Test
    fun `un toro de 340 kilos son casi 30 arrobas`() {
        assertEquals(29.98, arroba.desdeKilogramos(340.0), 0.01)
        assertEquals("29.98 @", arroba.formatear(340.0))
    }

    @Test
    fun `lo tecleado se guarda convertido a kilogramos`() {
        // Este es EL caso que importa: 30 tecleado en arrobas no son 30 kilos.
        assertEquals(340.194, arroba.texto("30")!!, 0.001)
    }

    @Test
    fun `la coma decimal se acepta igual que el punto`() {
        // En el campo se escribe con coma tan facil como con punto.
        assertEquals(340.5, kilo.texto("340,5")!!, 0.001)
        assertEquals(340.5, kilo.texto("340.5")!!, 0.001)
    }

    @Test
    fun `un texto que no es numero no se inventa como cero`() {
        assertNull(kilo.texto(""))
        assertNull(kilo.texto("  "))
        assertNull(arroba.texto("treinta"))
    }

    @Test
    fun `el viaje completo no pierde el peso`() {
        listOf(kilo, arroba).forEach { escala ->
            val tecleado = escala.aTexto(340.0)
            val guardado = escala.texto(tecleado)

            // Ida y vuelta: lo que se muestra, al volver a teclearse, da lo
            // mismo que habia. Con holgura de medio kilo, que es el redondeo de
            // la presentacion.
            assertEquals(escala.abreviatura, 340.0, guardado!!, 0.5)
        }
    }

    @Test
    fun `el rotulo del campo dice la unidad`() {
        assertEquals("Peso de ingreso (kg)", kilo.rotuloCon("Peso de ingreso"))
        assertEquals("Peso de ingreso (@)", arroba.rotuloCon("Peso de ingreso"))
    }

    @Test
    fun `el texto editable no arrastra decimales de mas`() {
        // En el corral los kilos se dicen enteros: "340", no "340.0".
        assertEquals("340", kilo.aTexto(340.0))
        assertEquals("340.5", kilo.aTexto(340.5))
    }

    @Test
    fun `la ganancia diaria se convierte con decimales suficientes`() {
        // 0.8 kg/dia son 0.07 arrobas/dia: con dos decimales se perderia el
        // dato, y es la metrica que decide cuando vender.
        assertEquals("0.8 kg/dia", kilo.formatearPorDia(0.8))
        assertEquals("0.071 @/dia", arroba.formatearPorDia(0.8))
    }

    @Test
    fun `el total del tablero admite mostrarse sin decimales`() {
        assertEquals("1360.0 kg", kilo.formatear(1360.0))
        assertEquals("1360 kg", kilo.formatear(1360.0, decimales = 0))
        assertEquals("120 @", arroba.formatear(1360.0, decimales = 0))
    }
}
