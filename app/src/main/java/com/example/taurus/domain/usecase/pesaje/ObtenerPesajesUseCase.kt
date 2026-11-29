package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Personal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.PersonalRepository
import com.example.taurus.domain.repository.PesajeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Pesaje con el animal al que pertenece y quien lo tomo, para el listado. */
data class PesajeConAnimal(
    val pesaje: Pesaje,
    val animal: Animal?,
    val responsable: Personal?
)

class ObtenerPesajesUseCase(
    private val pesajeRepository: PesajeRepository,
    private val animalRepository: AnimalRepository,
    private val personalRepository: PersonalRepository
) {
    operator fun invoke(): Flow<List<PesajeConAnimal>> =
        combine(
            pesajeRepository.observarPesajes(),
            animalRepository.observarAnimales(),
            personalRepository.observarPersonal()
        ) { pesajes, animales, personal ->
            val animalesPorId = animales.associateBy { it.id }
            val personalPorId = personal.associateBy { it.id }

            pesajes
                .sortedByDescending { it.fecha }
                .map { pesaje ->
                    PesajeConAnimal(
                        pesaje = pesaje,
                        animal = animalesPorId[pesaje.idAnimal],
                        responsable = pesaje.idPersonal?.let { personalPorId[it] }
                    )
                }
        }
}
