package com.example.taurus.domain.usecase.animal

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.BajaAnimal
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.MotivoBaja
import com.example.taurus.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Da de baja un animal: la salida del hato que **no** es una venta.
 *
 * Es la contraparte de la venta y el otro final posible de la vida de un
 * animal. Sin esta pantalla, un animal muerto se quedaba para siempre en el
 * inventario: contaba en el total del hato, en el peso promedio y en la GDP
 * media, y falseaba las tres.
 *
 * En PostgreSQL el trigger `fn_aplicar_baja_animal` traduce el motivo a estado
 * y cierra la estancia. Esa logica **no corre en SQLite**, asi que este caso de
 * uso hace lo mismo en Kotlin: marca el animal, le pone fecha de salida y le
 * cierra el potrero. Si alguna vez se cambia la regla, hay que cambiarla en los
 * dos lados.
 */
class RegistrarBajaUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        idAnimal: String,
        motivo: MotivoBaja,
        fecha: LocalDate = LocalDate.now(),
        causaProbable: String? = null,
        pesoEstimado: Double? = null,
        observaciones: String? = null
    ): Resultado<String> {
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha de la baja no puede estar en el futuro")
        }
        if (pesoEstimado != null && (pesoEstimado <= 0.0 || pesoEstimado >= PESO_MAXIMO_KG)) {
            return Resultado.Error("El peso estimado no es posible, revisa el dato")
        }

        return try {
            val animal = animalRepository.observarAnimal(idAnimal).first()
                ?: return Resultado.Error("El animal ya no existe")

            // Un animal que ya salio no se da de baja otra vez. El esquema lo
            // defiende con UNIQUE(id_animal) y con fn_validar_baja_animal.
            if (!animal.sigueEnFinca) {
                return Resultado.Error(
                    "${animal.etiquetaVisible} ya salio del hato (${animal.estado.etiqueta})"
                )
            }
            if (fecha.isBefore(animal.fechaIngreso)) {
                return Resultado.Error(
                    "La baja no puede ser anterior al ingreso (${animal.fechaIngreso})"
                )
            }

            val baja = BajaAnimal(
                idAnimal = idAnimal,
                fecha = fecha,
                motivo = motivo,
                causaProbable = causaProbable?.trim()?.takeIf { it.isNotBlank() },
                pesoEstimado = pesoEstimado,
                observaciones = observaciones?.trim()?.takeIf { it.isNotBlank() }
            )
            animalRepository.guardarBaja(baja)

            // Lo que en PostgreSQL hace el trigger.
            animalRepository.guardarAnimal(
                animal.copy(
                    estado = motivo.aEstado(),
                    fechaSalida = fecha,
                    motivoSalida = motivo.etiqueta,
                    auditoria = animal.auditoria.tocar()
                )
            )
            animalRepository.estanciaAbiertaDe(idAnimal)?.let { abierta ->
                animalRepository.guardarEstancia(
                    abierta.copy(
                        fechaSalida = fecha,
                        motivo = abierta.motivo ?: "Salida por baja"
                    )
                )
            }

            Resultado.Exito(baja.id)
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar la baja", e)
        }
    }

    /**
     * Traduccion de motivo a estado, igual que `fn_aplicar_baja_animal`: solo
     * la muerte deja al animal como `muerto`; robo, descarte y otro lo dejan
     * como `descartado`.
     */
    private fun MotivoBaja.aEstado(): EstadoAnimal = when (this) {
        MotivoBaja.MUERTE -> EstadoAnimal.MUERTO
        else -> EstadoAnimal.DESCARTADO
    }

    private companion object {
        const val PESO_MAXIMO_KG = 2_000.0
    }
}

/**
 * Registra un evento de manejo: la bitacora libre del animal.
 *
 * Aqui entra lo que no es un pesaje ni un tratamiento -- marcaje, revision,
 * cambio de arete, paso a engorde -- tipificado por el catalogo `tipo_evento`.
 * Es el registro que explica, meses despues, por que un animal hizo lo que
 * hizo.
 */
class RegistrarEventoUseCase(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        idAnimal: String,
        idTipoEvento: String,
        fecha: LocalDate = LocalDate.now(),
        observaciones: String? = null
    ): Resultado<String> {
        if (fecha.isAfter(LocalDate.now())) {
            return Resultado.Error("La fecha del evento no puede estar en el futuro")
        }

        return try {
            val animal = animalRepository.observarAnimal(idAnimal).first()
                ?: return Resultado.Error("El animal ya no existe")
            if (fecha.isBefore(animal.fechaIngreso)) {
                return Resultado.Error(
                    "El evento no puede ser anterior al ingreso (${animal.fechaIngreso})"
                )
            }
            if (animal.fechaSalida != null && fecha.isAfter(animal.fechaSalida)) {
                return Resultado.Error(
                    "${animal.etiquetaVisible} salio del hato el ${animal.fechaSalida}"
                )
            }

            val evento = EventoAnimal(
                idAnimal = idAnimal,
                idTipoEvento = idTipoEvento,
                fecha = fecha,
                observaciones = observaciones?.trim()?.takeIf { it.isNotBlank() }
            )
            Resultado.Exito(animalRepository.guardarEvento(evento))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar el evento", e)
        }
    }
}
