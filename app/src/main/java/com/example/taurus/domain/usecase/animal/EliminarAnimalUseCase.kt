package com.example.taurus.domain.usecase.animal

import com.example.taurus.domain.repository.AnimalRepository

/**
 * Borra un animal y, en cascada, sus pesajes, estancias, eventos, tratamientos
 * y bajas (lo declaran las claves ajenas de la capa de datos).
 *
 * Un animal ya vendido no se puede borrar: `venta_animal` lo referencia con
 * RESTRICT, asi que la factura protege su propio detalle.
 */
class EliminarAnimalUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(idAnimal: String) = animalRepository.eliminarAnimal(idAnimal)
}
