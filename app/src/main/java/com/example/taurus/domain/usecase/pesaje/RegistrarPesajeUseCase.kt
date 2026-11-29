package com.example.taurus.domain.usecase.pesaje

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.PesajeRepository

/**
 * Registra una basculada.
 *
 * `(id_animal, fecha)` es clave candidata: solo hay un pesaje por animal y dia.
 * Si ya existe uno, se actualiza en vez de fallar, que es lo que espera quien
 * corrige un peso mal anotado en la misma jornada.
 */
class RegistrarPesajeUseCase(
    private val pesajeRepository: PesajeRepository
) {
    suspend operator fun invoke(pesaje: Pesaje): Resultado<String> {
        if (pesaje.pesoKg <= 0.0) {
            return Resultado.Error("El peso debe ser mayor a cero")
        }
        if (pesaje.condicionCorporal != null && pesaje.condicionCorporal !in 1.0..5.0) {
            return Resultado.Error("La condicion corporal se mide de 1 a 5")
        }

        return try {
            val existente = pesajeRepository.pesajeDelDia(pesaje.idAnimal, pesaje.fecha)
            val aGuardar = if (existente != null) pesaje.copy(id = existente.id) else pesaje
            Resultado.Exito(pesajeRepository.guardar(aGuardar))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar el pesaje", e)
        }
    }
}
