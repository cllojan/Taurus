package com.example.taurus.domain.usecase.venta

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.repository.ComercialRepository
import com.example.taurus.domain.usecase.compra.AnimalRepositoryFalso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * La venta cuadra la cabecera con su detalle y no deja pasar lo que el servidor
 * rechazaria despues.
 *
 * Importa porque entre el telefono y PostgreSQL hay horas de distancia: una
 * fila mal formada se acepta en el potrero y vuelve como error de
 * sincronizacion cuando ya nadie recuerda de que venta se trataba.
 */
class RegistrarVentaUseCaseTest {

    private val hoy = LocalDate.of(2026, 11, 29)

    private lateinit var animales: AnimalRepositoryFalso
    private lateinit var comercial: ComercialFalso
    private lateinit var registrar: RegistrarVentaUseCase

    @Before
    fun preparar() {
        animales = AnimalRepositoryFalso()
        comercial = ComercialFalso()
        registrar = RegistrarVentaUseCase(comercial, animales, CalcularCuentaVentaUseCase())

        animales.sembrar(animales = listOf(toro("a"), toro("b")))
    }

    private fun toro(id: String) = Animal(
        id = id,
        idExplotacion = "explotacion-1",
        codigoInterno = id.uppercase(),
        sexo = Sexo.MACHO,
        fechaIngreso = hoy.minusDays(200),
        pesoIngreso = 300.0,
        precioCompra = 600.0,
        estado = EstadoAnimal.ACTIVO
    )

    private fun borrador(
        modalidad: ModalidadPrecio = ModalidadPrecio.POR_KILO,
        lineas: List<LineaVenta>,
        precioPorKilo: Double? = null,
        montoLote: Double? = null
    ) = BorradorVenta(
        modalidadPrecio = modalidad,
        lineas = lineas,
        precioPorKilo = precioPorKilo,
        montoLote = montoLote
    )

    private fun linea(idAnimal: String, peso: Double? = null, precio: Double? = null) =
        LineaVenta(idAnimal = idAnimal, pesoKg = peso, precioAnimal = precio)

    private suspend fun registrarDe(borradorVenta: BorradorVenta) =
        registrar(borrador = borradorVenta, idCliente = "cliente-1", fecha = hoy)

    @Test
    fun `la cabecera se deriva del detalle`() = runTest {
        val resultado = registrarDe(
            borrador(lineas = listOf(linea("a", 400.0), linea("b", 380.0)), precioPorKilo = 2.10)
        )

        assertTrue(resultado is Resultado.Exito)
        val guardada = comercial.ventas.value.single()
        assertEquals(2, guardada.cantidadAnimales)
        assertEquals(780.0, guardada.pesoTotal!!, 0.001)
        // 780 kg a 2.10: la cabecera no se teclea, se suma del detalle.
        assertEquals(1_638.0, guardada.montoTotal!!, 0.001)
    }

    @Test
    fun `un animal sin precio no se guarda`() = runTest {
        // `venta_animal.subtotal` es NOT NULL en el esquema: una fila sin precio
        // se aceptaria aqui y el servidor la rechazaria horas despues, al
        // sincronizar.
        val resultado = registrarDe(
            borrador(
                modalidad = ModalidadPrecio.POR_ANIMAL,
                lineas = listOf(linea("a", 400.0, precio = 900.0), linea("b", 380.0))
            )
        )

        assertTrue(resultado is Resultado.Error)
        assertTrue(comercial.ventas.value.isEmpty())
    }

    @Test
    fun `un animal sin peso facturado no se guarda`() = runTest {
        val resultado = registrarDe(
            borrador(lineas = listOf(linea("a", 400.0), linea("b")), precioPorKilo = 2.10)
        )

        assertTrue(resultado is Resultado.Error)
        assertTrue(comercial.ventas.value.isEmpty())
    }

    @Test
    fun `por animal el subtotal tecleado es el que manda`() = runTest {
        // Cada cabeza se negocia aparte: repartir un total entre las dos
        // borraria justamente esa diferencia.
        val resultado = registrarDe(
            borrador(
                modalidad = ModalidadPrecio.POR_ANIMAL,
                lineas = listOf(linea("a", 400.0, precio = 900.0), linea("b", 380.0, precio = 780.0))
            )
        )

        assertTrue(resultado is Resultado.Exito)
        val guardada = comercial.ventas.value.single()
        assertEquals(1_680.0, guardada.montoTotal!!, 0.001)
        assertEquals(
            listOf(900.0, 780.0),
            comercial.detalles.value.map { it.subtotal }
        )
    }

