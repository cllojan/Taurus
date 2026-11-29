package com.example.taurus.domain.usecase.compra

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.repository.AnimalRepository
import java.time.LocalDate

/**
 * Lo que se pide UNA vez para todo el lote, en el paso 1 de la compra.
 *
 * Son los datos que comparten los diez animales. Pedirlos una sola vez es lo
 * que hace que registrar un lote de diez tarde menos de dos minutos en vez de
 * repetir el mismo formulario diez veces.
 */
data class DatosCompraLote(
    val cantidadAnimales: Int,
    val fecha: LocalDate = LocalDate.now(),
    val idProveedor: String? = null,
    val modalidadPrecio: ModalidadPrecio = ModalidadPrecio.POR_ANIMAL,
    /** Potrero al que entran. Null deja los animales sin ubicar. */
    val idPotreroDestino: String? = null,
    val idRaza: String? = null,
    val sexo: Sexo = Sexo.MACHO,
    /** Peso al que se piensa vender. Se aplica a todo el lote y se ajusta luego. */
    val pesoMetaKg: Double? = null,
    val edadEstimadaMeses: Int? = null,
    /** Solo en [ModalidadPrecio.PRECIO_LOTE]: lo que se pago por el lote completo. */
    val montoTotalLote: Double? = null,
    /** Solo en [ModalidadPrecio.POR_KILO]: el precio acordado por kilo. */
    val precioPorKilo: Double? = null,
    val observaciones: String? = null
)

/**
 * Registra la compra de un lote y crea de una vez las fichas de sus animales.
 *
 * ## Por que existe
 *
 * Los animales casi nunca se compran de a uno: se compran lotes de cuatro a
 * diez a otro ganadero. Dar de alta diez animales con el formulario individual
 * son diez formularios con los mismos siete campos repetidos, de pie en el
 * corral. En la practica eso significa que la compra no se registra.
 *
 * Este caso de uso invierte el orden: primero los datos del lote, y de ahi
 * salen las N fichas ya creadas, numeradas y ubicadas en su potrero. El paso 2
 * solo rellena lo que cambia animal por animal -- peso y precio --, por
 * columnas y con teclado numerico.
 *
 * ## Las fichas se guardan de verdad, no "temporalmente"
 *
 * Los animales quedan escritos en la base desde este momento, con peso y
 * precio en blanco. Es a proposito: en el campo interrumpen, y perder diez
 * fichas a medio cargar es la forma mas rapida de que alguien abandone la app.
 * El esquema lo permite porque `peso_ingreso` y `precio_compra` son opcionales.
 *
 * Lo que queda incompleto se ve y se puede terminar despues; lo que se perdio
 * no.
 *
 * ## El precio segun la modalidad
 *
 * Las tres formas se usan de verdad, y cambian quien es el dato y quien el
 * derivado:
 *
 * - [ModalidadPrecio.POR_ANIMAL]: cada animal trae su precio. El total del lote
 *   es la suma, y se completa en el paso 2.
 * - [ModalidadPrecio.POR_KILO]: el dato es el precio por kilo; el precio de cada
 *   animal sale de su peso, asi que tampoco se sabe hasta pesarlos.
 * - [ModalidadPrecio.PRECIO_LOTE]: el dato es el total que dio el comprador, y
 *   el precio por animal es el derivado. Aqui si se puede repartir ya, en
 *   partes iguales, y se corrige al pesar si se quiere repartir por peso.
 */
