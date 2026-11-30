package com.example.taurus.domain.usecase.animal

import com.example.taurus.core.common.Resultado
import com.example.taurus.core.util.nuevoId
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Mueve varios animales de potrero en una sola operacion.
 *
 * ## Por que es una pantalla y no veinte
 *
 * `CLAUDE.md` lo dice sin rodeos: *"mover 20 toros de potrero es una pantalla,
 * no veinte. Esto decide si la app se usa o se abandona."* La rotacion de
 * potrero es la operacion mas frecuente de la finca -- cada uno a cuatro meses
 * en desarrollo, cada mes en engorde -- y mueve al grupo entero.
 *
 * ## Que escribe
 *
 * Por cada animal: cierra su estancia abierta con [fecha] y abre una nueva en
 * el potrero de destino **con la misma fecha**. El relevo en el mismo dia
 * funciona porque la restriccion de exclusion del esquema usa un rango
 * semiabierto `[fecha_entrada, fecha_salida)`: `fecha_salida` es el dia en que
 * el animal ya no esta ahi. Con el rango cerrado que tenia antes, cerrar y
 * abrir el mismo dia se solapaba y cada traslado obligaba a dejar un dia de
 * hueco.
 *
 * ## El grupo que se movio junto
 *
 * Todas las estancias nuevas comparten [Estancia.idMovimientoGrupo]. Sin eso,
 * si se mueven veinte animales y uno se registro mal, no hay forma de saber que
 * los veinte iban juntos -- ni de deshacer el movimiento completo desde la
 * pantalla de conflictos cuando llegue la sincronizacion.
 */
class MoverAnimalesUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        idsAnimales: List<String>,
        idPotreroDestino: String,
        fecha: LocalDate = LocalDate.now(),
        motivo: String = "Rotacion de potrero",
        idPersonal: String? = null
    ): Resultado<Int> {
        if (idsAnimales.isEmpty()) {
            return Resultado.Error("Selecciona al menos un animal para mover")
        }
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha del movimiento no puede estar en el futuro")
        }

        return try {
            val animales = animalRepository.observarAnimales().first().associateBy { it.id }

            // Un animal que ya salio del hato no se mueve: el esquema lo
            // rechaza con fn_animal_debe_estar_activo, y aqui se dice antes y
            // con el nombre del animal.
            idsAnimales.forEach { id ->
                val animal = animales[id]
                    ?: return Resultado.Error("Uno de los animales ya no existe")
                if (!animal.sigueEnFinca) {
                    return Resultado.Error(
                        "${animal.etiquetaVisible} ya salio del hato (${animal.estado.etiqueta})"
                    )
                }
                if (fecha.isBefore(animal.fechaIngreso)) {
                    return Resultado.Error(
                        "${animal.etiquetaVisible} ingreso el ${animal.fechaIngreso}: " +
                            "el movimiento no puede ser anterior"
                    )
                }
            }

            // Un id por movimiento, compartido por las N estancias nuevas.
            val idGrupo = nuevoId()
            var movidos = 0

            idsAnimales.forEach { idAnimal ->
                val abierta = animalRepository.estanciaAbiertaDe(idAnimal)

                // Ya esta ahi: no se abre una estancia duplicada ni se corta la
                // que lleva abierta, porque eso falsearia los dias en potrero.
                if (abierta?.idPotrero == idPotreroDestino) return@forEach

                if (abierta != null) {
                    animalRepository.guardarEstancia(
                        abierta.copy(fechaSalida = fecha, motivo = abierta.motivo ?: motivo)
                    )
                }
                animalRepository.guardarEstancia(
                    Estancia(
                        idAnimal = idAnimal,
                        idPotrero = idPotreroDestino,
                        idPersonal = idPersonal,
                        fechaEntrada = fecha,
                        motivo = motivo,
                        idMovimientoGrupo = idGrupo
                    )
                )
                movidos++
            }

            Resultado.Exito(movidos)
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo mover los animales", e)
        }
    }
}
