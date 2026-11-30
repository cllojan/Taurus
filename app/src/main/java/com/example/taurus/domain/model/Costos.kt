package com.example.taurus.domain.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/*
 * Lo que cuesta un animal y lo que deja.
 *
 * Son los equivalentes en la capa de dominio de las vistas de dinero del
 * esquema: `v_costo_animal`, `v_rentabilidad_animal` y
 * `v_consumo_insumo_finca`. Ninguno de estos valores se guarda en una columna:
 * todos se derivan de los documentos (la compra, los tratamientos, las
 * entregas de alimento y las ventas), igual que el peso actual se deriva de los
 * pesajes.
 */

/**
 * Lo que lleva costado un animal, desglosado por origen. Equivale a
 * `v_costo_animal`.
 *
 * El desglose importa tanto como el total: un animal caro porque se compro caro
 * y un animal caro porque se enfermo tres veces son dos problemas distintos y
 * se arreglan de forma distinta.
 *
 * Los gastos generales de la operacion -- jornales, combustible, arriendos --
 * **no** estan aqui. No se pueden imputar a un animal concreto sin inventar un
 * reparto, asi que se suman aparte, al nivel del hato
 * ([RentabilidadHato.gastosGenerales]). El margen por animal es, por tanto, un
 * margen *directo*.
 */
data class CostoAnimal(
    val idAnimal: String,
    val costoCompra: Double = 0.0,
    val costoSanidad: Double = 0.0,
    val costoAlimentacion: Double = 0.0
) {
    val costoTotal: Double get() = costoCompra + costoSanidad + costoAlimentacion

    /**
     * Precio por kilo al que hay que venderlo para no perder plata.
     *
     * Es la pregunta de todos los dias para un animal que sigue en el potrero,
     * y la unica forma de contestarla antes de negociar con el comerciante.
     */
    fun precioMinimoKg(pesoKg: Double): Double? =
        if (pesoKg > 0.0 && costoTotal > 0.0) costoTotal / pesoKg else null
}

/**
 * Costos de todos los animales, mas la cobertura real del dato.
 *
 * [insumosSinPrecio] son los insumos que se aplicaron o se entregaron sin que
 * exista ninguna compra con precio para valorarlos. Su costo entra como cero,
 * asi que mientras ese conjunto no este vacio **el costo sale por lo bajo**. Se
 * expone en vez de esconderse porque un margen optimista por falta de datos es
 * peor que no tener margen: lleva a vender barato creyendo que se gano.
 */
data class CostosDelHato(
    val porAnimal: Map<String, CostoAnimal> = emptyMap(),
    val insumosSinPrecio: Set<String> = emptySet()
) {
    /** Costo de un animal; cero para uno que todavia no acumulo nada. */
    fun de(idAnimal: String): CostoAnimal = porAnimal[idAnimal] ?: CostoAnimal(idAnimal)

    val costoTotal: Double get() = porAnimal.values.sumOf { it.costoTotal }

    val completo: Boolean get() = insumosSinPrecio.isEmpty()
}

/**
 * Rentabilidad de un animal, vendido o en pie. Equivale a
 * `v_rentabilidad_animal`, ampliada a los que siguen en la finca.
 *
 * La vista del esquema solo habla de animales ya vendidos, porque parte de
 * `venta_animal`. Pero la decision que se toma en el corral es sobre los que
 * todavia estan: cuanto llevo puesto en este animal y a que precio lo tengo que
 * vender. Por eso [precioMinimoKg] y [margenEstimado] existen para los dos
 * casos, y [margen] -- el realizado, el que ya es plata -- solo para el
 * vendido.
 */
