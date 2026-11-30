package com.example.taurus.domain.usecase.compra

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.first

/**
 * Lo que se captura de UN animal en el paso 2. Ambos campos son opcionales:
 * se puede guardar el lote a medio llenar.
 */
data class CapturaAnimal(
    val idAnimal: String,
    val pesoIngresoKg: Double? = null,
    /**
     * Precio de este animal. En [ModalidadPrecio.POR_ANIMAL] es el dato que se
     * teclea; en las otras dos modalidades se ignora, porque se deriva.
     */
    val precioCompra: Double? = null,
    val arete: String? = null,
    val apodo: String? = null,
    /**
     * Potrero al que entra este animal, si no es el que se eligio para todo el
     * lote.
     *
     * Existe porque el lote no siempre va a un solo sitio: cuando se compran
     * viejos y jovenes juntos, los viejos pasan a engorde y los jovenes a
     * desarrollo, y la separacion se hace el mismo dia de la compra. Y como un
     * potrero pertenece a una finca, elegir el potrero ES elegir la etapa.
     *
     * Null deja el animal donde estaba.
     */
    val idPotreroDestino: String? = null
)

/**
 * Guarda los pesos y precios capturados de un lote y cuadra su cabecera.
 *
 * Es el paso 2 de la compra. Se llama tantas veces como haga falta: guardar a
 * medias es valido y deseable, porque en el campo interrumpen. Cada llamada
 * reemplaza lo capturado y recalcula los totales, asi que el estado de la
 * compra siempre es coherente con sus animales, aunque falten animales por
 * llenar.
 *
 * ## Que escribe
 *
 * Por cada animal con peso:
 *
 * - `animal.peso_ingreso`, que es el punto de partida de la ganancia;
 * - un `pesaje` en la fecha de ingreso, para que el peso quede en el historial
 *   y no solo como atributo del animal. Es lo mismo que hace el alta
 *   individual, y es lo que permite que la GDP tenga una medicion base.
 *
 * El metodo del pesaje es [MetodoPeso.OJO] por defecto, que es la verdad hoy:
 * el peso de compra se estima mirando al animal. Cuando haya bascula en la
 * manga se podra decir con que se midio y comparar.
 *
 * ## Como cuadra la cabecera
 *
 * `cantidad_animales`, `peso_total` y `monto_total` se derivan de los animales,
 * nunca se teclean. La excepcion es [ModalidadPrecio.PRECIO_LOTE]: ahi el monto
 * del lote es el dato que dio el comprador, asi que se conserva y lo que se
 * deriva es el reparto entre los animales -- y el reparto pasa a ser **por
 * peso** en cuanto hay pesos, que es mas justo que en partes iguales.
 */
class CompletarCapturaLoteUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        idCompra: String,
        capturas: List<CapturaAnimal>
    ): Resultado<Unit> {
        if (capturas.isEmpty()) {
            return Resultado.Error("No hay nada que guardar")
        }
        capturas.firstOrNull { (it.pesoIngresoKg ?: 1.0) <= 0.0 }?.let {
            return Resultado.Error("El peso debe ser mayor a cero")
        }
        capturas.firstOrNull { (it.precioCompra ?: 0.0) < 0.0 }?.let {
            return Resultado.Error("El precio no puede ser negativo")
        }
        // El tope del CHECK de `pesaje.peso_kg` en el esquema. Vale avisarlo
        // aqui: en el corral un cero de mas es facil, y el error del servidor
        // llegaria horas despues.
        capturas.firstOrNull { (it.pesoIngresoKg ?: 0.0) >= PESO_MAXIMO_KG }?.let {
            // Sin repetir la cifra: llega en kilogramos y la finca pudo
            // teclearla en otra unidad, asi que el numero no seria el que vio.
            return Resultado.Error("Ese peso no es posible, revisa el dato")
        }

        return try {
            val compra = animalRepository.observarCompra(idCompra).first()
                ?: return Resultado.Error("La compra ya no existe")
            val delLote = animalRepository.observarAnimalesDeCompra(idCompra).first()
            if (delLote.isEmpty()) {
                return Resultado.Error("La compra no tiene animales que completar")
            }

            val porId = delLote.associateBy { it.id }
            val ajeno = capturas.firstOrNull { it.idAnimal !in porId }
            if (ajeno != null) {
                return Resultado.Error("Uno de los animales no pertenece a esta compra")
            }

            val capturaPorId = capturas.associateBy { it.idAnimal }

            // Se parte del lote completo y no solo de lo capturado: los totales
            // de la cabecera tienen que mirar a los diez animales, tambien a
            // los que siguen sin peso.
            val actualizados = delLote.map { animal ->
                val captura = capturaPorId[animal.id] ?: return@map animal
                animal.copy(
                    pesoIngreso = captura.pesoIngresoKg ?: animal.pesoIngreso,
                    arete = captura.arete?.trim()?.takeIf { it.isNotBlank() } ?: animal.arete,
                    apodo = captura.apodo?.trim()?.takeIf { it.isNotBlank() } ?: animal.apodo,
                    precioCompra = when (compra.modalidadPrecio) {
                        ModalidadPrecio.POR_ANIMAL ->
                            captura.precioCompra ?: animal.precioCompra
                        // Derivados: se recalculan mas abajo, con los pesos ya puestos.
                        else -> animal.precioCompra
                    }
                )
            }

            val conPrecios = aplicarPreciosDerivados(compra, actualizados)

            val estancias = estanciasCorregidas(
                capturas = capturas,
                animales = delLote,
                todas = animalRepository.observarEstancias().first()
            )

            val pesajes = conPrecios.mapNotNull { animal ->
                val peso = animal.pesoIngreso ?: return@mapNotNull null
                Pesaje(
                    idAnimal = animal.id,
                    fecha = animal.fechaIngreso,
                    pesoKg = peso,
                    metodo = MetodoPeso.OJO,
                    observaciones = "Peso de ingreso"
                )
            }

            animalRepository.actualizarAnimalesDeCompra(
                compra = cuadrarCabecera(compra, conPrecios),
                animales = conPrecios,
                pesajes = pesajes,
                estancias = estancias
            )
            Resultado.Exito(Unit)
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar la captura del lote", e)
        }
    }

    /**
     * Calcula `precio_compra` cuando no es un dato sino un derivado.
     *
     * - Por kilo: peso x precio acordado.
     * - Precio del lote: se reparte el total **en proporcion al peso** de cada
     *   animal, porque es lo que refleja el trato; mientras no haya ningun peso
     *   se reparte en partes iguales, que es lo unico que se puede hacer.
     */
    /**
     * Estancias de ingreso cuyo potrero cambia.
     *
     * **Corrige**, no traslada: el animal nunca estuvo en el potrero que se
     * eligio para todo el lote, asi que no corresponde cerrar una estancia y
     * abrir otra -- eso inventaria un paso por un potrero que no ocurrio y
     * ensuciaria el reparto del costo del alimento, que mira quien estaba en
     * cada potrero cada dia.
     *
     * Solo se corrige mientras el animal siga en su estancia de ingreso. Si ya
     * se movio de potrero alguna vez, la pantalla de compra deja de ser el
     * sitio para decidir donde esta: eso es un traslado, y tiene su pantalla.
     */
    private fun estanciasCorregidas(
        capturas: List<CapturaAnimal>,
        animales: List<Animal>,
        todas: List<Estancia>
    ): List<Estancia> {
        val porAnimal = todas.filterNot { it.anulado }.groupBy { it.idAnimal }
        val animalPorId = animales.associateBy { it.id }

        return capturas.mapNotNull { captura ->
            val destino = captura.idPotreroDestino ?: return@mapNotNull null
            val animal = animalPorId[captura.idAnimal] ?: return@mapNotNull null

            val suyas = porAnimal[captura.idAnimal].orEmpty()

            // El lote se pudo registrar SIN potrero de destino, que es un estado
            // valido: entonces el animal no tiene ninguna estancia y elegirle
            // potrero aqui no es corregir, es ubicarlo por primera vez. Antes se
            // devolvia null y la eleccion se perdia en silencio.
            if (suyas.isEmpty()) {
                return@mapNotNull Estancia(
                    idAnimal = animal.id,
                    idPotrero = destino,
                    fechaEntrada = animal.fechaIngreso,
                    motivo = "Ingreso a la finca"
                )
            }

            val ingreso = suyas.singleOrNull()?.takeIf {
                it.estaAbierta && it.fechaEntrada == animal.fechaIngreso
            } ?: return@mapNotNull null

            ingreso.takeIf { it.idPotrero != destino }?.copy(idPotrero = destino)
        }
    }

    private fun aplicarPreciosDerivados(compra: Compra, animales: List<Animal>): List<Animal> =
        when (compra.modalidadPrecio) {
            ModalidadPrecio.POR_KILO -> {
                val precioKg = precioPorKiloDe(compra, animales)
                animales.map { animal ->
                    val peso = animal.pesoIngreso
                    if (peso != null && precioKg != null) {
                        animal.copy(precioCompra = redondearCentavos(peso * precioKg))
                    } else {
                        animal
                    }
                }
            }

            ModalidadPrecio.PRECIO_LOTE -> {
                val total = compra.montoTotal ?: return animales
                val pesoTotal = animales.mapNotNull { it.pesoIngreso }.sum()
                if (pesoTotal > 0.0) {
                    animales.map { animal ->
                        val peso = animal.pesoIngreso
                        if (peso != null) {
                            animal.copy(precioCompra = redondearCentavos(total * peso / pesoTotal))
                        } else {
                            animal.copy(precioCompra = null)
                        }
                    }
                } else {
                    val parteIgual = redondearCentavos(total / animales.size)
                    animales.map { it.copy(precioCompra = parteIgual) }
                }
            }

            else -> animales
        }

    /**
     * Precio por kilo acordado con el proveedor.
     */
    private fun precioPorKiloDe(compra: Compra, animales: List<Animal>): Double? {
        // El acordado manda: es el que se negocio con el proveedor.
        compra.precioAcordadoKg?.let { return it }
        // Si no esta (una compra anterior a que existiera la columna), se
        // reconstruye del efectivo de la cabecera o de un animal ya valorado.
        compra.precioPorKg?.let { return it }
        return animales
            .firstOrNull { it.precioCompra != null && (it.pesoIngreso ?: 0.0) > 0.0 }
            ?.let { it.precioCompra!! / it.pesoIngreso!! }
    }

    /** Totales de la cabecera derivados de los animales del lote. */
    private fun cuadrarCabecera(compra: Compra, animales: List<Animal>): Compra {
        val pesoTotal = animales.mapNotNull { it.pesoIngreso }.sum().takeIf { it > 0.0 }
        val sumaPrecios = animales.mapNotNull { it.precioCompra }.sum().takeIf { it > 0.0 }

        return compra.copy(
            cantidadAnimales = animales.size,
            pesoTotal = pesoTotal?.let { redondearCentavos(it) },
            // Con precio de lote el monto es el dato original y no se toca.
            montoTotal = if (compra.modalidadPrecio == ModalidadPrecio.PRECIO_LOTE) {
                compra.montoTotal
            } else {
                sumaPrecios?.let { redondearCentavos(it) }
            }
        )
    }

    private companion object {
        /** `CHECK (peso_kg > 0 AND peso_kg < 2000)` en el esquema. */
        const val PESO_MAXIMO_KG = 2_000.0
    }
}
