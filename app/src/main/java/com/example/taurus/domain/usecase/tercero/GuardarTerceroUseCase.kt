package com.example.taurus.domain.usecase.tercero

import com.example.taurus.core.common.Resultado
import com.example.taurus.domain.model.Cliente
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.TerceroRepository
import kotlinx.coroutines.flow.first

/**
 * Datos de un tercero, tal como se capturan en el formulario.
 *
 * Proveedor y cliente tienen exactamente las mismas columnas en el esquema, y
 * por eso comparten formulario: lo unico que cambia es de que lado del negocio
 * esta. Duplicar el modelo para los dos no agregaria nada.
 */
data class DatosTercero(
    val nombre: String,
    val ruc: String? = null,
    val tipo: String? = null,
    val telefono: String? = null,
    val ubicacion: String? = null
)

/**
 * Da de alta o renombra un proveedor: a quien se le compran los animales y los
 * insumos.
 *
 * Hacia falta porque sin el no se puede registrar una compra con proveedor, y
 * la unica forma de tener uno era el sembrado de demostracion. `proveedor` era
 * una de las dos tablas del modelo a las que la app no llegaba.
 */
class GuardarProveedorUseCase(
    private val terceroRepository: TerceroRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        datos: DatosTercero,
        existente: Proveedor? = null
    ): Resultado<String> {
        val nombre = datos.nombre.trim()
        if (nombre.isBlank()) {
            return Resultado.Error("El nombre del proveedor es obligatorio")
        }

        return try {
            // El esquema no obliga a que el nombre sea unico, pero dos
            // proveedores con el mismo nombre no se distinguen en un selector,
            // y elegir el equivocado desvia el costo de una compra entera.
            val repetido = terceroRepository.observarProveedores().first()
                .any { it.id != existente?.id && it.nombre.equals(nombre, ignoreCase = true) }
            if (repetido) {
                return Resultado.Error("Ya existe un proveedor llamado $nombre")
            }

            val proveedor = (existente ?: Proveedor(
                idExplotacion = animalRepository.idExplotacionActiva(),
                nombre = nombre
            )).copy(
                nombre = nombre,
                ruc = datos.ruc?.trim()?.takeIf { it.isNotBlank() },
                tipo = datos.tipo?.trim()?.takeIf { it.isNotBlank() },
                telefono = datos.telefono?.trim()?.takeIf { it.isNotBlank() },
                ubicacion = datos.ubicacion?.trim()?.takeIf { it.isNotBlank() }
            )

            Resultado.Exito(terceroRepository.guardarProveedor(proveedor))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el proveedor", e)
        }
    }
}

/** Da de alta o renombra un cliente: a quien se le venden los animales. */
class GuardarClienteUseCase(
    private val terceroRepository: TerceroRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        datos: DatosTercero,
        existente: Cliente? = null
    ): Resultado<String> {
        val nombre = datos.nombre.trim()
        if (nombre.isBlank()) {
            return Resultado.Error("El nombre del cliente es obligatorio")
        }

        return try {
            val repetido = terceroRepository.observarClientes().first()
                .any { it.id != existente?.id && it.nombre.equals(nombre, ignoreCase = true) }
            if (repetido) {
                return Resultado.Error("Ya existe un cliente llamado $nombre")
            }

            val cliente = (existente ?: Cliente(
                idExplotacion = animalRepository.idExplotacionActiva(),
                nombre = nombre
            )).copy(
                nombre = nombre,
                ruc = datos.ruc?.trim()?.takeIf { it.isNotBlank() },
                tipo = datos.tipo?.trim()?.takeIf { it.isNotBlank() },
                telefono = datos.telefono?.trim()?.takeIf { it.isNotBlank() },
                ubicacion = datos.ubicacion?.trim()?.takeIf { it.isNotBlank() }
            )

            Resultado.Exito(terceroRepository.guardarCliente(cliente))
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "No se pudo guardar el cliente", e)
        }
    }
}

/** Proveedores y clientes activos, para los selectores de los formularios. */
class ObtenerTercerosUseCase(
    private val terceroRepository: TerceroRepository
) {
    fun proveedores() = terceroRepository.observarProveedores()
    fun clientes() = terceroRepository.observarClientes()
}
