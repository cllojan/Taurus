package com.example.taurus.data.repository

import androidx.room.withTransaction
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.local.room.dao.AnimalDao
import com.example.taurus.data.local.room.dao.ComercialDao
import com.example.taurus.data.local.room.mapper.aDominio
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.repository.ComercialRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Seccion 7 del modelo sobre Room.
 *
 * Registrar una venta cierra el ciclo de vida del animal, y eso toca cuatro
 * relaciones: `venta`, `venta_animal`, `animal` (pasa a VENDIDO con su fecha de
 * salida) y `estancia` (se cierra la que estaba abierta). Va en una transaccion
 * porque a medias dejaria animales vendidos que siguen ocupando un potrero, o
 * animales en inventario que ya estan facturados.
 */
class ComercialRepositoryRoom(
    private val db: TaurusDatabase,
    private val dao: ComercialDao,
    private val animalDao: AnimalDao,
    private val sesion: SesionActiva
) : ComercialRepository {

    override fun observarVentas(): Flow<List<Venta>> =
        sesion.lista(dao::observarVentas) { it.aDominio() }

    override fun observarDetallesVenta(): Flow<List<VentaAnimal>> =
        sesion.lista(dao::observarDetallesVenta) { it.aDominio() }

    override fun observarAnimalesDeVenta(idVenta: String): Flow<List<VentaAnimal>> =
        dao.observarAnimalesDeVenta(idVenta).map { filas -> filas.map { it.aDominio() } }

    override fun observarCostos(): Flow<List<Costo>> =
        sesion.lista(dao::observarCostos) { it.aDominio() }

    override fun observarCostoTotalDesde(desde: LocalDate): Flow<Double> =
        sesion.valor({ id -> dao.observarCostoTotalDesde(id, desde) }, porDefecto = 0.0)

    override suspend fun registrarVenta(
        venta: Venta,
        detalles: List<VentaAnimal>
    ): String = db.withTransaction {
        val cabecera = venta.copy(auditoria = venta.auditoria.tocar())
        dao.guardarVenta(cabecera.aEntidad())

        detalles.forEach { detalle ->
            dao.guardarVentaAnimal(
                detalle
                    .copy(idVenta = cabecera.id, auditoria = detalle.auditoria.tocar())
                    .aEntidad()
            )

            val animal = animalDao.animalPorId(detalle.idAnimal)?.aDominio()
            if (animal != null) {
                animalDao.guardarAnimal(
                    animal.copy(
                        estado = EstadoAnimal.VENDIDO,
                        fechaSalida = venta.fecha,
                        motivoSalida = "Venta",
                        auditoria = animal.auditoria.tocar()
                    ).aEntidad()
                )
            }

            // El animal vendido deja de ocupar el potrero.
            val estancia = animalDao.estanciaAbiertaDe(detalle.idAnimal)?.aDominio()
            if (estancia != null) {
                animalDao.guardarEstancia(
                    estancia.copy(
                        fechaSalida = venta.fecha,
                        motivo = "Venta",
                        auditoria = estancia.auditoria.tocar()
                    ).aEntidad()
                )
            }
        }

        cabecera.id
    }

    override suspend fun guardarCosto(costo: Costo): String {
        dao.guardarCosto(costo.copy(auditoria = costo.auditoria.tocar()).aEntidad())
        return costo.id
    }

    override suspend fun eliminarVenta(id: String) = dao.eliminarVenta(id)
}
