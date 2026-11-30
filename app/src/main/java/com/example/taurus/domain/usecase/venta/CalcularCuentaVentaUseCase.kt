package com.example.taurus.domain.usecase.venta

import com.example.taurus.domain.model.ModalidadPrecio

/**
 * Un animal puesto en la venta.
 *
 * Los dos valores llegan ya resueltos a numero y **en kilogramos**: quien
 * teclea lo hace en la unidad de la finca, y convertir texto es trabajo de la
 * pantalla. Aqui solo entra aritmetica.
 */
data class LineaVenta(
    val idAnimal: String,
    /**
     * Peso FACTURADO, el que se cobra.
     *
     * Es un acuerdo, no una medicion: el comprador regatea y un toro de 300 kg
     * se factura en 250. Null cuando todavia no se sabe.
     */
    val pesoKg: Double? = null,
    /**
     * Precio cerrado de este animal, solo en [ModalidadPrecio.POR_ANIMAL].
     *
     * En las otras dos modalidades se ignora, porque el subtotal se deriva.
     */
    val precioAnimal: Double? = null
)

/**
 * Los numeros de una venta tal como se van tecleando.
 *
 * Lo que se acordo esta en UNA de las tres modalidades, y las otras dos cifras
 * salen de esa. [precioPorKilo] y [montoLote] son nulables porque cada una
 * pertenece a su modalidad.
 */
data class BorradorVenta(
    val modalidadPrecio: ModalidadPrecio,
    val lineas: List<LineaVenta> = emptyList(),
    /** Solo en [ModalidadPrecio.POR_KILO]: los $ por kilo acordados. */
    val precioPorKilo: Double? = null,
    /** Solo en [ModalidadPrecio.PRECIO_LOTE]: el total cerrado por el grupo. */
    val montoLote: Double? = null
)

/** Lo que le toca a un animal de la venta, ya calculado. */
data class SubtotalVenta(
    val idAnimal: String,
    val pesoKg: Double,
    /**
     * Precio por kilo de esta linea.
     *
     * Acordado en [ModalidadPrecio.POR_KILO]; en las otras dos **deducido**
     * (subtotal entre peso), porque es la cifra con la que se compara una venta
     * contra otra y contra lo que pide el mercado.
     */
    val precioKg: Double?,
    val subtotal: Double
)

/**
 * La cuenta de la venta: los subtotales y los totales que cuadran con ellos.
 *
 * [completa] dice si se puede registrar. Se expone en vez de devolver un error
 * porque la pantalla la consulta en cada tecla para habilitar el boton, y un
 * [com.example.taurus.core.common.Resultado] en ese camino obligaria a tratar
 * "todavia no termino de escribir" como un fallo.
 */
data class CuentaVenta(
    val subtotales: List<SubtotalVenta> = emptyList(),
    val pesoTotal: Double = 0.0,
    val montoTotal: Double = 0.0,
    /** Animales a los que falta el precio. Solo pasa en la modalidad por animal. */
    val sinPrecio: Int = 0,
    /** Animales a los que falta el peso facturado. */
    val sinPeso: Int = 0
) {
    val cantidadAnimales: Int get() = subtotales.size

    /** Precio por kilo efectivo del grupo: con que se compara la venta. */
    val precioPorKgEfectivo: Double?
        get() = if (pesoTotal > 0.0 && montoTotal > 0.0) montoTotal / pesoTotal else null

    val completa: Boolean
        get() = subtotales.isNotEmpty() &&
            pesoTotal > 0.0 &&
            montoTotal > 0.0 &&
            sinPrecio == 0 &&
            sinPeso == 0
}

