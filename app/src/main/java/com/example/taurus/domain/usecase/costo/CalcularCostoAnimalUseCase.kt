package com.example.taurus.domain.usecase.costo

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.CostoAnimal
import com.example.taurus.domain.model.CostosDelHato
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle

/**
 * Cuanto lleva costado cada animal del hato.
 *
 * Reune las tres vistas de costo del esquema en un solo calculo:
 * `v_costo_sanidad_animal`, `v_costo_alimentacion_animal` y `v_costo_animal`.
 * Va aqui y no en SQL porque los triggers y las vistas de PostgreSQL **no
 * corren en el telefono**, y esta es la cifra que se mira en el corral, sin
 * señal.
 *
 * Es una funcion pura: recibe los documentos y devuelve el resultado, sin
 * tocar la base. Por eso se puede probar con JUnit, que es justo lo que hace
 * falta en un calculo de plata.
 *
 * No redondea. El redondeo es de la pantalla, que es la que sabe si muestra
 * centavos o no; redondear en el dominio obligaria a elegir aqui una moneda.
 */
class CalcularCostoAnimalUseCase {

    operator fun invoke(
        animales: List<Animal>,
        estancias: List<Estancia>,
        suministros: List<Suministro>,
        tratamientos: List<Tratamiento>,
        detallesTratamiento: List<TratamientoDetalle>,
        movimientos: List<MovimientoInventario>,
        costoReferenciaInsumo: Map<String, Double>
    ): CostosDelHato {
        val sinPrecio = mutableSetOf<String>()

        val sanidad = costoDeSanidad(
            tratamientos = tratamientos,
            detalles = detallesTratamiento,
            movimientos = movimientos,
            referencia = costoReferenciaInsumo,
            sinPrecio = sinPrecio
        )
        val alimentacion = costoDeAlimentacion(
            suministros = suministros,
            estancias = estancias,
            movimientos = movimientos,
            referencia = costoReferenciaInsumo,
            sinPrecio = sinPrecio
        )

        val porAnimal = animales.associate { animal ->
            animal.id to CostoAnimal(
                idAnimal = animal.id,
                // El precio de compra es el unico costo que si vive en una
                // columna del animal: se acuerda una vez y no se recalcula.
                costoCompra = animal.precioCompra ?: 0.0,
                costoSanidad = sanidad[animal.id] ?: 0.0,
                costoAlimentacion = alimentacion[animal.id] ?: 0.0
            )
        }

        return CostosDelHato(porAnimal = porAnimal, insumosSinPrecio = sinPrecio)
    }

    /**
     * Lo que costo curar a cada animal. Equivale a `v_costo_sanidad_animal`.
     *
     * Un tratamiento anulado no cuenta, igual que en la vista: la regla del
     * proyecto es no borrar con DELETE, asi que la fila sigue ahi.
     */
    private fun costoDeSanidad(
        tratamientos: List<Tratamiento>,
        detalles: List<TratamientoDetalle>,
        movimientos: List<MovimientoInventario>,
        referencia: Map<String, Double>,
        sinPrecio: MutableSet<String>
    ): Map<String, Double> {
        val vigentes = tratamientos.filterNot { it.anulado }.associateBy { it.id }
        val movimientosPorDetalle = movimientos
            .filter { it.idTratamientoDetalle != null }
            .groupBy { it.idTratamientoDetalle!! }

        val acumulado = mutableMapOf<String, Double>()
        detalles.forEach { detalle ->
            val tratamiento = vigentes[detalle.idTratamiento] ?: return@forEach
            val valor = valorDeSalida(
                idInsumo = detalle.idInsumo,
                cantidad = detalle.cantidadUsada,
                movimientos = movimientosPorDetalle[detalle.id].orEmpty(),
                referencia = referencia
            )
            if (valor == null) {
                sinPrecio += detalle.idInsumo
                return@forEach
            }
            acumulado.merge(tratamiento.idAnimal, valor, Double::plus)
        }
        return acumulado
    }

    /**
     * REPARTO DEL ALIMENTO DEL POTRERO entre los animales que estaban ahi.
     * Equivale a `v_costo_alimentacion_animal`.
     *
     * `suministro` registra que se echo un saco de sal en el potrero, porque
     * nadie mide cuanta sal comio cada toro. Sin repartir ese costo, el gasto
     * corriente del engorde -- balanceado, sal, melaza: lo que se gasta todos
     * los dias -- no llegaria a ningun animal y el margen saldria inflado.
     *
     * El reparto es en partes iguales entre los animales con estancia abierta
     * en ese potrero **el dia de la entrega**. La contencion de fechas usa
     * `fecha_salida` EXCLUSIVA, igual que la restriccion de exclusion de
     * `estancia`: el dia que un animal se va, el alimento de ese dia ya es del
     * que llego.
     */
    private fun costoDeAlimentacion(
        suministros: List<Suministro>,
        estancias: List<Estancia>,
        movimientos: List<MovimientoInventario>,
        referencia: Map<String, Double>,
        sinPrecio: MutableSet<String>
    ): Map<String, Double> {
        val movimientosPorSuministro = movimientos
            .filter { it.idSuministro != null }
            .groupBy { it.idSuministro!! }

        // Se agrupa una sola vez: una entrega solo se reparte entre los
        // animales de SU potrero, y recorrer todas las estancias por cada
        // entrega seria cuadratico sobre el historial completo.
        val estanciasPorPotrero = estancias.filterNot { it.anulado }.groupBy { it.idPotrero }

        val acumulado = mutableMapOf<String, Double>()
        suministros.filterNot { it.anulado }.forEach { entrega ->
            val valor = valorDeSalida(
                idInsumo = entrega.idInsumo,
                cantidad = entrega.cantidad,
                movimientos = movimientosPorSuministro[entrega.id].orEmpty(),
                referencia = referencia
            )
            if (valor == null) {
                sinPrecio += entrega.idInsumo
                return@forEach
            }
            if (valor == 0.0) return@forEach

            val presentes = estanciasPorPotrero[entrega.idPotrero]
                .orEmpty()
                .filter { cubre(it, entrega) }
                .map { it.idAnimal }
                // Un animal no puede tener dos estancias abiertas en el mismo
                // potrero -- lo impide la restriccion de exclusion --, pero
                // SQLite no valida nada: sin el distinct, un dato corrupto
                // llegado de otro telefono le cobraria el alimento dos veces.
                .distinct()

            // Entrega a un potrero sin animales ese dia: no hay a quien
            // cobrarsela. Queda como gasto de bodega y no se inventa un dueño.
            if (presentes.isEmpty()) return@forEach

            val porCabeza = valor / presentes.size
            presentes.forEach { idAnimal -> acumulado.merge(idAnimal, porCabeza, Double::plus) }
        }
        return acumulado
    }

    /** Si la estancia estaba abierta el dia de la entrega. */
    private fun cubre(estancia: Estancia, entrega: Suministro): Boolean =
        !estancia.fechaEntrada.isAfter(entrega.fecha) &&
            (estancia.fechaSalida == null || estancia.fechaSalida.isAfter(entrega.fecha))
}
