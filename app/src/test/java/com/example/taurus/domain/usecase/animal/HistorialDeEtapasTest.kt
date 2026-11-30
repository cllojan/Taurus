package com.example.taurus.domain.usecase.animal

import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.PotreroConFinca
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * El historial de etapas es el que descubre un animal que estuvo donde no
 * debia. Si junta mal los tramos, dice lo contrario de lo que paso.
 */
class HistorialDeEtapasTest {

    private val hoy = LocalDate.of(2026, 11, 29)

    private val desarrollo = Finca(
        id = "f-desarrollo",
        idExplotacion = "e1",
        nombre = "Finca Desarrollo"
    )
    private val engorde = Finca(
        id = "f-engorde",
        idExplotacion = "e1",
        nombre = "Finca Engorde"
    )

    private fun potrero(id: String, nombre: String, finca: Finca) = PotreroConFinca(
        potrero = Potrero(id = id, idFinca = finca.id, nombre = nombre),
        finca = finca
    )

    private val potreros = listOf(
        potrero("d1", "Potrero 1", desarrollo),
        potrero("d2", "Potrero 2", desarrollo),
        potrero("d3", "Potrero 3", desarrollo),
        potrero("e1", "Engorde A", engorde),
        potrero("e2", "Engorde B", engorde)
    )

    private fun estancia(
        idPotrero: String,
        entrada: LocalDate,
        salida: LocalDate? = null,
        anulado: Boolean = false
    ) = Estancia(
        id = "est-$idPotrero-$entrada",
        idAnimal = "animal-1",
        idPotrero = idPotrero,
        fechaEntrada = entrada,
        fechaSalida = salida,
        anulado = anulado
    )

    @Test
    fun `sin estancias no hay etapas que mostrar`() {
        assertTrue(historialDeEtapas(emptyList(), potreros, hoy).isEmpty())
    }

    @Test
    fun `rotar entre potreros de la misma finca es una sola etapa`() {
        val etapas = historialDeEtapas(
            listOf(
                estancia("d1", hoy.minusDays(300), hoy.minusDays(200)),
                estancia("d2", hoy.minusDays(200), hoy.minusDays(100)),
                estancia("d3", hoy.minusDays(100))
            ),
            potreros,
            hoy
        )

        // Tres potreros, una etapa: rotar dentro de desarrollo es seguir en
        // desarrollo, no cambiar de etapa tres veces.
        assertEquals(1, etapas.size)
        assertEquals("Finca Desarrollo", etapas[0].nombreFinca)
        assertEquals(hoy.minusDays(300), etapas[0].desde)
        assertEquals(300L, etapas[0].dias)
        assertEquals(3, etapas[0].rotaciones)
        assertTrue(etapas[0].abierto)
    }

    @Test
    fun `pasar a la otra finca abre una etapa nueva`() {
        val etapas = historialDeEtapas(
            listOf(
                estancia("d1", hoy.minusDays(300), hoy.minusDays(120)),
                estancia("e1", hoy.minusDays(120))
            ),
            potreros,
            hoy
        )

        assertEquals(2, etapas.size)
        assertEquals("Finca Desarrollo", etapas[0].nombreFinca)
        assertEquals(180L, etapas[0].dias)
        assertFalse(etapas[0].abierto)

        assertEquals("Finca Engorde", etapas[1].nombreFinca)
        assertEquals(120L, etapas[1].dias)
        assertTrue(etapas[1].abierto)
    }

    @Test
    fun `un animal que paso toda su vida en engorde sale con una sola etapa`() {
        // El caso que hay que poder descubrir: el torete que debia estar en
        // desarrollo y nunca estuvo.
        val etapas = historialDeEtapas(
            listOf(
                estancia("e1", hoy.minusDays(240), hoy.minusDays(120)),
                estancia("e2", hoy.minusDays(120), hoy.minusDays(10))
            ),
            potreros,
            hoy
        )

        assertEquals(1, etapas.size)
        assertEquals("Finca Engorde", etapas[0].nombreFinca)
        assertEquals(230L, etapas[0].dias)
        assertFalse(etapas[0].abierto)
    }

    @Test
    fun `volver a la finca anterior cuenta como una etapa nueva`() {
        val etapas = historialDeEtapas(
            listOf(
                estancia("d1", hoy.minusDays(300), hoy.minusDays(200)),
                estancia("e1", hoy.minusDays(200), hoy.minusDays(150)),
                estancia("d2", hoy.minusDays(150))
            ),
            potreros,
            hoy
        )

        // Tres tramos y no dos: ir, volver y quedarse son tres momentos
        // distintos, y juntar el primero con el tercero borraria el paso por
        // engorde que hubo en medio.
        assertEquals(3, etapas.size)
        assertEquals(
            listOf("Finca Desarrollo", "Finca Engorde", "Finca Desarrollo"),
            etapas.map { it.nombreFinca }
        )
    }

    @Test
    fun `las estancias se ordenan por fecha, no por orden de llegada`() {
        // En el campo se corrige un traslado y se sincroniza despues: el orden
        // en que llegan las filas no es el orden real.
        val etapas = historialDeEtapas(
            listOf(
                estancia("e1", hoy.minusDays(120)),
                estancia("d1", hoy.minusDays(300), hoy.minusDays(120))
            ),
            potreros,
            hoy
        )

        assertEquals(
            listOf("Finca Desarrollo", "Finca Engorde"),
            etapas.map { it.nombreFinca }
        )
    }

    @Test
    fun `una estancia anulada no cuenta`() {
        val etapas = historialDeEtapas(
            listOf(
                estancia("d1", hoy.minusDays(300)),
                estancia("e1", hoy.minusDays(200), anulado = true)
            ),
            potreros,
            hoy
        )

        assertEquals(1, etapas.size)
        assertEquals("Finca Desarrollo", etapas[0].nombreFinca)
    }

    @Test
    fun `un potrero borrado deja un hueco honesto, no inventa la finca`() {
        val etapas = historialDeEtapas(
            listOf(estancia("ya-no-existe", hoy.minusDays(100))),
            potreros,
            hoy
        )

        assertEquals(1, etapas.size)
        assertEquals("Finca desconocida", etapas[0].nombreFinca)
        assertEquals(listOf("Potrero eliminado"), etapas[0].potreros)
    }
}
