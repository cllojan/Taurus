package com.example.taurus.data.local.room.mapper

import com.example.taurus.data.local.room.entidad.ExplotacionEntity
import com.example.taurus.data.local.room.entidad.FincaEntity
import com.example.taurus.data.local.room.entidad.PersonalEntity
import com.example.taurus.data.local.room.entidad.PotreroEntity
import com.example.taurus.data.local.room.entidad.RolEntity
import com.example.taurus.data.local.room.entidad.TipoFincaEntity
import com.example.taurus.data.local.room.entidad.UsuarioEntity
import com.example.taurus.domain.model.Explotacion
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Personal
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Rol
import com.example.taurus.domain.model.TipoFinca
import com.example.taurus.domain.model.TipoPersonal
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.domain.model.Usuario

// Seccion 1: ESTRUCTURA Y SEGURIDAD.

fun ExplotacionEntity.aDominio(): Explotacion = Explotacion(
    id = idExplotacion,
    nombre = nombre,
    propietario = propietario,
    ruc = ruc,
    ubicacion = ubicacion,
    pesoMetaKg = pesoMetaKg,
    // Un literal desconocido cae a kilogramos en vez de reventar: la unidad es
    // una preferencia de presentacion, no un dato del que dependa un calculo.
    unidadPeso = UnidadPeso.desde(unidadPeso) ?: UnidadPeso.KILOGRAMO,
    auditoria = auditoria.aDominio()
)

fun Explotacion.aEntidad(): ExplotacionEntity = ExplotacionEntity(
    idExplotacion = id,
    nombre = nombre,
    propietario = propietario,
    ruc = ruc,
    ubicacion = ubicacion,
    pesoMetaKg = pesoMetaKg,
    unidadPeso = unidadPeso.valor,
    auditoria = auditoria.aEntidad()
)

fun TipoFincaEntity.aDominio(): TipoFinca = TipoFinca(
    id = idTipoFinca,
    idExplotacion = idExplotacion,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun TipoFinca.aEntidad(): TipoFincaEntity = TipoFincaEntity(
    idTipoFinca = id,
    idExplotacion = idExplotacion,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun FincaEntity.aDominio(): Finca = Finca(
    id = idFinca,
    idExplotacion = idExplotacion,
    idTipoFinca = idTipoFinca,
    nombre = nombre,
    ubicacion = ubicacion,
    areaHa = areaHa,
    activa = activa,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Finca.aEntidad(): FincaEntity = FincaEntity(
    idFinca = id,
    idExplotacion = idExplotacion,
    idTipoFinca = idTipoFinca,
    nombre = nombre,
    ubicacion = ubicacion,
    areaHa = areaHa,
    activa = activa,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun PotreroEntity.aDominio(): Potrero = Potrero(
    id = idPotrero,
    idFinca = idFinca,
    nombre = nombre,
    areaHa = areaHa,
    tipoPasto = tipoPasto,
    capacidadAnimales = capacidadAnimales,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Potrero.aEntidad(): PotreroEntity = PotreroEntity(
    idPotrero = id,
    idFinca = idFinca,
    nombre = nombre,
    areaHa = areaHa,
    tipoPasto = tipoPasto,
    capacidadAnimales = capacidadAnimales,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun PersonalEntity.aDominio(): Personal = Personal(
    id = idPersonal,
    idExplotacion = idExplotacion,
    cedula = cedula,
    nombres = nombres,
    apellidos = apellidos,
    tipo = TipoPersonal.desde(tipo) ?: TipoPersonal.TRABAJADOR,
    registroProfesional = registroProfesional,
    telefono = telefono,
    activo = activo,
    auditoria = auditoria.aDominio()
)

fun Personal.aEntidad(): PersonalEntity = PersonalEntity(
    idPersonal = id,
    idExplotacion = idExplotacion,
    cedula = cedula,
    nombres = nombres,
    apellidos = apellidos,
    tipo = tipo.valor,
    registroProfesional = registroProfesional,
    telefono = telefono,
    activo = activo,
    auditoria = auditoria.aEntidad()
)

fun RolEntity.aDominio(): Rol = Rol(
    id = idRol,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    auditoria = auditoria.aDominio()
)

fun Rol.aEntidad(): RolEntity = RolEntity(
    idRol = id,
    nombre = nombre,
    descripcion = descripcion,
    activo = activo,
    auditoria = auditoria.aEntidad()
)

fun UsuarioEntity.aDominio(): Usuario = Usuario(
    id = idUsuario,
    idPersonal = idPersonal,
    idRol = idRol,
    username = username,
    passwordHash = passwordHash,
    activo = activo,
    ultimoAcceso = ultimoAcceso,
    auditoria = auditoria.aDominio()
)

fun Usuario.aEntidad(): UsuarioEntity = UsuarioEntity(
    idUsuario = id,
    idPersonal = idPersonal,
    idRol = idRol,
    username = username,
    passwordHash = passwordHash,
    activo = activo,
    ultimoAcceso = ultimoAcceso,
    auditoria = auditoria.aEntidad()
)
