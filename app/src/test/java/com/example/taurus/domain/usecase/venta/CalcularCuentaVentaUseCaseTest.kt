package com.example.taurus.domain.usecase.venta

import com.example.taurus.domain.model.ModalidadPrecio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * El reparto del dinero de una venta entre sus animales.
 *
 * Estas pruebas no existian cuando la aritmetica vivia en el ViewModel, y de
 * ahi salieron dos defectos reales: la modalidad por animal daba total cero y
 * no dejaba guardar nunca, y al pasar por otra modalidad y volver guardaba un
 * total equivocado. Ninguno de los dos se podia probar sin levantar la pantalla.
 *
 * La propiedad que mas importa es que **la cabecera cuadre con el detalle**:
 * PostgreSQL rechaza la venta entera con un trigger diferido si el total
 * declarado no es la suma de sus filas.
 */
class CalcularCuentaVentaUseCaseTest {

    private val calcular = CalcularCuentaVentaUseCase()

    private fun linea(id: String, peso: Double? = null, precio: Double? = null) =
        LineaVenta(idAnimal = id, pesoKg = peso, precioAnimal = precio)

    // ------------------------------------------------------------ Por kilo

    @Test
    fun `por kilo el subtotal es peso por precio`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 400.0), linea("b", peso = 380.0)),
                precioPorKilo = 2.10
            )
        )

        assertEquals(840.0, cuenta.subtotales[0].subtotal, 0.001)
        assertEquals(798.0, cuenta.subtotales[1].subtotal, 0.001)
        assertEquals(780.0, cuenta.pesoTotal, 0.001)
        assertEquals(1_638.0, cuenta.montoTotal, 0.001)
        // El precio por kilo se acordo: es el dato, no se deduce.
        assertEquals(2.10, cuenta.subtotales[0].precioKg!!, 0.001)
        assertTrue(cuenta.completa)
    }

    @Test
    fun `por kilo sin precio el total es cero y la cuenta no esta completa`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 400.0))
            )
        )

        assertEquals(0.0, cuenta.montoTotal, 0.001)
        assertFalse(cuenta.completa)
    }

    // ------------------------------------------------------ Precio del lote

    @Test
    fun `con precio de lote se reparte en proporcion al peso`() {
        // "Por los tres, 1000, cerrado." El toro grande se lleva mas.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.PRECIO_LOTE,
                lineas = listOf(
                    linea("chico", peso = 300.0),
                    linea("mediano", peso = 350.0),
                    linea("grande", peso = 360.0)
                ),
                montoLote = 1_000.0
            )
        )

        assertEquals(1_010.0, cuenta.pesoTotal, 0.001)
        assertEquals(297.03, cuenta.subtotales[0].subtotal, 0.001)
        assertEquals(346.53, cuenta.subtotales[1].subtotal, 0.001)
        assertEquals(356.44, cuenta.subtotales[2].subtotal, 0.001)
        // Y el reparto respeta el orden de los pesos.
        assertTrue(cuenta.subtotales[0].subtotal < cuenta.subtotales[2].subtotal)
    }

    @Test
    fun `con precio de lote el precio por kilo se deduce`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.PRECIO_LOTE,
                lineas = listOf(linea("a", peso = 400.0), linea("b", peso = 400.0)),
                montoLote = 1_680.0
            )
        )

        // 1680 entre 800 kg: 2.10 el kilo, aunque nadie lo haya dicho. Es la
        // cifra con la que se compara una venta contra otra.
        assertEquals(2.10, cuenta.subtotales[0].precioKg!!, 0.001)
        assertEquals(2.10, cuenta.precioPorKgEfectivo!!, 0.001)
    }

    @Test
    fun `el total que se guarda es la suma del detalle, no el tecleado`() {
        // Tres animales iguales y 100 cerrados: 33.333 cada uno, que redondeado
        // suma 99.99. Se guarda 99.99 y no 100, porque PostgreSQL rechaza con un
        // trigger diferido una cabecera que no cuadre con sus filas. Un centavo
        // de diferencia con lo tecleado es mejor que una venta que no entra.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.PRECIO_LOTE,
                lineas = listOf(
                    linea("a", peso = 1.0),
                    linea("b", peso = 1.0),
                    linea("c", peso = 1.0)
                ),
                montoLote = 100.0
            )
        )

        assertEquals(99.99, cuenta.montoTotal, 0.001)
        assertEquals(cuenta.subtotales.sumOf { it.subtotal }, cuenta.montoTotal, 0.0001)
    }

    // ----------------------------------------------------------- Por animal

    @Test
    fun `por animal el precio tecleado es el dato y el total es la suma`() {
        // Cada cabeza se negocia aparte: repartir un total borraria la
        // diferencia que se negocio.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_ANIMAL,
                lineas = listOf(
                    linea("a", peso = 400.0, precio = 900.0),
                    linea("b", peso = 400.0, precio = 780.0)
                )
            )
        )

        assertEquals(900.0, cuenta.subtotales[0].subtotal, 0.001)
        assertEquals(780.0, cuenta.subtotales[1].subtotal, 0.001)
        assertEquals(1_680.0, cuenta.montoTotal, 0.001)
        // Dos animales del mismo peso con precios distintos dan precios por
        // kilo distintos. Eso es justamente lo que se quiere conservar.
        assertEquals(2.25, cuenta.subtotales[0].precioKg!!, 0.001)
        assertEquals(1.95, cuenta.subtotales[1].precioKg!!, 0.001)
        assertTrue(cuenta.completa)
    }

    @Test
    fun `por animal el campo de precio por kilo no influye`() {
        // Era el defecto: el total se calculaba multiplicando el precio por
        // kilo -- un campo que en esta modalidad no se muestra -- por el numero
        // de cabezas. Quedaba en cero, o peor, con un valor arrastrado de otra
        // modalidad.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_ANIMAL,
                lineas = listOf(linea("a", peso = 400.0, precio = 900.0)),
                precioPorKilo = 2.10,
                montoLote = 5_000.0
            )
        )

        assertEquals(900.0, cuenta.montoTotal, 0.001)
    }

    @Test
    fun `por animal un precio faltante se cuenta y deja la cuenta incompleta`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_ANIMAL,
                lineas = listOf(
                    linea("a", peso = 400.0, precio = 900.0),
                    linea("b", peso = 380.0)
                )
            )
        )

        assertEquals(1, cuenta.sinPrecio)
        assertFalse(cuenta.completa)
    }

    @Test
    fun `en las otras modalidades no se cuentan precios faltantes`() {
        // El precio por animal no se pide, asi que su ausencia no es una falta.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 400.0)),
                precioPorKilo = 2.10
            )
        )

        assertEquals(0, cuenta.sinPrecio)
        assertTrue(cuenta.completa)
    }

    // ------------------------------------------------------- Pesos faltantes

    @Test
    fun `un animal sin peso se cuenta y no entra en el detalle`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 400.0), linea("b")),
                precioPorKilo = 2.10
            )
        )

        assertEquals(1, cuenta.sinPeso)
        assertEquals(1, cuenta.subtotales.size)
        assertEquals("a", cuenta.subtotales.single().idAnimal)
        // Sin el peso de uno no se puede facturar el grupo.
        assertFalse(cuenta.completa)
    }

    @Test
    fun `un peso en cero cuenta como faltante`() {
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 0.0)),
                precioPorKilo = 2.10
            )
        )

        assertEquals(1, cuenta.sinPeso)
        assertTrue(cuenta.subtotales.isEmpty())
        assertFalse(cuenta.completa)
    }

    // --------------------------------------------------------- Casos borde

    @Test
    fun `una venta sin animales da una cuenta vacia y no completa`() {
        val cuenta = calcular(BorradorVenta(modalidadPrecio = ModalidadPrecio.POR_KILO))

        assertTrue(cuenta.subtotales.isEmpty())
        assertEquals(0.0, cuenta.pesoTotal, 0.001)
        assertEquals(0.0, cuenta.montoTotal, 0.001)
        assertEquals(0, cuenta.cantidadAnimales)
        assertNull(cuenta.precioPorKgEfectivo)
        assertFalse(cuenta.completa)
    }

    @Test
    fun `el dinero se redondea a centavos`() {
        // 333.33 kg a 2.10 son 699.993: en el esquema el dinero lleva dos
        // decimales, y arrastrar milesimas hace que la suma del detalle no
        // cuadre con el total.
        val cuenta = calcular(
            BorradorVenta(
                modalidadPrecio = ModalidadPrecio.POR_KILO,
                lineas = listOf(linea("a", peso = 333.33)),
                precioPorKilo = 2.10
            )
        )

        assertEquals(699.99, cuenta.subtotales.single().subtotal, 0.0001)
    }

    @Test
    fun `la cabecera siempre cuadra con el detalle`() {
        // La invariante que decide si PostgreSQL acepta la venta, en las tres
        // modalidades.
        val lineas = listOf(
            linea("a", peso = 412.0, precio = 865.20),
            linea("b", peso = 437.5, precio = 918.75),
            linea("c", peso = 418.0, precio = 877.80)
        )

        listOf(
            BorradorVenta(ModalidadPrecio.POR_KILO, lineas, precioPorKilo = 2.10),
            BorradorVenta(ModalidadPrecio.PRECIO_LOTE, lineas, montoLote = 2_661.75),
            BorradorVenta(ModalidadPrecio.POR_ANIMAL, lineas)
        ).forEach { borrador ->
            val cuenta = calcular(borrador)
            assertEquals(
                borrador.modalidadPrecio.name,
                cuenta.subtotales.sumOf { it.subtotal },
                cuenta.montoTotal,
                0.0001
            )
            assertEquals(
                borrador.modalidadPrecio.name,
                cuenta.subtotales.sumOf { it.pesoKg },
                cuenta.pesoTotal,
                0.0001
            )
        }
    }
}
