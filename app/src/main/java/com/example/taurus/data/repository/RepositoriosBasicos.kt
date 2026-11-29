package com.example.taurus.data.repository

import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.dao.CatalogoDao
import com.example.taurus.data.local.room.dao.EstructuraDao
import com.example.taurus.data.local.room.mapper.aDominio
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.CategoriaAnimal
import com.example.taurus.domain.model.CategoriaCosto
import com.example.taurus.domain.model.Cliente
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.Explotacion
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Personal
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Rol
import com.example.taurus.domain.model.TipoEvento
import com.example.taurus.domain.model.TipoFinca
import com.example.taurus.domain.model.TipoInsumo
import com.example.taurus.domain.model.Usuario
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.PersonalRepository
import com.example.taurus.domain.repository.TerceroRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/*
 * Implementaciones sobre Room de los contratos de estructura, seguridad,
 * catalogos y terceros.
 *
 * Al guardar se sella `actualizado_en` con `auditoria.tocar()`: la fecha de
 * modificacion la pone la capa que escribe, no quien llama.
 */

class ExplotacionRepositoryRoom(
    private val dao: EstructuraDao,
    private val sesion: SesionActiva
) : ExplotacionRepository {

    override fun observarExplotaciones(): Flow<List<Explotacion>> =
        dao.observarExplotaciones().map { filas -> filas.map { it.aDominio() } }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarExplotacionActiva(): Flow<Explotacion?> =
        sesion.idExplotacion.flatMapLatest { id ->
            if (id == null) flowOf(null) else dao.observarExplotacion(id).map { it?.aDominio() }
        }

    override fun observarTiposFinca(): Flow<List<TipoFinca>> =
        sesion.lista(dao::observarTiposFinca) { it.aDominio() }

    override fun observarFincas(): Flow<List<Finca>> =
        sesion.lista(dao::observarFincas) { it.aDominio() }

    override fun observarPotreros(): Flow<List<Potrero>> =
        sesion.lista(dao::observarPotreros) { it.aDominio() }

    override fun observarPotrerosDeFinca(idFinca: String): Flow<List<Potrero>> =
        dao.observarPotrerosDeFinca(idFinca).map { filas -> filas.map { it.aDominio() } }

    override suspend fun guardarExplotacion(explotacion: Explotacion): String {
        dao.guardarExplotacion(explotacion.copy(auditoria = explotacion.auditoria.tocar()).aEntidad())
        return explotacion.id
    }

    override suspend fun guardarTipoFinca(tipoFinca: TipoFinca): String {
        dao.guardarTipoFinca(tipoFinca.copy(auditoria = tipoFinca.auditoria.tocar()).aEntidad())
        return tipoFinca.id
    }

    override suspend fun guardarFinca(finca: Finca): String {
        dao.guardarFinca(finca.copy(auditoria = finca.auditoria.tocar()).aEntidad())
        return finca.id
    }

    override suspend fun guardarPotrero(potrero: Potrero): String {
        dao.guardarPotrero(potrero.copy(auditoria = potrero.auditoria.tocar()).aEntidad())
        return potrero.id
    }

    override suspend fun eliminarPotrero(id: String) = dao.eliminarPotrero(id)
}

class PersonalRepositoryRoom(
    private val dao: EstructuraDao,
    private val sesion: SesionActiva
) : PersonalRepository {

    override fun observarPersonal(): Flow<List<Personal>> =
        sesion.lista(dao::observarPersonal) { it.aDominio() }

    override fun observarRoles(): Flow<List<Rol>> =
        dao.observarRoles().map { filas -> filas.map { it.aDominio() } }

    override fun observarUsuarioDePersona(idPersonal: String): Flow<Usuario?> =
        dao.observarUsuarioDePersona(idPersonal).map { it?.aDominio() }

    override suspend fun guardarPersonal(personal: Personal): String {
        dao.guardarPersonal(personal.copy(auditoria = personal.auditoria.tocar()).aEntidad())
        return personal.id
    }

    override suspend fun guardarRol(rol: Rol): String {
        dao.guardarRol(rol.copy(auditoria = rol.auditoria.tocar()).aEntidad())
        return rol.id
    }

    override suspend fun guardarUsuario(usuario: Usuario): String {
        dao.guardarUsuario(usuario.copy(auditoria = usuario.auditoria.tocar()).aEntidad())
        return usuario.id
    }

    override suspend fun usuarioPorNombre(username: String): Usuario? =
        dao.usuarioPorNombre(username)?.aDominio()

    override suspend fun eliminarPersonal(id: String) = dao.eliminarPersonal(id)
}

