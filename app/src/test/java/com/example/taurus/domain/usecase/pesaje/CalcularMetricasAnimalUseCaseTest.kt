package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Sexo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalcularMetricasAnimalUseCaseTest {

    private val hoy = LocalDate.of(2026, 11, 5)
    private val useCase = CalcularMetricasAnimalUseCase()

    private val animal = Animal(
        id = "animal-1",
        idExplotacion = "explotacion-1",
        codigoInterno = "TA-001",
        arete = "0750001",
        sexo = Sexo.MACHO,
        fechaIngreso = hoy.minusDays(100),
        pesoIngreso = 300.0
    )

    private fun pesaje(id: String, idAnimal: String, diasAtras: Long, pesoKg: Double) = Pesaje(
        id = id,
        idAnimal = idAnimal,
        fecha = hoy.minusDays(diasAtras),
        pesoKg = pesoKg
    )

    @Test
    fun `sin pesajes usa el peso de ingreso y gdp cero`() {
        val metricas = useCase(animal, pesajes = emptyList(), hoy = hoy, pesoMetaKg = null)

        assertEquals(300.0, metricas.pesoActualKg, 0.001)
        assertEquals(300.0, metricas.pesoBaseKg, 0.001)
        assertEquals(0.0, metricas.gananciaTotalKg, 0.001)
        assertEquals(0.0, metricas.gdpKgDia, 0.001)
        assertEquals(100L, metricas.diasEnFinca)
    }

    @Test
    fun `usa el pesaje mas reciente y divide por los dias medidos`() {
        val pesajes = listOf(
            pesaje("pesaje-1", animal.id, diasAtras = 50, pesoKg = 350.0),
            pesaje("pesaje-2", animal.id, diasAtras = 20, pesoKg = 400.0)
        )

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = null)

        assertEquals(400.0, metricas.pesoActualKg, 0.001)
        assertEquals(100.0, metricas.gananciaTotalKg, 0.001)
        // 100 kg ganados en los 80 dias entre el ingreso y el ultimo pesaje.
        assertEquals(1.25, metricas.gdpKgDia, 0.001)
        assertEquals(hoy.minusDays(20), metricas.fechaUltimoPesaje)
    }

    @Test
    fun `ignora pesajes de otros animales`() {
        val pesajes = listOf(pesaje("pesaje-1", idAnimal = "otro-animal", diasAtras = 10, pesoKg = 500.0))

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = null)

        assertEquals(300.0, metricas.pesoActualKg, 0.001)
    }

    @Test
    fun `ignora pesajes anulados`() {
        val pesajes = listOf(
            pesaje("pesaje-1", animal.id, diasAtras = 20, pesoKg = 400.0),
            pesaje("pesaje-2", animal.id, diasAtras = 5, pesoKg = 900.0).copy(anulado = true)
        )

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = null)

        assertEquals(400.0, metricas.pesoActualKg, 0.001)
        assertEquals(hoy.minusDays(20), metricas.fechaUltimoPesaje)
    }

    @Test
    fun `sin peso de ingreso toma el primer pesaje como medicion base`() {
        // Un animal nacido en la finca no tiene peso de compra.
        val nacido = animal.copy(pesoIngreso = null)
        val pesajes = listOf(
            pesaje("pesaje-1", nacido.id, diasAtras = 60, pesoKg = 200.0),
            pesaje("pesaje-2", nacido.id, diasAtras = 20, pesoKg = 240.0)
        )

        val metricas = useCase(nacido, pesajes, hoy, pesoMetaKg = null)

        assertEquals(200.0, metricas.pesoBaseKg, 0.001)
        assertEquals(240.0, metricas.pesoActualKg, 0.001)
        assertEquals(40.0, metricas.gananciaTotalKg, 0.001)
        // 40 kg en los 40 dias que separan el primer pesaje del ultimo.
        assertEquals(1.0, metricas.gdpKgDia, 0.001)
    }

    @Test
    fun `sin peso de ingreso ni pesajes no inventa ganancia`() {
        val metricas = useCase(
            animal.copy(pesoIngreso = null),
            emptyList(),
            hoy,
            pesoMetaKg = null
        )

        assertEquals(0.0, metricas.pesoBaseKg, 0.001)
        assertEquals(0.0, metricas.pesoActualKg, 0.001)
        assertEquals(0.0, metricas.gananciaTotalKg, 0.001)
        assertEquals(0.0, metricas.gdpKgDia, 0.001)
    }

    @Test
    fun `un animal que ya salio cuenta los dias hasta su salida`() {
        val vendido = animal.copy(
            estado = EstadoAnimal.VENDIDO,
            fechaSalida = hoy.minusDays(10)
        )

        val metricas = useCase(vendido, emptyList(), hoy, pesoMetaKg = null)

        assertEquals(90L, metricas.diasEnFinca)
    }

    // --- "Listo para venta" y dias para la meta: ambos DERIVADOS ---
    //
    // Reemplazan al antiguo EstadoAnimal.LISTO_PARA_VENTA. Lo que fijan estas
    // pruebas es que nadie tiene que marcar nada: la bandera sale de comparar
    // el peso actual con la meta, y el periodo de retiro manda sobre el peso.

    /**
     * Meta de la explotacion, no del animal: un solo numero para todo el hato.
     * Antes era `animal.copy(pesoMetaKg = 400.0)`, cuando la meta vivia -- mal
     * modelada -- en cada fila de animal.
     */
    private val META = 400.0

    @Test
    fun `sin peso meta no se puede decir que este listo`() {
        val pesajes = listOf(pesaje("pesaje-1", animal.id, diasAtras = 10, pesoKg = 500.0))

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = null)

        assertEquals(false, metricas.listoParaVenta)
        assertEquals(null, metricas.diasParaMeta)
    }

    @Test
    fun `alcanzar el peso meta lo deja listo para venta`() {
        val pesajes = listOf(pesaje("pesaje-1", animal.id, diasAtras = 10, pesoKg = 405.0))

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = META)

        assertTrue(metricas.listoParaVenta)
        // Ya llego: no hay dias que proyectar.
        assertEquals(null, metricas.diasParaMeta)
    }

    @Test
    fun `el periodo de retiro manda sobre el peso meta`() {
        val pesajes = listOf(pesaje("pesaje-1", animal.id, diasAtras = 10, pesoKg = 405.0))

        val metricas = useCase(
            animal,
            pesajes,
            hoy,
            animalesEnRetiro = setOf(animal.id),
            // La meta DEBE estar definida: sin meta nadie sale listo, y la
            // prueba pasaria sin demostrar que el retiro manda.
            pesoMetaKg = META
        )

        assertTrue("la metrica debe reflejar el retiro", metricas.enPeriodoRetiro)
        assertEquals(
            "un animal en retiro no se puede vender aunque pese lo suficiente",
            false,
            metricas.listoParaVenta
        )
    }

    @Test
    fun `un animal que ya salio del hato no esta listo para venta`() {
        val vendido = animal.copy(
            estado = EstadoAnimal.VENDIDO,
            fechaSalida = hoy.minusDays(5)
        )
        val pesajes = listOf(pesaje("pesaje-1", vendido.id, diasAtras = 10, pesoKg = 405.0))

        // Con meta definida y 405 kg encima de los 400: lo unico que lo deja
        // fuera es haber salido del hato. Con `pesoMetaKg = null` la prueba
        // pasaria sola y no demostraria nada.
        val metricas = useCase(vendido, pesajes, hoy, pesoMetaKg = META)

        assertEquals(false, metricas.listoParaVenta)
    }

    @Test
    fun `un animal que ya salio no proyecta dias para la meta`() {
        // Proyectar el engorde de un animal vendido o muerto no significa nada.
        // Sin este corte, un animal muerto decia que le faltaban 577 dias.
        val muerto = animal.copy(
            estado = EstadoAnimal.MUERTO,
            fechaSalida = hoy.minusDays(10)
        )
        val pesajes = listOf(pesaje("pesaje-1", muerto.id, diasAtras = 50, pesoKg = 350.0))

        val metricas = useCase(muerto, pesajes, hoy, pesoMetaKg = META)

        assertNull(metricas.diasParaMeta)
        assertEquals(false, metricas.listoParaVenta)
    }

    @Test
    fun `proyecta los dias que faltan para la meta al ritmo actual`() {
        // 300 kg al ingreso (hace 100 dias) y 350 kg hace 50 dias.
        //
        // La GDP se divide por los dias MEDIDOS (del ingreso al ultimo pesaje,
        // 50 dias) y no por los dias en finca: 50 kg / 50 dias = 1.0 kg/dia.
        // Dividir por los 100 dias en finca subestimaria la ganancia, porque
        // los ultimos 50 dias nadie los peso.
        //
        // Faltan 50 kg para los 400 de meta, a 1.0 kg/dia = 50 dias.
        val pesajes = listOf(pesaje("pesaje-1", animal.id, diasAtras = 50, pesoKg = 350.0))

        val metricas = useCase(animal, pesajes, hoy, pesoMetaKg = META)

        assertEquals(1.0, metricas.gdpKgDia, 0.001)
        assertEquals(50L, metricas.diasParaMeta)
        assertEquals(false, metricas.listoParaVenta)
    }

    @Test
    fun `sin ganancia medible no proyecta dias para la meta`() {
        // Sin pesajes no hay ritmo: inventar un numero aqui seria peor que
        // no mostrarlo.
        val metricas = useCase(animal, emptyList(), hoy, pesoMetaKg = META)

        assertEquals(0.0, metricas.gdpKgDia, 0.001)
        assertEquals(null, metricas.diasParaMeta)
    }
}