/**
 * Reparte el dinero de una venta entre sus animales.
 *
 * Es el espejo del reparto de la compra, y vive en el dominio por la misma
 * razon: **es aritmetica de plata**. Estuvo en el ViewModel y de ahi salieron
 * dos defectos reales -- la modalidad por animal multiplicaba el precio por
 * kilo por el numero de cabezas, asi que el total era cero y el boton de
 * guardar no se habilitaba nunca; y al pasar por otra modalidad y volver, se
 * guardaba un total equivocado. Ninguno de los dos se podia probar sin levantar
 * la pantalla.
 *
 * Es una funcion pura: recibe numeros y devuelve numeros.
 *
 * ## Las tres modalidades
 *
 * De los tres valores de una venta -- peso total, precio por kilo y monto
 * total -- **solo uno se acordo**; los otros dos salen de el. La modalidad dice
 * cual fue, y de ahi sale quien es el dato y quien el derivado:
 *
 * - **Por kilo**: el dato es el precio por kilo. Subtotal = peso x precio.
 * - **Precio del lote**: el dato es el monto total, y se reparte entre los
 *   animales **en proporcion a su peso**, igual que en la compra. El toro
 *   grande se lleva una tajada mayor, que es lo que refleja el trato.
 * - **Por animal**: el dato es el precio de cada uno y el total es la suma. No
 *   se reparte nada: repartir borraria justamente la diferencia que se negocio
 *   cabeza por cabeza.
 */
class CalcularCuentaVentaUseCase {

    operator fun invoke(borrador: BorradorVenta): CuentaVenta {
        val conPeso = borrador.lineas.filter { (it.pesoKg ?: 0.0) > 0.0 }
        val pesoTotal = conPeso.sumOf { it.pesoKg!! }

        val montoTotal = when (borrador.modalidadPrecio) {
            ModalidadPrecio.POR_KILO -> (borrador.precioPorKilo ?: 0.0) * pesoTotal
            ModalidadPrecio.PRECIO_LOTE -> borrador.montoLote ?: 0.0
            ModalidadPrecio.POR_ANIMAL -> borrador.lineas.sumOf { it.precioAnimal ?: 0.0 }
        }

        val subtotales = borrador.lineas.mapNotNull { linea ->
            val peso = linea.pesoKg?.takeIf { it > 0.0 } ?: return@mapNotNull null
            val subtotal = subtotalDe(borrador, linea, peso, pesoTotal, montoTotal)

            SubtotalVenta(
                idAnimal = linea.idAnimal,
                pesoKg = peso,
                precioKg = precioKgDe(borrador, peso, subtotal),
                subtotal = subtotal
            )
        }

        return CuentaVenta(
            subtotales = subtotales,
            pesoTotal = pesoTotal,
            // El monto que se guarda es el de los subtotales, no el tecleado:
            // con precio de lote el reparto puede dejar centavos de diferencia
            // por el redondeo, y la cabecera tiene que cuadrar con su detalle o
            // PostgreSQL rechaza la venta entera.
            montoTotal = subtotales.sumOf { it.subtotal },
            sinPrecio = if (borrador.modalidadPrecio == ModalidadPrecio.POR_ANIMAL) {
                borrador.lineas.count { it.precioAnimal == null }
            } else {
                0
            },
            sinPeso = borrador.lineas.count { (it.pesoKg ?: 0.0) <= 0.0 }
        )
    }

    private fun subtotalDe(
        borrador: BorradorVenta,
        linea: LineaVenta,
        peso: Double,
        pesoTotal: Double,
        montoTotal: Double
    ): Double = when (borrador.modalidadPrecio) {
        ModalidadPrecio.POR_KILO -> redondearCentavos((borrador.precioPorKilo ?: 0.0) * peso)

        // Reparto por peso. Si no hubiera pesos no habria como repartir, pero
        // esta linea tiene peso por construccion, asi que pesoTotal > 0.
        ModalidadPrecio.PRECIO_LOTE ->
            if (pesoTotal > 0.0) redondearCentavos(montoTotal * peso / pesoTotal) else 0.0

        ModalidadPrecio.POR_ANIMAL -> redondearCentavos(linea.precioAnimal ?: 0.0)
    }

    /**
     * Precio por kilo de la linea: el acordado, o el que se deduce del subtotal.
     */
    private fun precioKgDe(borrador: BorradorVenta, peso: Double, subtotal: Double): Double? =
        when (borrador.modalidadPrecio) {
            ModalidadPrecio.POR_KILO -> borrador.precioPorKilo
            else -> if (peso > 0.0) redondearCentavos(subtotal / peso) else null
        }

    private companion object {
        /** El esquema guarda dinero con dos decimales; redondear aqui evita que
         *  la suma del detalle y el total difieran por milesimas. */
        fun redondearCentavos(valor: Double): Double = kotlin.math.round(valor * 100) / 100
    }
}
