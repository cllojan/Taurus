package com.example.taurus.domain.usecase.potrero

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.repository.ExplotacionRepository
import kotlinx.coroutines.flow.first

/**
 * Crea o renombra un potrero.
 *
 * `(id_finca, nombre)` es clave candidata, asi que el nombre repetido se
 * detecta aqui para devolver un mensaje entendible en vez de dejar que salte
 * la restriccion de la base.
 */
class GuardarPotreroUseCase(
    private val explotacionRepository: ExplotacionRepository
) {
    suspend operator fun invoke(potrero: Potrero): Resultado<String> {
        if (potrero.nombre.isBlank()) {
            return Resultado.Error("El nombre del potrero es obligatorio")
        }
        if (potrero.areaHa != null && potrero.areaHa <= 0.0) {
            return Resultado.Error("El área debe ser mayor a cero")
        }
        if (potrero.capacidadAnimales != null && potrero.capacidadAnimales <= 0) {
            return Resultado.Error("La capacidad debe ser mayor a cero")
        }

        return try {
            val repetido = explotacionRepository.observarPotrerosDeFinca(potrero.idFinca)
                .first()
                .any { it.id != potrero.id && it.nombre.equals(potrero.nombre.trim(), true) }
            if (repetido) {
                return Resultado.Error("Esa finca ya tiene un potrero llamado ${potrero.nombre}")
            }

            Resultado.Exito(
                explotacionRepository.guardarPotrero(potrero.copy(nombre = potrero.nombre.trim()))
            )
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el potrero", e)
        }
    }
}
