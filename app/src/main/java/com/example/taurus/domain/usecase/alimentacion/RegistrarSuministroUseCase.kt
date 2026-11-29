package com.example.taurus.domain.usecase.alimentacion

import com.example.taurus.core.common.Resultado
import com.example.taurus.core.util.redondear
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.repository.InventarioRepository
import kotlinx.coroutines.flow.first

/**
 * Suministro registrado. [aviso] trae una advertencia que no invalida el
 * registro, de modo que un caso dudoso no se confunde con un fallo.
 */
data class SuministroRegistrado(
    val idSuministro: String,
    val aviso: String? = null
)

/**
 * Registra la entrega de alimento a un potrero.
 *
 * Avisa cuando la cantidad entregada supera el stock calculado, pero no lo
 * impide: el almacen real de la finca suele ir por delante de lo capturado y
 * bloquear el registro haria que el dato nunca se anote. El movimiento queda en
 * el libro de inventario, con saldo negativo si hace falta, para que se corrija.
 */
class RegistrarSuministroUseCase(
    private val inventarioRepository: InventarioRepository
) {
    suspend operator fun invoke(suministro: Suministro): Resultado<SuministroRegistrado> {
        if (suministro.cantidad <= 0.0) {
            return Resultado.Error("La cantidad debe ser mayor a cero")
        }

        return try {
            val stock = inventarioRepository.observarStock(suministro.idInsumo).first()
            val id = inventarioRepository.registrarSuministro(suministro)

            val aviso = if (suministro.cantidad > stock) {
                "Registrado. Ojo: entregaste ${suministro.cantidad.redondear()} y el stock " +
                    "calculado era ${stock.redondear()}; revisa el inventario."
            } else {
                null
            }

            Resultado.Exito(SuministroRegistrado(id, aviso))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo registrar el suministro", e)
        }
    }
}
