package com.example.taurus.domain.usecase.animal

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.usecase.compra.GenerarCodigoAnimalUseCase
import com.example.taurus.domain.usecase.pesaje.RegistrarPesajeUseCase
import java.time.LocalDate

/** Lo que se captura en el formulario de alta, antes de armar las entidades. */
data class DatosAltaAnimal(
    /**
     * Vacio deja que [GenerarCodigoAnimalUseCase] emita el siguiente de la
     * serie. Antes era obligatorio y habia que inventarlo en el corral.
     */
    val codigoInterno: String = "",
    val arete: String? = null,
    val apodo: String? = null,
    val sexo: Sexo = Sexo.MACHO,
    val idRaza: String? = null,
    val origen: OrigenAnimal = OrigenAnimal.COMPRADO,
    val fechaIngreso: LocalDate = LocalDate.now(),
    val pesoIngresoKg: Double? = null,
    /**
     * Peso al que se piensa vender. De el se derivan "listo para venta" y los
     * dias que faltan: sin meta, el animal nunca aparece como listo.
     */
    val pesoMetaKg: Double? = null,
    val idPotrero: String? = null,
    val precioCompra: Double? = null,
    /**
     * Compra con la que entro, si se da de alta suelto dentro de un lote ya
     * registrado. Un animal nacido en la finca no tiene compra, y uno comprado
     * de a uno tampoco la necesita; pero cuando existe, es lo que permite
     * rastrear su costo hasta el proveedor.
     */
    val idCompra: String? = null
)

/**
 * Da de alta un animal completo, no solo su ficha.
 *
 * Un animal recien registrado sin potrero y sin peso no sirve de nada: no
 * aparece en ningun corral y no tiene con que calcular ganancia. Por eso esta
 * alta escribe las tres cosas que lo ponen en operacion:
 *
 *  1. `animal`, con las validaciones de [GuardarAnimalUseCase];
 *  2. su `estancia` abierta en el potrero de destino, que es como el modelo
 *     expresa "donde esta";
 *  3. el `pesaje` de ingreso, que fija el punto de partida de la ceba.
 *
 * Los dos ultimos pasos no revierten el primero si fallan: el animal ya quedo
 * registrado y lo que falte se corrige desde su ficha, que es preferible a
 * perder la captura hecha en el corral.
 */
class AltaAnimalUseCase(
    private val animalRepository: AnimalRepository,
    private val guardarAnimal: GuardarAnimalUseCase,
    private val registrarPesaje: RegistrarPesajeUseCase,
    private val generarCodigo: GenerarCodigoAnimalUseCase
) {
    suspend operator fun invoke(datos: DatosAltaAnimal): Resultado<String> {
        val idExplotacion = try {
            animalRepository.idExplotacionActiva()
        } catch (e: Exception) {
            return Resultado.Error(e.message ?: "No hay explotación activa", e)
        }

        val codigo = datos.codigoInterno.trim().ifBlank {
            try {
                generarCodigo.uno(datos.fechaIngreso)
            } catch (e: Exception) {
                return Resultado.Error(e.message ?: "No se pudo generar el codigo", e)
            }
        }

        val animal = Animal(
            idExplotacion = idExplotacion,
            codigoInterno = codigo,
            arete = datos.arete?.trim()?.takeIf { it.isNotBlank() },
            apodo = datos.apodo?.trim()?.takeIf { it.isNotBlank() },
            idRaza = datos.idRaza,
            idCompra = datos.idCompra,
            sexo = datos.sexo,
            origen = datos.origen,
            fechaIngreso = datos.fechaIngreso,
            pesoIngreso = datos.pesoIngresoKg,
            pesoMetaKg = datos.pesoMetaKg,
            precioCompra = datos.precioCompra,
            estado = EstadoAnimal.ACTIVO
        )

        val idAnimal = when (val guardado = guardarAnimal(animal)) {
            is Resultado.Error -> return guardado
            is Resultado.Exito -> guardado.dato
        }

        val avisos = mutableListOf<String>()

        if (datos.idPotrero != null) {
            try {
                animalRepository.guardarEstancia(
                    Estancia(
                        idAnimal = idAnimal,
                        idPotrero = datos.idPotrero,
                        fechaEntrada = datos.fechaIngreso,
                        motivo = "Ingreso a la finca"
                    )
                )
            } catch (e: Exception) {
                avisos += "no se pudo ubicar en el potrero"
            }
        }

        if (datos.pesoIngresoKg != null && datos.pesoIngresoKg > 0.0) {
            val pesaje = Pesaje(
                idAnimal = idAnimal,
                fecha = datos.fechaIngreso,
                pesoKg = datos.pesoIngresoKg,
                metodo = MetodoPeso.OJO,
                observaciones = "Peso de ingreso"
            )
            if (registrarPesaje(pesaje) is Resultado.Error) {
                avisos += "no se pudo guardar el peso de ingreso"
            }
        }

        return if (avisos.isEmpty()) {
            Resultado.Exito(idAnimal)
        } else {
            // El animal existe; lo que fallo es accesorio y se dice tal cual.
            Resultado.Error("Animal registrado, pero " + avisos.joinToString(" y ") + ".")
        }
    }
}