    @Test
    fun `no se vende un animal que ya salio del inventario`() = runTest {
        animales.sembrar(
            animales = listOf(
                toro("a").copy(estado = EstadoAnimal.VENDIDO, fechaSalida = hoy.minusDays(5))
            )
        )

        val resultado = registrarDe(
            borrador(lineas = listOf(linea("a", 400.0)), precioPorKilo = 2.10)
        )

        assertTrue(resultado is Resultado.Error)
        assertTrue(comercial.ventas.value.isEmpty())
    }

    @Test
    fun `no se repite un animal en el mismo detalle`() = runTest {
        // Un animal se vende una sola vez: es la clave candidata de venta_animal.
        val resultado = registrarDe(
            borrador(lineas = listOf(linea("a", 400.0), linea("a", 400.0)), precioPorKilo = 2.10)
        )

        assertTrue(resultado is Resultado.Error)
        assertTrue(comercial.ventas.value.isEmpty())
    }

    @Test
    fun `un peso de venta en cero no pasa`() = runTest {
        val resultado = registrarDe(
            borrador(lineas = listOf(linea("a", 0.0)), precioPorKilo = 2.10)
        )

        assertTrue(resultado is Resultado.Error)
    }

    @Test
    fun `una venta sin animales no pasa`() = runTest {
        assertTrue(registrarDe(borrador(lineas = emptyList())) is Resultado.Error)
    }

    @Test
    fun `en venta por kilo el precio por kilo es obligatorio`() = runTest {
        val resultado = registrarDe(borrador(lineas = listOf(linea("a", 400.0))))

        assertTrue(resultado is Resultado.Error)
    }

    @Test
    fun `una venta con fecha futura no pasa`() = runTest {
        // El futuro se mide contra el reloj de verdad, no contra `hoy`: con una
        // fecha fija la prueba caduca sola el dia que el calendario la alcanza
        // -- que es exactamente lo que paso con `hoy.plusDays(1)`.
        val resultado = registrar(
            borrador = borrador(lineas = listOf(linea("a", 400.0)), precioPorKilo = 2.10),
            fecha = LocalDate.now().plusDays(1)
        )

        assertTrue(resultado is Resultado.Error)
        assertTrue(comercial.ventas.value.isEmpty())
    }

    @Test
    fun `el metodo de peso se copia a todas las filas`() = runTest {
        // La forma de pesar es una sola para el grupo: no cambia de un animal
        // al siguiente.
        val resultado = registrar(
            borrador = borrador(
                lineas = listOf(linea("a", 400.0), linea("b", 380.0)),
                precioPorKilo = 2.10
            ),
            metodoPeso = MetodoPeso.BASCULA
        )

        assertTrue(resultado is Resultado.Exito)
        assertTrue(comercial.detalles.value.all { it.metodoPeso == MetodoPeso.BASCULA })
    }

    @Test
    fun `sin metodo declarado las filas quedan sin metodo`() = runTest {
        // Antes se guardaba "bascula" por defecto, que era mentira en una finca
        // que todavia pesa a ojo.
        registrarDe(borrador(lineas = listOf(linea("a", 400.0)), precioPorKilo = 2.10))

        assertTrue(comercial.detalles.value.all { it.metodoPeso == null })
    }

    @Test
    fun `una nota en blanco se guarda como nula`() = runTest {
        registrar(
            borrador = borrador(lineas = listOf(linea("a", 400.0)), precioPorKilo = 2.10),
            observaciones = "   "
        )

        assertNull(comercial.ventas.value.single().observaciones)
    }

    /** Doble de la seccion comercial: guarda en memoria y deja mirar lo escrito. */
    private class ComercialFalso : ComercialRepository {
        val ventas = MutableStateFlow<List<Venta>>(emptyList())
        val detalles = MutableStateFlow<List<VentaAnimal>>(emptyList())

        override fun observarVentas(): Flow<List<Venta>> = ventas
        override fun observarDetallesVenta(): Flow<List<VentaAnimal>> = detalles
        override fun observarAnimalesDeVenta(idVenta: String): Flow<List<VentaAnimal>> =
            flowOf(detalles.value.filter { it.idVenta == idVenta })

        override fun observarCostos(): Flow<List<Costo>> = flowOf(emptyList())
        override fun observarCostoTotalDesde(desde: LocalDate): Flow<Double> = flowOf(0.0)

        override suspend fun registrarVenta(
            venta: Venta,
            detalles: List<VentaAnimal>
        ): String {
            ventas.value = ventas.value + venta
            this.detalles.value = this.detalles.value + detalles
            return venta.id
        }

        override suspend fun guardarCosto(costo: Costo): String = costo.id
        override suspend fun eliminarVenta(id: String) {
            ventas.value = ventas.value.filterNot { it.id == id }
        }
    }
}
