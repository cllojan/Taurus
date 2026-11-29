package com.example.taurus.domain.usecase.animal

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.repository.AnimalRepository

/**
 * Crea o actualiza un animal validando las reglas que el esquema no puede
 * expresar por si solo.
 *
 * `codigo_interno` es obligatorio y unico por explotacion, y `arete` es unico
 * cuando esta presente. La base de datos tiene indices unicos para ambos, pero
 * se comprueba aqui para devolver un mensaje util en lugar de dejar que salte un
 * error de restriccion.
 */
class GuardarAnimalUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(animal: Animal): Resultado<String> {
        if (animal.codigoInterno.isBlank()) {
            return Resultado.Error("El codigo interno es obligatorio")
        }
        if (animal.pesoIngreso != null && animal.pesoIngreso <= 0.0) {
            return Resultado.Error("El peso de ingreso debe ser mayor a cero")
        }
        if (animal.fechaNacimiento?.isAfter(animal.fechaIngreso) == true) {
            return Resultado.Error("La fecha de nacimiento no puede ser posterior al ingreso")
        }

        return try {
            if (animalRepository.existeCodigoInterno(animal.codigoInterno, animal.id)) {
                return Resultado.Error("Ya existe un animal con el codigo ${animal.codigoInterno}")
            }
            val arete = animal.arete?.takeIf { it.isNotBlank() }
            if (arete != null && animalRepository.existeArete(arete, animal.id)) {
                return Resultado.Error("Ya existe un animal con el arete $arete")
            }

            Resultado.Exito(animalRepository.guardarAnimal(animal))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el animal", e)
        }
    }
}
