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
import com.example.taurus.domain.usecase.pesaje.RegistrarPesajeUseCase
import java.time.LocalDate

/** Lo que se captura en el formulario de alta, antes de armar las entidades. */
data class DatosAltaAnimal(
    val codigoInterno: String,
    val arete: String? = null,
    val apodo: String? = null,
    val sexo: Sexo = Sexo.MACHO,
    val idRaza: String? = null,
    val origen: OrigenAnimal = OrigenAnimal.COMPRADO,
    val fechaIngreso: LocalDate = LocalDate.now(),
    val pesoIngresoKg: Double? = null,
    val idPotrero: String? = null,
    val precioCompra: Double? = null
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
    private val registrarPesaje: RegistrarPesajeUseCase
) {
    suspend operator fun invoke(datos: DatosAltaAnimal): Resultado<String> {
        val idExplotacion = try {
            animalRepository.idExplotacionActiva()
        } catch (e: Exception) {
            return Resultado.Error(e.message ?: "No hay explotación activa", e)
        }

        val animal = Animal(
            idExplotacion = idExplotacion,
            codigoInterno = datos.codigoInterno.trim(),
            arete = datos.arete?.trim()?.takeIf { it.isNotBlank() },
            apodo = datos.apodo?.trim()?.takeIf { it.isNotBlank() },
            idRaza = datos.idRaza,
            sexo = datos.sexo,
            origen = datos.origen,
            fechaIngreso = datos.fechaIngreso,
            pesoIngreso = datos.pesoIngresoKg,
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
                metodo = MetodoPeso.BASCULA,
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
