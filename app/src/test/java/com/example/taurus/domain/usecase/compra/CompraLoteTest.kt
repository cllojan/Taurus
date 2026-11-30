package com.example.taurus.domain.usecase.compra

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.OrigenAnimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * El alta de un lote de animales, que es como se compran de verdad.
 *
 * Lo que fijan estas pruebas es el trato de las tres modalidades de precio
 * (quien es el dato y quien el derivado) y que un lote a medio capturar sea un
 * estado valido y no una pérdida.
 */
class CompraLoteTest {

    private val hoy = LocalDate.of(2026, 11, 29)
    private lateinit var repo: AnimalRepositoryFalso
    private lateinit var registrarLote: RegistrarCompraLoteUseCase
    private lateinit var completar: CompletarCapturaLoteUseCase

    @Before
    fun preparar() {
        repo = AnimalRepositoryFalso()
        registrarLote = RegistrarCompraLoteUseCase(repo, GenerarCodigoAnimalUseCase(repo))
        completar = CompletarCapturaLoteUseCase(repo)
    }

    private suspend fun crearLote(
        cantidad: Int = 6,
        modalidad: ModalidadPrecio = ModalidadPrecio.POR_ANIMAL,
        montoLote: Double? = null,
        precioKilo: Double? = null,
        idPotrero: String? = "potrero-1"
    ): ResultadoCompraLote {
        val datos = DatosCompraLote(
            cantidadAnimales = cantidad,
            fecha = hoy,
            idProveedor = "proveedor-1",
            modalidadPrecio = modalidad,
            idPotreroDestino = idPotrero,
            montoTotalLote = montoLote,
            precioPorKilo = precioKilo
        )
        return (registrarLote(datos) as Resultado.Exito).dato
    }

    // --- Paso 1: crear las fichas ---

    @Test
    fun `crea una ficha por animal, numerada de corrido y en el potrero de destino`() = runTest {
        val lote = crearLote(cantidad = 6)

        assertEquals(6, lote.animales.size)
        assertEquals(
            listOf(
                "A-2026-0001", "A-2026-0002", "A-2026-0003",
                "A-2026-0004", "A-2026-0005", "A-2026-0006"
            ),
            lote.animales.map { it.codigoInterno }
        )
        // Todas cuelgan de la misma compra y entran activas.
        assertTrue(lote.animales.all { it.idCompra == lote.idCompra })
        assertTrue(lote.animales.all { it.estado == EstadoAnimal.ACTIVO })
        assertTrue(lote.animales.all { it.origen == OrigenAnimal.COMPRADO })
        // Y cada una con su estancia abierta en el potrero.
        assertEquals(6, repo.estanciasAhora().size)
        assertTrue(repo.estanciasAhora().all { it.idPotrero == "potrero-1" && it.estaAbierta })
    }

    @Test
    fun `las fichas quedan guardadas aunque falten peso y precio`() = runTest {
        val lote = crearLote(cantidad = 4)

        // Esto es lo que hace que una interrupcion en el corral no cueste nada.
        assertEquals(4, repo.animalesAhora().size)
        assertTrue(lote.animales.all { it.pesoIngreso == null })
        // Sin pesos todavia no hay pesajes: no se inventa una medicion.
        assertTrue(repo.pesajes.value.isEmpty())
    }

    @Test
    fun `la numeracion sigue donde quedo el lote anterior`() = runTest {
        crearLote(cantidad = 3)
        val segundo = crearLote(cantidad = 2)

        assertEquals(listOf("A-2026-0004", "A-2026-0005"), segundo.animales.map { it.codigoInterno })
    }

    @Test
    fun `todo el lote se escribe en una sola transaccion`() = runTest {
        crearLote(cantidad = 10)

        // Diez animales, diez estancias y la cabecera: un solo viaje.
        assertEquals(1, repo.altasDeLote)
    }

    @Test
    fun `rechaza una cantidad invalida y una fecha futura`() = runTest {
        val sinAnimales = registrarLote(DatosCompraLote(cantidadAnimales = 0))
        assertTrue(sinAnimales is Resultado.Error)

        val futura = registrarLote(
            DatosCompraLote(cantidadAnimales = 2, fecha = LocalDate.now().plusDays(5))
        )
        assertTrue(futura is Resultado.Error)
    }

    @Test
    fun `exige el dato propio de cada modalidad`() = runTest {
        // Precio de lote sin monto del lote no tiene sentido.
        val sinMonto = registrarLote(
            DatosCompraLote(
                cantidadAnimales = 3,
                modalidadPrecio = ModalidadPrecio.PRECIO_LOTE
            )
        )
        assertTrue(sinMonto is Resultado.Error)

        // Por kilo sin precio por kilo, tampoco.
        val sinPrecioKg = registrarLote(
            DatosCompraLote(
                cantidadAnimales = 3,
                modalidadPrecio = ModalidadPrecio.POR_KILO
            )
        )
        assertTrue(sinPrecioKg is Resultado.Error)
    }

