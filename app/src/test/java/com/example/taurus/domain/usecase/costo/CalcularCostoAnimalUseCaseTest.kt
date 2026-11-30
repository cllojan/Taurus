package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.TipoMovimiento
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * El reparto del costo entre animales es aritmetica de plata, y es donde un
 * error no se nota: un margen equivocado se lee igual de bien que uno correcto.
 */
class CalcularCostoAnimalUseCaseTest {

    private val hoy = LocalDate.of(2026, 11, 29)
    private val useCase = CalcularCostoAnimalUseCase()

    private val sal = "insumo-sal"
    private val antibiotico = "insumo-antibiotico"
    private val potrero = "potrero-1"

    private fun animal(id: String, precioCompra: Double? = null) = Animal(
        id = id,
        idExplotacion = "explotacion-1",
        codigoInterno = id,
        sexo = Sexo.MACHO,
        fechaIngreso = hoy.minusDays(200),
        pesoIngreso = 300.0,
        precioCompra = precioCompra
    )

    private fun estancia(
        idAnimal: String,
        entrada: LocalDate,
        salida: LocalDate? = null,
        idPotrero: String = potrero,
        anulado: Boolean = false
    ) = Estancia(
        id = "estancia-$idAnimal-$entrada-$idPotrero",
        idAnimal = idAnimal,
        idPotrero = idPotrero,
        fechaEntrada = entrada,
        fechaSalida = salida,
        anulado = anulado
    )

    private fun entrega(
        id: String,
        fecha: LocalDate,
        cantidad: Double,
        idInsumo: String = sal,
        idPotrero: String = potrero,
        anulado: Boolean = false
    ) = Suministro(
        id = id,
        idPotrero = idPotrero,
        idInsumo = idInsumo,
        fecha = fecha,
        cantidad = cantidad,
        anulado = anulado
    )

    private fun compraDe(idInsumo: String, costoUnitario: Double?) = CompraInsumoDetalle(
        idCompraInsumo = "factura-1",
        idInsumo = idInsumo,
        cantidad = 10.0,
        costoUnitario = costoUnitario
    )

    private fun calcular(
        animales: List<Animal>,
        estancias: List<Estancia> = emptyList(),
        suministros: List<Suministro> = emptyList(),
        tratamientos: List<Tratamiento> = emptyList(),
        detalles: List<TratamientoDetalle> = emptyList(),
        movimientos: List<MovimientoInventario> = emptyList(),
        compras: List<CompraInsumoDetalle> = emptyList()
    ) = useCase(
        animales = animales,
        estancias = estancias,
        suministros = suministros,
        tratamientos = tratamientos,
        detallesTratamiento = detalles,
        movimientos = movimientos,
        costoReferenciaInsumo = promedioPorInsumo(compras)
    )

    // --- Costo de referencia del insumo ---

    @Test
    fun `costo de referencia es el promedio de lo pagado`() {
        val promedio = promedioPorInsumo(
            listOf(compraDe(sal, 10.0), compraDe(sal, 20.0), compraDe(antibiotico, 5.0))
        )

        assertEquals(15.0, promedio[sal]!!, 0.001)
        assertEquals(5.0, promedio[antibiotico]!!, 0.001)
    }

    @Test
    fun `linea sin precio no arrastra el promedio hacia cero`() {
        val promedio = promedioPorInsumo(listOf(compraDe(sal, 10.0), compraDe(sal, null)))

        // Si la linea sin precio contara como cero, el promedio seria 5.
        assertEquals(10.0, promedio[sal]!!, 0.001)
    }

    // --- Reparto del alimento del potrero ---