class CatalogoRepositoryRoom(
    private val dao: CatalogoDao,
    private val sesion: SesionActiva
) : CatalogoRepository {

    override fun observarRazas(): Flow<List<Raza>> =
        sesion.lista(dao::observarRazas) { it.aDominio() }

    override fun observarCategoriasAnimal(): Flow<List<CategoriaAnimal>> =
        sesion.lista(dao::observarCategoriasAnimal) { it.aDominio() }

    override fun observarTiposEvento(): Flow<List<TipoEvento>> =
        sesion.lista(dao::observarTiposEvento) { it.aDominio() }

    override fun observarEnfermedades(): Flow<List<Enfermedad>> =
        dao.observarEnfermedades().map { filas -> filas.map { it.aDominio() } }

    override fun observarTiposInsumo(): Flow<List<TipoInsumo>> =
        dao.observarTiposInsumo().map { filas -> filas.map { it.aDominio() } }

    override fun observarCategoriasCosto(): Flow<List<CategoriaCosto>> =
        dao.observarCategoriasCosto().map { filas -> filas.map { it.aDominio() } }

    override suspend fun guardarRaza(raza: Raza): String {
        dao.guardarRaza(raza.copy(auditoria = raza.auditoria.tocar()).aEntidad())
        return raza.id
    }

    override suspend fun guardarCategoriaAnimal(categoria: CategoriaAnimal): String {
        dao.guardarCategoriaAnimal(categoria.copy(auditoria = categoria.auditoria.tocar()).aEntidad())
        return categoria.id
    }

    override suspend fun guardarTipoEvento(tipoEvento: TipoEvento): String {
        dao.guardarTipoEvento(tipoEvento.copy(auditoria = tipoEvento.auditoria.tocar()).aEntidad())
        return tipoEvento.id
    }

    override suspend fun guardarEnfermedad(enfermedad: Enfermedad): String {
        dao.guardarEnfermedad(enfermedad.copy(auditoria = enfermedad.auditoria.tocar()).aEntidad())
        return enfermedad.id
    }

    override suspend fun guardarTipoInsumo(tipoInsumo: TipoInsumo): String {
        dao.guardarTipoInsumo(tipoInsumo.copy(auditoria = tipoInsumo.auditoria.tocar()).aEntidad())
        return tipoInsumo.id
    }

    override suspend fun guardarCategoriaCosto(categoria: CategoriaCosto): String {
        dao.guardarCategoriaCosto(categoria.copy(auditoria = categoria.auditoria.tocar()).aEntidad())
        return categoria.id
    }
}

class TerceroRepositoryRoom(
    private val dao: CatalogoDao,
    private val sesion: SesionActiva
) : TerceroRepository {

    override fun observarProveedores(): Flow<List<Proveedor>> =
        sesion.lista(dao::observarProveedores) { it.aDominio() }

    override fun observarClientes(): Flow<List<Cliente>> =
        sesion.lista(dao::observarClientes) { it.aDominio() }

    override suspend fun guardarProveedor(proveedor: Proveedor): String {
        dao.guardarProveedor(proveedor.copy(auditoria = proveedor.auditoria.tocar()).aEntidad())
        return proveedor.id
    }

    override suspend fun guardarCliente(cliente: Cliente): String {
        dao.guardarCliente(cliente.copy(auditoria = cliente.auditoria.tocar()).aEntidad())
        return cliente.id
    }

    override suspend fun eliminarProveedor(id: String) = dao.eliminarProveedor(id)

    override suspend fun eliminarCliente(id: String) = dao.eliminarCliente(id)
}