data class RentabilidadAnimal(
    val animal: Animal,
    val costo: CostoAnimal,
    /**
     * Peso con el que se valora el animal en DINERO.
     *
     * En un animal vendido es el peso **facturado**, que es el que se negocio:
     * el comprador regatea y un toro de 250 kg se factura en 200. Para la plata
     * ese es el numero correcto -- es el que se cobro --, pero no es una
     * medicion.
     */
    val pesoKg: Double,
    /**
     * Ultimo peso realmente MEDIDO, de la bascula o de la cinta.
     *
     * Existe aparte de [pesoKg] porque el peso facturado es un acuerdo, no una
     * medida, y meterlo en el engorde arruina la unica metrica que decide
     * cuando vender: un animal facturado 50 kg por debajo de lo que pesaba
     * aparece ganando 50 kg menos de los que gano.
     */
    val pesoMedidoKg: Double? = null,
    val fechaVenta: LocalDate? = null,
    val ingresoVenta: Double? = null,
    val precioReferenciaKg: Double? = null,
    val hoy: LocalDate = LocalDate.now()
) {
    val vendido: Boolean get() = ingresoVenta != null

    val costoTotal: Double get() = costo.costoTotal

    /** Dias que lleva o llevo en la finca. */
    val dias: Long
        get() = ChronoUnit.DAYS.between(animal.fechaIngreso, fechaVenta ?: hoy).coerceAtLeast(0)

    /**
     * Kilos ganados desde el ingreso, medidos.
     *
     * Usa [pesoMedidoKg] y **nunca** el peso facturado: el facturado es lo que
     * se acordo cobrar, no lo que el animal engordo. Null si no se peso al
     * entrar o si no hay ninguna medicion posterior; mas vale no dar la cifra
     * que darla contaminada por un regateo.
     */
    val kgGanados: Double?
        get() {
            val ingreso = animal.pesoIngreso ?: return null
            val medido = pesoMedidoKg ?: return null
            return medido - ingreso
        }

    /** Precio por kilo al que hay que venderlo para no perder. */
    val precioMinimoKg: Double? get() = costo.precioMinimoKg(pesoKg)

    /** Precio por kilo que efectivamente se cobro. Solo para el vendido. */
    val precioVentaKg: Double?
        get() = ingresoVenta?.takeIf { pesoKg > 0.0 }?.div(pesoKg)

    /**
     * Margen realizado: lo que dejo el animal una vez vendido, descontando
     * compra, sanidad y su parte del alimento.
     */
    val margen: Double? get() = ingresoVenta?.minus(costoTotal)

    /**
     * Margen por dia de engorde. Es la cifra que permite comparar un animal que
     * dejo 200 en ocho meses con otro que dejo 150 en tres.
     */
    val margenPorDia: Double? get() = margen?.takeIf { dias > 0 }?.div(dias)

    /**
     * Valor estimado del animal en pie, al precio por kilo de las ventas ya
     * hechas. Es una referencia, no una oferta: si todavia no se ha vendido
     * nada, no hay con que estimar y vale null.
     */
    val valorEstimado: Double?
        get() = if (vendido) null else precioReferenciaKg?.times(pesoKg)

    /** Margen que dejaria hoy al precio de referencia. */
    val margenEstimado: Double? get() = valorEstimado?.minus(costoTotal)

    /** Margen realizado si se vendio, y si no el estimado. Para ordenar. */
    val margenComparable: Double? get() = margen ?: margenEstimado
}

/**
 * Rentabilidad del hato completo.
 *
 * Distingue dos cosas que es facil confundir y que no son lo mismo:
 * [margenRealizado], la suma de los margenes directos de lo ya vendido, y
 * [margenDeLaOperacion], que le resta los gastos generales. El primero dice si
 * los animales dan plata; el segundo, si la ganaderia da plata.
 */
data class RentabilidadHato(
    val animales: List<RentabilidadAnimal> = emptyList(),
    val gastosGenerales: Double = 0.0,
    val insumosSinPrecio: Int = 0,
    val precioReferenciaKg: Double? = null
) {
    val vendidos: List<RentabilidadAnimal> get() = animales.filter { it.vendido }

    /** Los que siguen en la finca: el capital que anda en el potrero. */
    val enPie: List<RentabilidadAnimal>
        get() = animales.filter { !it.vendido && it.animal.sigueEnFinca }

    val ingresoRealizado: Double get() = vendidos.sumOf { it.ingresoVenta ?: 0.0 }

    val costoDeLoVendido: Double get() = vendidos.sumOf { it.costoTotal }

    val margenRealizado: Double get() = ingresoRealizado - costoDeLoVendido

    /** Plata invertida en los animales que todavia no se venden. */
    val invertidoEnPie: Double get() = enPie.sumOf { it.costoTotal }

    /**
     * Animales que salieron sin venta: muerte, robo o descarte.
     *
     * Su costo es perdida seca y tiene que aparecer. Si no se contara, el
     * animal que se murio desapareceria del cuadro de dinero justo despues de
     * costar lo que costo, y el margen saldria mejor cuanto peor fuera el ano.
     */
    val perdidos: List<RentabilidadAnimal>
        get() = animales.filter { !it.vendido && !it.animal.sigueEnFinca }

    val perdidaPorBajas: Double get() = perdidos.sumOf { it.costoTotal }

    /**
     * Margen real de la ganaderia: al margen de lo vendido se le restan los
     * gastos generales y lo que se perdio en los animales que no llegaron a
     * venderse.
     */
    val margenDeLaOperacion: Double
        get() = margenRealizado - gastosGenerales - perdidaPorBajas

    /** El dato esta incompleto mientras haya insumos usados sin precio conocido. */
    val completo: Boolean get() = insumosSinPrecio == 0
}

/**
 * Consumo de bodega de una finca en un mes, en cantidad y en dinero. Equivale a
 * `v_consumo_insumo_finca`.
 *
 * Va en dinero y no solo en cantidad porque la cantidad no permite comparar:
 * 300 kg de sal y 300 ml de antibiotico no son el mismo gasto.
 */
data class ConsumoInsumo(
    val idFinca: String,
    val nombreFinca: String,
    val idInsumo: String,
    val nombreInsumo: String,
    val unidad: String,
    val mes: YearMonth,
    val cantidad: Double,
    val costo: Double
)
