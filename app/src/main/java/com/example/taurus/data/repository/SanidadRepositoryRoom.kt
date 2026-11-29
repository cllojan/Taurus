package com.example.taurus.data.repository

import androidx.room.withTransaction
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.local.room.dao.InventarioDao
import com.example.taurus.data.local.room.dao.SanidadDao
import com.example.taurus.data.local.room.mapper.aDominio
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.TipoMovimiento
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.repository.SanidadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Seccion 5 del modelo sobre Room.
 *
 * Guardar un tratamiento toca tres relaciones (`tratamiento`,
 * `tratamiento_detalle` y `movimiento_inventario`), asi que va en una
 * transaccion: o se registra el tratamiento con su descuento de stock, o no se
 * registra nada. Si fallara a medias, el almacen quedaria descuadrado.
 */
class SanidadRepositoryRoom(
    private val db: TaurusDatabase,
    private val dao: SanidadDao,
    private val inventarioDao: InventarioDao,
    private val sesion: SesionActiva
) : SanidadRepository {

    override fun observarTratamientos(): Flow<List<Tratamiento>> =
        sesion.lista(dao::observarTratamientos) { it.aDominio() }

    override fun observarTratamientosDeAnimal(idAnimal: String): Flow<List<Tratamiento>> =
        dao.observarTratamientosDeAnimal(idAnimal).map { filas -> filas.map { it.aDominio() } }

    override fun observarDetalles(): Flow<List<TratamientoDetalle>> =
        sesion.lista(dao::observarDetalles) { it.aDominio() }

    override fun observarDetallesDeTratamiento(idTratamiento: String): Flow<List<TratamientoDetalle>> =
        dao.observarDetallesDeTratamiento(idTratamiento).map { filas -> filas.map { it.aDominio() } }

    override fun observarAnimalesEnRetiro(hoy: LocalDate): Flow<List<String>> =
        sesion.valor({ id -> dao.observarAnimalesEnRetiro(id, hoy) }, porDefecto = emptyList())

    override suspend fun guardarTratamientoCompleto(
        tratamiento: Tratamiento,
        detalles: List<TratamientoDetalle>
    ): String = db.withTransaction {
        val idExplotacion = sesion.idActivoObligatorio()
        val cabecera = tratamiento.copy(auditoria = tratamiento.auditoria.tocar())
        dao.guardarTratamiento(cabecera.aEntidad())

        detalles.forEach { detalle ->
            val linea = detalle.copy(
                idTratamiento = cabecera.id,
                auditoria = detalle.auditoria.tocar()
            )
            dao.guardarDetalle(linea.aEntidad())

            // Solo descuenta stock el detalle que declara cuanto producto se uso.
            val cantidad = linea.cantidadUsada ?: return@forEach
            inventarioDao.guardarMovimiento(
                MovimientoInventario(
                    idInsumo = linea.idInsumo,
                    idExplotacion = idExplotacion,
                    idPersonal = cabecera.idPersonal,
                    fecha = cabecera.fecha,
                    tipo = TipoMovimiento.SALIDA,
                    cantidad = cantidad,
                    costoUnitario = inventarioDao.ultimoCostoUnitario(linea.idInsumo),
                    idTratamientoDetalle = linea.id,
                    observaciones = "Tratamiento sanitario",
                    creadoPor = cabecera.creadoPor
                ).aEntidad()
            )
        }

        cabecera.id
    }

    override suspend fun eliminarTratamiento(id: String) = dao.eliminarTratamiento(id)
}