class RegistrarCompraLoteUseCase(
    private val animalRepository: AnimalRepository,
    private val generarCodigo: GenerarCodigoAnimalUseCase
) {
    suspend operator fun invoke(datos: DatosCompraLote): Resultado<ResultadoCompraLote> {
        if (datos.cantidadAnimales !in 1..MAXIMO_POR_LOTE) {
            return Resultado.Error(
                "La cantidad de animales debe estar entre 1 y $MAXIMO_POR_LOTE"
            )
        }
        if (datos.fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha de la compra no puede estar en el futuro")
        }
        if (datos.modalidadPrecio == ModalidadPrecio.PRECIO_LOTE &&
            (datos.montoTotalLote == null || datos.montoTotalLote <= 0.0)
        ) {
            return Resultado.Error("Indica cuanto se pago por el lote completo")
        }
        if (datos.modalidadPrecio == ModalidadPrecio.POR_KILO &&
            (datos.precioPorKilo == null || datos.precioPorKilo <= 0.0)
        ) {
            return Resultado.Error("Indica el precio por kilo acordado")
        }
        if (datos.pesoMetaKg != null && datos.pesoMetaKg <= 0.0) {
            return Resultado.Error("El peso meta debe ser mayor a cero")
        }

        return try {
            val idExplotacion = animalRepository.idExplotacionActiva()
            val codigos = generarCodigo(datos.cantidadAnimales, datos.fecha)

            // Con precio por lote el reparto por animal ya se conoce; en las
            // otras dos modalidades depende del peso, que todavia no se tomo.
            val precioPorAnimal = datos.montoTotalLote
                ?.takeIf { datos.modalidadPrecio == ModalidadPrecio.PRECIO_LOTE }
                ?.let { redondearCentavos(it / datos.cantidadAnimales) }

            val compra = Compra(
                idExplotacion = idExplotacion,
                idProveedor = datos.idProveedor,
                fecha = datos.fecha,
                modalidadPrecio = datos.modalidadPrecio,
                cantidadAnimales = datos.cantidadAnimales,
                montoTotal = datos.montoTotalLote,
                // El precio por kilo acordado se guarda ya: es un hecho del
                // trato y no se puede derivar hasta que haya pesos.
                precioAcordadoKg = datos.precioPorKilo
                    ?.takeIf { datos.modalidadPrecio == ModalidadPrecio.POR_KILO },
                observaciones = datos.observaciones
            )

            val animales = codigos.map { codigo ->
                Animal(
                    idExplotacion = idExplotacion,
                    codigoInterno = codigo,
                    idRaza = datos.idRaza,
                    idCompra = compra.id,
                    sexo = datos.sexo,
                    edadEstimadaIngresoMeses = datos.edadEstimadaMeses,
                    origen = OrigenAnimal.COMPRADO,
                    fechaIngreso = datos.fecha,
                    // Peso en blanco: se captura en el paso 2.
                    pesoIngreso = null,
                    pesoMetaKg = datos.pesoMetaKg,
                    precioCompra = precioPorAnimal,
                    estado = EstadoAnimal.ACTIVO
                )
            }

            val estancias = datos.idPotreroDestino?.let { idPotrero ->
                animales.map { animal ->
                    Estancia(
                        idAnimal = animal.id,
                        idPotrero = idPotrero,
                        fechaEntrada = datos.fecha,
                        motivo = "Ingreso por compra"
                    )
                }
            }.orEmpty()

            animalRepository.registrarCompraConAnimales(
                compra = compra,
                animales = animales,
                estancias = estancias,
                // Sin pesos todavia no hay pesajes que registrar.
                pesajes = emptyList()
            )

            Resultado.Exito(ResultadoCompraLote(idCompra = compra.id, animales = animales))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar la compra", e)
        }
    }

    private companion object {
        /**
         * Tope de seguridad del formulario. Los lotes reales son de cuatro a
         * diez; el limite evita que un dedo de mas en el contador cree
         * doscientas fichas que luego hay que borrar a mano.
         */
        const val MAXIMO_POR_LOTE = 100
    }
}

/** Lo que devuelve el paso 1: la compra y las fichas ya creadas. */
data class ResultadoCompraLote(
    val idCompra: String,
    val animales: List<Animal>
)

internal fun redondearCentavos(valor: Double): Double = Math.round(valor * 100.0) / 100.0
