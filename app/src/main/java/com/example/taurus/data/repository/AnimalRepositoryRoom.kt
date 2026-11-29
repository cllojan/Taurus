package com.example.taurus.data.repository

import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.dao.AnimalDao
import com.example.taurus.data.local.room.mapper.aDominio
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.BajaAnimal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.PesajeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Seccion 4 del modelo sobre Room: compra, animal, estancia, evento y baja. */
class AnimalRepositoryRoom(
    private val dao: AnimalDao,
    private val sesion: SesionActiva
) : AnimalRepository {

    override fun observarAnimales(): Flow<List<Animal>> =
        sesion.lista(dao::observarAnimales) { it.aDominio() }

    override fun observarAnimal(id: String): Flow<Animal?> =
        dao.observarAnimal(id).map { it?.aDominio() }

    override fun observarAnimalesDePotrero(idPotrero: String): Flow<List<Animal>> =
        dao.observarAnimalesDePotrero(idPotrero).map { filas -> filas.map { it.aDominio() } }

    override fun observarCompras(): Flow<List<Compra>> =
        sesion.lista(dao::observarCompras) { it.aDominio() }

    override fun observarEstancias(): Flow<List<Estancia>> =
        sesion.lista(dao::observarEstancias) { it.aDominio() }

    override fun observarEstanciasDeAnimal(idAnimal: String): Flow<List<Estancia>> =
        dao.observarEstanciasDeAnimal(idAnimal).map { filas -> filas.map { it.aDominio() } }

    override fun observarEventos(): Flow<List<EventoAnimal>> =
        sesion.lista(dao::observarEventos) { it.aDominio() }

    override fun observarEventosDeAnimal(idAnimal: String): Flow<List<EventoAnimal>> =
        dao.observarEventosDeAnimal(idAnimal).map { filas -> filas.map { it.aDominio() } }

    override fun observarBajas(): Flow<List<BajaAnimal>> =
        sesion.lista(dao::observarBajas) { it.aDominio() }

    override suspend fun guardarAnimal(animal: Animal): String {
        dao.guardarAnimal(animal.copy(auditoria = animal.auditoria.tocar()).aEntidad())
        return animal.id
    }

    override suspend fun eliminarAnimal(id: String) = dao.eliminarAnimal(id)

    override suspend fun guardarCompra(compra: Compra): String {
        dao.guardarCompra(compra.copy(auditoria = compra.auditoria.tocar()).aEntidad())
        return compra.id
    }

    override suspend fun guardarEstancia(estancia: Estancia): String {
        dao.guardarEstancia(estancia.copy(auditoria = estancia.auditoria.tocar()).aEntidad())
        return estancia.id
    }

    override suspend fun guardarEvento(evento: EventoAnimal): String {
        dao.guardarEvento(evento.copy(auditoria = evento.auditoria.tocar()).aEntidad())
        return evento.id
    }

    override suspend fun guardarBaja(baja: BajaAnimal): String {
        dao.guardarBaja(baja.copy(auditoria = baja.auditoria.tocar()).aEntidad())
        return baja.id
    }

    override suspend fun estanciaAbiertaDe(idAnimal: String): Estancia? =
        dao.estanciaAbiertaDe(idAnimal)?.aDominio()

    override suspend fun existeCodigoInterno(codigoInterno: String, excluyendoId: String?): Boolean =
        dao.contarPorCodigoInterno(sesion.idActivoObligatorio(), codigoInterno, excluyendoId) > 0

    override suspend fun existeArete(arete: String, excluyendoId: String?): Boolean =
        dao.contarPorArete(sesion.idActivoObligatorio(), arete, excluyendoId) > 0

    override suspend fun idExplotacionActiva(): String = sesion.idActivoObligatorio()
}

/** Seccion 4 del modelo sobre Room: pesaje. */
class PesajeRepositoryRoom(
    private val dao: AnimalDao,
    private val sesion: SesionActiva
) : PesajeRepository {

    override fun observarPesajes(): Flow<List<Pesaje>> =
        sesion.lista(dao::observarPesajes) { it.aDominio() }

    override fun observarPesajesDeAnimal(idAnimal: String): Flow<List<Pesaje>> =
        dao.observarPesajesDeAnimal(idAnimal).map { filas -> filas.map { it.aDominio() } }

    override suspend fun guardar(pesaje: Pesaje): String {
        dao.guardarPesaje(pesaje.copy(auditoria = pesaje.auditoria.tocar()).aEntidad())
        return pesaje.id
    }

    override suspend fun eliminar(id: String) = dao.eliminarPesaje(id)

    override suspend fun pesajeDelDia(idAnimal: String, fecha: LocalDate): Pesaje? =
        dao.pesajeDelDia(idAnimal, fecha)?.aDominio()
}
