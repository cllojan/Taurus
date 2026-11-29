package com.example.taurus.data.local.room.mapper

import com.example.taurus.data.local.room.entidad.CategoriaAnimalEntity
import com.example.taurus.data.local.room.entidad.CategoriaCostoEntity
import com.example.taurus.data.local.room.entidad.ClienteEntity
import com.example.taurus.data.local.room.entidad.EnfermedadEntity
import com.example.taurus.data.local.room.entidad.ProveedorEntity
import com.example.taurus.data.local.room.entidad.RazaEntity
import com.example.taurus.data.local.room.entidad.TipoEventoEntity
import com.example.taurus.data.local.room.entidad.TipoInsumoEntity
import com.example.taurus.domain.model.AptitudRaza
import com.example.taurus.domain.model.CategoriaAnimal
import com.example.taurus.domain.model.CategoriaCosto
import com.example.taurus.domain.model.Cliente
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.model.TipoCosto
import com.example.taurus.domain.model.TipoEvento
import com.example.taurus.domain.model.TipoInsumo

// Secciones 2 y 3: CATALOGOS y TERCEROS.

fun RazaEntity.aDominio(): Raza = Raza(
    id = idRaza,
    idExplotacion = idExplotacion,
    nombre = nombre,
    origen = origen,
    aptitud = AptitudRaza.desde(aptitud),
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Raza.aEntidad(): RazaEntity = RazaEntity(
    idRaza = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    origen = origen,
    aptitud = aptitud.texto(),
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun CategoriaAnimalEntity.aDominio(): CategoriaAnimal = CategoriaAnimal(
    id = idCategoria,
    idExplotacion = idExplotacion,
    nombre = nombre,
    sexo = Sexo.desde(sexo),
    edadMinMeses = edadMinMeses,
    edadMaxMeses = edadMaxMeses,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun CategoriaAnimal.aEntidad(): CategoriaAnimalEntity = CategoriaAnimalEntity(
    idCategoria = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    sexo = sexo.texto(),
    edadMinMeses = edadMinMeses,
    edadMaxMeses = edadMaxMeses,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun TipoEventoEntity.aDominio(): TipoEvento = TipoEvento(
    id = idTipoEvento,
    idExplotacion = idExplotacion,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun TipoEvento.aEntidad(): TipoEventoEntity = TipoEventoEntity(
    idTipoEvento = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun EnfermedadEntity.aDominio(): Enfermedad = Enfermedad(
    id = idEnfermedad,
    nombre = nombre,
    tipo = tipo,
    esNotificable = esNotificable,
    activo = activo,
    auditoria = auditoria.aDominio()
)

fun Enfermedad.aEntidad(): EnfermedadEntity = EnfermedadEntity(
    idEnfermedad = id,
    nombre = nombre,
    tipo = tipo,
    esNotificable = esNotificable,
    activo = activo,
    auditoria = auditoria.aEntidad()
)

fun TipoInsumoEntity.aDominio(): TipoInsumo = TipoInsumo(
    id = idTipoInsumo,
    nombre = nombre,
    categoria = categoria,
    activo = activo,
    auditoria = auditoria.aDominio()
)

fun TipoInsumo.aEntidad(): TipoInsumoEntity = TipoInsumoEntity(
    idTipoInsumo = id,
    nombre = nombre,
    categoria = categoria,
    activo = activo,
    auditoria = auditoria.aEntidad()
)

fun CategoriaCostoEntity.aDominio(): CategoriaCosto = CategoriaCosto(
    id = idCategoriaCosto,
    nombre = nombre,
    tipo = TipoCosto.desde(tipo),
    activo = activo,
    auditoria = auditoria.aDominio()
)

fun CategoriaCosto.aEntidad(): CategoriaCostoEntity = CategoriaCostoEntity(
    idCategoriaCosto = id,
    nombre = nombre,
    tipo = tipo.texto(),
    activo = activo,
    auditoria = auditoria.aEntidad()
)

fun ProveedorEntity.aDominio(): Proveedor = Proveedor(
    id = idProveedor,
    idExplotacion = idExplotacion,
    nombre = nombre,
    ruc = ruc,
    tipo = tipo,
    telefono = telefono,
    ubicacion = ubicacion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Proveedor.aEntidad(): ProveedorEntity = ProveedorEntity(
    idProveedor = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    ruc = ruc,
    tipo = tipo,
    telefono = telefono,
    ubicacion = ubicacion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun ClienteEntity.aDominio(): Cliente = Cliente(
    id = idCliente,
    idExplotacion = idExplotacion,
    nombre = nombre,
    ruc = ruc,
    tipo = tipo,
    telefono = telefono,
    ubicacion = ubicacion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Cliente.aEntidad(): ClienteEntity = ClienteEntity(
    idCliente = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    ruc = ruc,
    tipo = tipo,
    telefono = telefono,
    ubicacion = ubicacion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)