    // --- Paso 2: captura de pesos y precios ---

    @Test
    fun `por animal el precio es el dato y el total del lote es la suma`() = runTest {
        val lote = crearLote(cantidad = 3, modalidad = ModalidadPrecio.POR_ANIMAL)

        val resultado = completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 280.0, precioCompra = 1_400.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 295.0, precioCompra = 1_480.5),
                CapturaAnimal(lote.animales[2].id, pesoIngresoKg = 310.0, precioCompra = 1_550.0)
            )
        )
        assertTrue(resultado is Resultado.Exito)

        val compra = repo.comprasAhora().first()
        assertEquals(3, compra.cantidadAnimales)
        assertEquals(885.0, compra.pesoTotal!!, 0.001)
        assertEquals(4_430.5, compra.montoTotal!!, 0.001)
    }

    @Test
    fun `por kilo el precio de cada animal sale de su peso`() = runTest {
        val lote = crearLote(
            cantidad = 2,
            modalidad = ModalidadPrecio.POR_KILO,
            precioKilo = 2.50
        )

        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 300.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 250.0)
            )
        )

        val animales = repo.animalesAhora().sortedBy { it.codigoInterno }
        // El precio por kilo se reconstruye de la cabecera, no se teclea aqui.
        assertEquals(750.0, animales[0].precioCompra!!, 0.01)
        assertEquals(625.0, animales[1].precioCompra!!, 0.01)
        assertEquals(1_375.0, repo.comprasAhora().first().montoTotal!!, 0.01)
    }

    @Test
    fun `precio de lote se reparte en proporcion al peso`() = runTest {
        // 1000 por el lote; uno pesa el doble que el otro, luego paga el doble.
        val lote = crearLote(
            cantidad = 2,
            modalidad = ModalidadPrecio.PRECIO_LOTE,
            montoLote = 1_000.0
        )

        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 400.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 200.0)
            )
        )

        val animales = repo.animalesAhora().sortedBy { it.codigoInterno }
        assertEquals(666.67, animales[0].precioCompra!!, 0.01)
        assertEquals(333.33, animales[1].precioCompra!!, 0.01)
        // El monto de la cabecera es el dato original y NO se recalcula.
        assertEquals(1_000.0, repo.comprasAhora().first().montoTotal!!, 0.001)
    }

    @Test
    fun `precio de lote sin pesos todavia reparte en partes iguales`() = runTest {
        val lote = crearLote(
            cantidad = 4,
            modalidad = ModalidadPrecio.PRECIO_LOTE,
            montoLote = 1_000.0
        )

        // El reparto parejo ya viene del paso 1, antes de pesar.
        assertTrue(lote.animales.all { it.precioCompra == 250.0 })
    }

    @Test
    fun `el peso capturado queda tambien en el historial de pesajes`() = runTest {
        val lote = crearLote(cantidad = 2)

        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 280.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 290.0)
            )
        )

        // Sin esto la GDP no tendria medicion base de donde partir.
        assertEquals(2, repo.pesajes.value.size)
        assertTrue(repo.pesajes.value.all { it.fecha == hoy })
        // El peso de compra se estima mirando al animal, no con bascula.
        assertTrue(repo.pesajes.value.all { it.metodo == MetodoPeso.OJO })
    }

    @Test
    fun `guardar a medias es valido y la cabecera cuadra con lo capturado`() = runTest {
        val lote = crearLote(cantidad = 5, modalidad = ModalidadPrecio.POR_ANIMAL)

        // Solo dos de cinco: en el campo interrumpen.
        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 280.0, precioCompra = 1_400.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 300.0, precioCompra = 1_500.0)
            )
        )

        val compra = repo.comprasAhora().first()
        // La cantidad mira al lote completo; los totales, a lo que hay.
        assertEquals(5, compra.cantidadAnimales)
        assertEquals(580.0, compra.pesoTotal!!, 0.001)
        assertEquals(2_900.0, compra.montoTotal!!, 0.001)
        // Los tres que faltan siguen ahi, en blanco y listos para completarse.
        assertEquals(3, repo.animalesAhora().count { it.pesoIngreso == null })
    }

    @Test
    fun `volver a capturar corrige en vez de duplicar`() = runTest {
        val lote = crearLote(cantidad = 1, modalidad = ModalidadPrecio.POR_ANIMAL)
        val id = lote.animales.first().id

        completar(lote.idCompra, listOf(CapturaAnimal(id, 280.0, 1_400.0)))
        completar(lote.idCompra, listOf(CapturaAnimal(id, 305.0, 1_500.0)))

        assertEquals(1, repo.animalesAhora().size)
        assertEquals(305.0, repo.animalesAhora().first().pesoIngreso!!, 0.001)
        // Un pesaje por animal y dia: la correccion reemplaza, no agrega.
        assertEquals(1, repo.pesajes.value.size)
        assertEquals(305.0, repo.pesajes.value.first().pesoKg, 0.001)
    }

    @Test
    fun `la captura permite poner arete y apodo sin borrar lo que ya habia`() = runTest {
        val lote = crearLote(cantidad = 2)
        val primero = lote.animales[0].id

        completar(lote.idCompra, listOf(CapturaAnimal(primero, arete = "EC-1001", apodo = "El Manchado")))
        // Una segunda pasada que solo trae el peso no debe perder el arete.
        completar(lote.idCompra, listOf(CapturaAnimal(primero, pesoIngresoKg = 280.0)))

        val animal = repo.animalesAhora().first { it.id == primero }
        assertEquals("EC-1001", animal.arete)
        assertEquals("El Manchado", animal.apodo)
        assertEquals(280.0, animal.pesoIngreso!!, 0.001)
    }

    @Test
    fun `rechaza un animal que no pertenece a la compra`() = runTest {
        val lote = crearLote(cantidad = 2)

        val resultado = completar(
            lote.idCompra,
            listOf(CapturaAnimal("animal-de-otro-lote", pesoIngresoKg = 300.0))
        )

        assertTrue(resultado is Resultado.Error)
    }

    @Test
    fun `rechaza pesos imposibles antes de que los rechace el servidor`() = runTest {
        val lote = crearLote(cantidad = 1)
        val id = lote.animales.first().id

        // El CHECK del esquema es peso_kg < 2000: un cero de mas es facil en el
        // corral, y el error del servidor llegaria horas despues.
        assertTrue(completar(lote.idCompra, listOf(CapturaAnimal(id, 2_800.0))) is Resultado.Error)
        assertTrue(completar(lote.idCompra, listOf(CapturaAnimal(id, -5.0))) is Resultado.Error)
        assertTrue(
            completar(lote.idCompra, listOf(CapturaAnimal(id, 300.0, precioCompra = -1.0)))
                is Resultado.Error
        )
    }

    // --- Lectura del avance ---

    @Test
    fun `el avance de la captura distingue lo que falta`() = runTest {
        val lote = crearLote(cantidad = 4, modalidad = ModalidadPrecio.POR_ANIMAL)
        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(lote.animales[0].id, pesoIngresoKg = 280.0, precioCompra = 1_400.0),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 300.0)
            )
        )

        val animales = repo.animalesAhora()
        val vista = CompraConAnimales(compra = repo.comprasAhora().first(), animales = animales)

        assertEquals(4, vista.total)
        assertEquals(2, vista.conPeso)
        assertEquals(1, vista.conPrecio)
        assertTrue(vista.incompleta)
        assertTrue(vista.precioSeCaptura)
        assertEquals(580.0, vista.pesoTotalKg, 0.001)
        assertNotNull(vista.precioPorKgEfectivo)
    }

    @Test
    fun `sin potrero de destino el lote se crea igual, sin ubicar`() = runTest {
        val lote = crearLote(cantidad = 3, idPotrero = null)

        assertEquals(3, lote.animales.size)
        assertTrue(repo.estanciasAhora().isEmpty())
        // Y no se inventa una estancia a medias.
        assertNull(repo.estanciasAhora().firstOrNull())
    }

    // --- Reparto del lote entre potreros ---
    //
    // Se compran viejos y jovenes en la misma compra: los viejos pasan a
    // engorde y los jovenes se quedan en desarrollo, y la separacion se hace el
    // mismo dia. El lote sigue siendo UNA compra -- es lo que dice con quien
    // llegaron -- aunque queden en dos potreros distintos.

    @Test
    fun `el lote se puede repartir entre dos potreros en la misma captura`() = runTest {
        val lote = crearLote(cantidad = 4, idPotrero = "desarrollo-1")

        completar(
            lote.idCompra,
            listOf(
                // Los dos viejos, directo a engorde.
                CapturaAnimal(lote.animales[0].id, idPotreroDestino = "engorde-a"),
                CapturaAnimal(lote.animales[1].id, idPotreroDestino = "engorde-a")
                // Los otros dos no se tocan: se quedan donde entraron.
            )
        )

        val porAnimal = repo.estanciasAhora().associateBy { it.idAnimal }
        assertEquals("engorde-a", porAnimal[lote.animales[0].id]?.idPotrero)
        assertEquals("engorde-a", porAnimal[lote.animales[1].id]?.idPotrero)
        assertEquals("desarrollo-1", porAnimal[lote.animales[2].id]?.idPotrero)
        assertEquals("desarrollo-1", porAnimal[lote.animales[3].id]?.idPotrero)
    }

    @Test
    fun `repartir el lote corrige la estancia, no abre una segunda`() = runTest {
        val lote = crearLote(cantidad = 3, idPotrero = "desarrollo-1")
        val entrada = repo.estanciasAhora().first { it.idAnimal == lote.animales[0].id }

        completar(
            lote.idCompra,
            listOf(CapturaAnimal(lote.animales[0].id, idPotreroDestino = "engorde-a"))
        )

        // Tres animales, tres estancias: el animal nunca estuvo en el potrero
        // comun, asi que no corresponde inventarle un paso por ahi. Una
        // estancia de mas ensuciaria el reparto del costo del alimento, que
        // mira quien estaba en cada potrero cada dia.
        assertEquals(3, repo.estanciasAhora().size)

        val corregida = repo.estanciasAhora().first { it.idAnimal == lote.animales[0].id }
        assertEquals(entrada.id, corregida.id)
        assertEquals("engorde-a", corregida.idPotrero)
        // La fecha de entrada no se mueve: sigue siendo el dia de la compra.
        assertEquals(entrada.fechaEntrada, corregida.fechaEntrada)
        assertTrue(corregida.estaAbierta)
    }

    @Test
    fun `el destino se puede capturar junto con el peso y el precio`() = runTest {
        val lote = crearLote(cantidad = 2, idPotrero = "desarrollo-1")

        completar(
            lote.idCompra,
            listOf(
                CapturaAnimal(
                    lote.animales[0].id,
                    pesoIngresoKg = 410.0,
                    precioCompra = 2_050.0,
                    idPotreroDestino = "engorde-a"
                ),
                CapturaAnimal(lote.animales[1].id, pesoIngresoKg = 260.0, precioCompra = 1_300.0)
            )
        )

        val vista = CompraConAnimales(
            compra = repo.comprasAhora().first(),
            animales = repo.animalesAhora()
        )
        assertEquals(2, vista.conPeso)
        assertEquals(2, vista.conPrecio)

        val porAnimal = repo.estanciasAhora().associateBy { it.idAnimal }
        assertEquals("engorde-a", porAnimal[lote.animales[0].id]?.idPotrero)
        assertEquals("desarrollo-1", porAnimal[lote.animales[1].id]?.idPotrero)
    }

    @Test
    fun `un lote sin potrero recibe su estancia al elegirle destino`() = runTest {
        // El lote se puede registrar sin potrero -- es un estado valido -- y
        // entonces el animal no tiene ninguna estancia. Elegirle potrero en el
        // paso 2 no es corregir: es ubicarlo por primera vez.
        val lote = crearLote(cantidad = 2, idPotrero = null)
        assertTrue(repo.estanciasAhora().isEmpty())

        completar(
            lote.idCompra,
            listOf(CapturaAnimal(lote.animales[0].id, idPotreroDestino = "engorde-a"))
        )

        val creadas = repo.estanciasAhora()
        assertEquals(1, creadas.size)
        assertEquals(lote.animales[0].id, creadas.first().idAnimal)
        assertEquals("engorde-a", creadas.first().idPotrero)
        // Entra el dia que entro el animal, no el dia de la captura.
        assertEquals(lote.animales[0].fechaIngreso, creadas.first().fechaEntrada)
        assertTrue(creadas.first().estaAbierta)
    }

    @Test
    fun `un animal ya trasladado no se reescribe desde la captura`() = runTest {
        val lote = crearLote(cantidad = 2, idPotrero = "desarrollo-1")
        val animal = lote.animales[0]

        // El animal ya rota de potrero: se cierra su estancia y se abre otra.
        val entrada = repo.estanciasAhora().first { it.idAnimal == animal.id }
        repo.guardarEstancia(entrada.copy(fechaSalida = hoy.plusDays(30)))
        repo.guardarEstancia(
            Estancia(
                idAnimal = animal.id,
                idPotrero = "desarrollo-2",
                fechaEntrada = hoy.plusDays(30)
            )
        )

        completar(lote.idCompra, listOf(CapturaAnimal(animal.id, idPotreroDestino = "engorde-a")))

        // La pantalla de compra deja de ser el sitio para decidir donde esta un
        // animal que ya se movio: eso es un traslado y tiene su pantalla.
        // Reescribir la entrada aqui borraria el paso por desarrollo-1.
        val suyas = repo.estanciasAhora().filter { it.idAnimal == animal.id }
        assertEquals(2, suyas.size)
        assertEquals(
            listOf("desarrollo-1", "desarrollo-2"),
            suyas.sortedBy { it.fechaEntrada }.map { it.idPotrero }
        )
    }
}
