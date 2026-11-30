package com.example.taurus.data.repository

import androidx.room.withTransaction
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.local.room.dao.InventarioDao
import com.example.taurus.data.local.room.mapper.aDominio
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.TipoMovimiento
import com.example.taurus.domain.repository.InventarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Seccion 6 del modelo sobre Room.
 *
 * Toda entrada o salida de almacen se escribe junto con su movimiento en una
 * transaccion: el stock es el saldo de `movimiento_inventario`, asi que un
 * documento sin su movimiento seria stock perdido o duplicado.
 */
class InventarioRepositoryRoom(
    private val db: TaurusDatabase,
    private val dao: InventarioDao,
    private val sesion: SesionActiva
) : InventarioRepository {

    override fun observarInsumos(): Flow<List<Insumo>> =
        sesion.lista(dao::observarInsumos) { it.aDominio() }

    override fun observarMovimientos(): Flow<List<MovimientoInventario>> =
        sesion.lista(dao::observarMovimientos) { it.aDominio() }

    override fun observarMovimientosDeInsumo(idInsumo: String): Flow<List<MovimientoInventario>> =
        dao.observarMovimientosDeInsumo(idInsumo).map { filas -> filas.map { it.aDominio() } }

    override fun observarStock(idInsumo: String): Flow<Double> = dao.observarStock(idInsumo)

    override fun observarComprasInsumo(): Flow<List<CompraInsumo>> =
        sesion.lista(dao::observarComprasInsumo) { it.aDominio() }

    override fun observarDetallesCompraInsumo(): Flow<List<CompraInsumoDetalle>> =
        sesion.lista(dao::observarDetallesCompraInsumo) { it.aDominio() }

    override fun observarSuministros(): Flow<List<Suministro>> =
        sesion.lista(dao::observarSuministros) { it.aDominio() }

    override fun observarSuministrosDePotrero(idPotrero: String): Flow<List<Suministro>> =
        dao.observarSuministrosDePotrero(idPotrero).map { filas -> filas.map { it.aDominio() } }

    override fun observarCostoSuministrosDesde(desde: LocalDate): Flow<Double> =
        sesion.valor({ id -> dao.observarCostoSuministrosDesde(id, desde) }, porDefecto = 0.0)

    override suspend fun guardarInsumo(insumo: Insumo): String {
        dao.guardarInsumo(insumo.copy(auditoria = insumo.auditoria.tocar()).aEntidad())
        return insumo.id
    }

    override suspend fun registrarCompraInsumo(
        compra: CompraInsumo,
        detalles: List<CompraInsumoDetalle>
    ): String = db.withTransaction {
        // Con llaves UUID el id lo trae ya puesto el objeto de dominio, asi que
        // la cabecera y su detalle se pueden enlazar antes de tocar la base: ya
        // no hay que insertar el padre primero para que la base diga como se
        // llama.
        val cabecera = compra.copy(auditoria = compra.auditoria.tocar())
        dao.guardarCompraInsumo(cabecera.aEntidad())

        detalles.forEach { detalle ->
            val linea = detalle.copy(
                idCompraInsumo = cabecera.id,
                auditoria = detalle.auditoria.tocar()
            )
            dao.guardarDetalleCompraInsumo(linea.aEntidad())

            dao.guardarMovimiento(
                MovimientoInventario(
                    idInsumo = linea.idInsumo,
                    idExplotacion = cabecera.idExplotacion,
                    fecha = cabecera.fecha,
                    tipo = TipoMovimiento.ENTRADA,
                    cantidad = linea.cantidad,
                    costoUnitario = linea.costoUnitario,
                    idCompraInsumoDetalle = linea.id,
                    observaciones = cabecera.numeroFactura?.let { "Factura $it" },
                    creadoPor = cabecera.creadoPor
                ).aEntidad()
            )
        }

        cabecera.id
    }

    override suspend fun registrarSuministro(suministro: Suministro): String = db.withTransaction {
        val idExplotacion = sesion.idActivoObligatorio()
        val fila = suministro.copy(auditoria = suministro.auditoria.tocar())
        dao.guardarSuministro(fila.aEntidad())

        dao.guardarMovimiento(
            MovimientoInventario(
                idInsumo = fila.idInsumo,
                idExplotacion = idExplotacion,
                idPersonal = fila.idPersonal,
                fecha = fila.fecha,
                tipo = TipoMovimiento.SALIDA,
                cantidad = fila.cantidad,
                // Valora la salida al ultimo costo de compra conocido del insumo.
                costoUnitario = dao.ultimoCostoUnitario(fila.idInsumo),
                idSuministro = fila.id,
                observaciones = "Suministro a potrero",
                creadoPor = fila.creadoPor
            ).aEntidad()
        )

        fila.id
    }

    override suspend fun eliminarSuministro(id: String) = dao.eliminarSuministro(id)
}