    @Test
    fun `el alimento del potrero se reparte en partes iguales`() {
        val resultado = calcular(
            animales = listOf(animal("a"), animal("b"), animal("c")),
            estancias = listOf(
                estancia("a", hoy.minusDays(30)),
                estancia("b", hoy.minusDays(30)),
                estancia("c", hoy.minusDays(30))
            ),
            // 10 kg de sal a 3 por kilo = 30, entre tres cabezas.
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(10.0, resultado.de("a").costoAlimentacion, 0.001)
        assertEquals(10.0, resultado.de("b").costoAlimentacion, 0.001)
        assertEquals(10.0, resultado.de("c").costoAlimentacion, 0.001)
        assertEquals(30.0, resultado.costoTotal, 0.001)
    }

    @Test
    fun `solo paga el alimento quien estaba en el potrero ese dia`() {
        val resultado = calcular(
            animales = listOf(animal("viejo"), animal("nuevo")),
            estancias = listOf(
                // Se fue antes de la entrega.
                estancia("viejo", hoy.minusDays(60), salida = hoy.minusDays(30)),
                estancia("nuevo", hoy.minusDays(20))
            ),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(0.0, resultado.de("viejo").costoAlimentacion, 0.001)
        assertEquals(30.0, resultado.de("nuevo").costoAlimentacion, 0.001)
    }

    @Test
    fun `el dia del traslado el alimento es del que llega`() {
        val traslado = hoy.minusDays(10)
        val resultado = calcular(
            animales = listOf(animal("sale"), animal("llega")),
            estancias = listOf(
                // fecha_salida EXCLUSIVA, igual que la restriccion de exclusion.
                estancia("sale", hoy.minusDays(60), salida = traslado),
                estancia("llega", traslado)
            ),
            suministros = listOf(entrega("s1", traslado, cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(0.0, resultado.de("sale").costoAlimentacion, 0.001)
        assertEquals(30.0, resultado.de("llega").costoAlimentacion, 0.001)
    }

    @Test
    fun `el alimento de un potrero no se le cobra a los de otro`() {
        val resultado = calcular(
            animales = listOf(animal("aqui"), animal("alla")),
            estancias = listOf(
                estancia("aqui", hoy.minusDays(30)),
                estancia("alla", hoy.minusDays(30), idPotrero = "potrero-2")
            ),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(30.0, resultado.de("aqui").costoAlimentacion, 0.001)
        assertEquals(0.0, resultado.de("alla").costoAlimentacion, 0.001)
    }

    @Test
    fun `una entrega anulada no cuesta nada`() {
        val resultado = calcular(
            animales = listOf(animal("a")),
            estancias = listOf(estancia("a", hoy.minusDays(30))),
            suministros = listOf(
                entrega("s1", hoy.minusDays(10), cantidad = 10.0, anulado = true)
            ),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(0.0, resultado.de("a").costoAlimentacion, 0.001)
    }

    @Test
    fun `una estancia anulada no participa del reparto`() {
        val resultado = calcular(
            animales = listOf(animal("a"), animal("fantasma")),
            estancias = listOf(
                estancia("a", hoy.minusDays(30)),
                estancia("fantasma", hoy.minusDays(30), anulado = true)
            ),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        // Si la anulada contara, cada uno pagaria 15 en vez de 30.
        assertEquals(30.0, resultado.de("a").costoAlimentacion, 0.001)
        assertEquals(0.0, resultado.de("fantasma").costoAlimentacion, 0.001)
    }

    @Test
    fun `una entrega a un potrero vacio no se le cobra a nadie`() {
        val resultado = calcular(
            animales = listOf(animal("a")),
            estancias = listOf(estancia("a", hoy.minusDays(30), idPotrero = "potrero-2")),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(0.0, resultado.de("a").costoAlimentacion, 0.001)
        assertEquals(0.0, resultado.costoTotal, 0.001)
    }

    @Test
    fun `dos estancias duplicadas del mismo animal no le cobran dos veces`() {
        val resultado = calcular(
            animales = listOf(animal("a"), animal("b")),
            estancias = listOf(
                estancia("a", hoy.minusDays(30)),
                // Dato corrupto llegado de otro telefono: PostgreSQL lo impide,
                // SQLite no.
                estancia("a", hoy.minusDays(25)),
                estancia("b", hoy.minusDays(30))
            ),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, 3.0))
        )

        assertEquals(15.0, resultado.de("a").costoAlimentacion, 0.001)
        assertEquals(15.0, resultado.de("b").costoAlimentacion, 0.001)
    }

    // --- Valoracion de la salida ---

    @Test
    fun `el costo congelado en el movimiento gana al promedio de las compras`() {
        val resultado = calcular(
            animales = listOf(animal("a")),
            estancias = listOf(estancia("a", hoy.minusDays(30))),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            movimientos = listOf(
                MovimientoInventario(
                    id = "mov-1",
                    idInsumo = sal,
                    idExplotacion = "explotacion-1",
                    fecha = hoy.minusDays(10),
                    tipo = TipoMovimiento.SALIDA,
                    cantidad = 10.0,
                    // Ese dia la sal costaba 2, no los 8 que cuesta hoy.
                    costoUnitario = 2.0,
                    idSuministro = "s1"
                )
            ),
            compras = listOf(compraDe(sal, 8.0))
        )

        assertEquals(20.0, resultado.de("a").costoAlimentacion, 0.001)
    }

    @Test
    fun `un insumo sin precio deja el costo marcado como incompleto`() {
        val resultado = calcular(
            animales = listOf(animal("a")),
            estancias = listOf(estancia("a", hoy.minusDays(30))),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            compras = listOf(compraDe(sal, null))
        )

        assertEquals(0.0, resultado.de("a").costoAlimentacion, 0.001)
        assertFalse(resultado.completo)
        assertTrue(resultado.insumosSinPrecio.contains(sal))
    }

    // --- Costo de sanidad ---

    @Test
    fun `curar a un animal le carga el costo de lo que se le aplico`() {
        val resultado = calcular(
            animales = listOf(animal("a"), animal("b")),
            tratamientos = listOf(Tratamiento(id = "t1", idAnimal = "a", fecha = hoy.minusDays(5))),
            detalles = listOf(
                TratamientoDetalle(
                    id = "td1",
                    idTratamiento = "t1",
                    idInsumo = antibiotico,
                    cantidadUsada = 20.0
                )
            ),
            compras = listOf(compraDe(antibiotico, 0.5))
        )

        assertEquals(10.0, resultado.de("a").costoSanidad, 0.001)
        assertEquals(0.0, resultado.de("b").costoSanidad, 0.001)
    }

    @Test
    fun `un tratamiento anulado no cuesta nada`() {
        val resultado = calcular(
            animales = listOf(animal("a")),
            tratamientos = listOf(
                Tratamiento(id = "t1", idAnimal = "a", fecha = hoy.minusDays(5), anulado = true)
            ),
            detalles = listOf(
                TratamientoDetalle(
                    id = "td1",
                    idTratamiento = "t1",
                    idInsumo = antibiotico,
                    cantidadUsada = 20.0
                )
            ),
            compras = listOf(compraDe(antibiotico, 0.5))
        )

        assertEquals(0.0, resultado.de("a").costoSanidad, 0.001)
    }

    // --- Costo total y precio minimo ---

    @Test
    fun `el costo total suma compra sanidad y alimentacion`() {
        val resultado = calcular(
            animales = listOf(animal("a", precioCompra = 600.0)),
            estancias = listOf(estancia("a", hoy.minusDays(30))),
            suministros = listOf(entrega("s1", hoy.minusDays(10), cantidad = 10.0)),
            tratamientos = listOf(Tratamiento(id = "t1", idAnimal = "a", fecha = hoy.minusDays(5))),
            detalles = listOf(
                TratamientoDetalle(
                    id = "td1",
                    idTratamiento = "t1",
                    idInsumo = antibiotico,
                    cantidadUsada = 20.0
                )
            ),
            compras = listOf(compraDe(sal, 3.0), compraDe(antibiotico, 0.5))
        )

        val costo = resultado.de("a")
        assertEquals(600.0, costo.costoCompra, 0.001)
        assertEquals(10.0, costo.costoSanidad, 0.001)
        assertEquals(30.0, costo.costoAlimentacion, 0.001)
        assertEquals(640.0, costo.costoTotal, 0.001)
    }

    @Test
    fun `el precio minimo por kilo es el costo entre el peso`() {
        val costo = calcular(animales = listOf(animal("a", precioCompra = 640.0))).de("a")

        assertEquals(1.6, costo.precioMinimoKg(400.0)!!, 0.001)
        // Sin peso no hay precio minimo que calcular.
        assertNull(costo.precioMinimoKg(0.0))
    }

    @Test
    fun `un animal sin nada registrado cuesta cero y no rompe el calculo`() {
        val resultado = calcular(animales = listOf(animal("a")))

        assertEquals(0.0, resultado.de("a").costoTotal, 0.001)
        assertNull(resultado.de("a").precioMinimoKg(400.0))
        assertTrue(resultado.completo)
    }

    @Test
    fun `el costo de un animal que no esta en el hato es cero`() {
        val resultado = calcular(animales = listOf(animal("a")))

        assertEquals(0.0, resultado.de("inexistente").costoTotal, 0.001)
    }
}
