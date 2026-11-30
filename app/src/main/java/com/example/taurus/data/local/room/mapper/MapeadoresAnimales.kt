package com.example.taurus.data.local.room.mapper

import com.example.taurus.data.local.room.entidad.AnimalEntity
import com.example.taurus.data.local.room.entidad.BajaAnimalEntity
import com.example.taurus.data.local.room.entidad.CompraEntity
import com.example.taurus.data.local.room.entidad.EstanciaEntity
import com.example.taurus.data.local.room.entidad.EventoAnimalEntity
import com.example.taurus.data.local.room.entidad.PesajeEntity
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.BajaAnimal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.MotivoBaja
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Sexo

// Seccion 4: ANIMALES Y TRAZABILIDAD.

fun CompraEntity.aDominio(): Compra = Compra(
    id = idCompra,
    idExplotacion = idExplotacion,
    idProveedor = idProveedor,
    fecha = fecha,
    modalidadPrecio = ModalidadPrecio.desde(modalidadPrecio),
    cantidadAnimales = cantidadAnimales,
    pesoTotal = pesoTotal,
    montoTotal = montoTotal,
    precioAcordadoKg = precioAcordadoKg,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Compra.aEntidad(): CompraEntity = CompraEntity(
    idCompra = id,
    idExplotacion = idExplotacion,
    idProveedor = idProveedor,
    fecha = fecha,
    modalidadPrecio = modalidadPrecio.texto(),
    cantidadAnimales = cantidadAnimales,
    pesoTotal = pesoTotal,
    montoTotal = montoTotal,
    precioAcordadoKg = precioAcordadoKg,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun AnimalEntity.aDominio(): Animal = Animal(
    id = idAnimal,
    idExplotacion = idExplotacion,
    codigoInterno = codigoInterno,
    arete = arete,
    marca = marca,
    apodo = apodo,
    chip = chip,
    idRaza = idRaza,
    idCompra = idCompra,
    idMadre = idMadre,
    idPadre = idPadre,
    sexo = exigir(Sexo.desde(sexo), "animal.sexo", sexo),
    fechaNacimiento = fechaNacimiento,
    edadEstimadaIngresoMeses = edadEstimadaIngresoMeses,
    origen = OrigenAnimal.desde(origen),
    fechaIngreso = fechaIngreso,
    pesoIngreso = pesoIngreso,
    precioCompra = precioCompra,
    estado = exigir(EstadoAnimal.desde(estado), "animal.estado", estado),
    fechaSalida = fechaSalida,
    motivoSalida = motivoSalida,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Animal.aEntidad(): AnimalEntity = AnimalEntity(
    idAnimal = id,
    idExplotacion = idExplotacion,
    codigoInterno = codigoInterno,
    arete = arete,
    marca = marca,
    apodo = apodo,
    chip = chip,
    idRaza = idRaza,
    idCompra = idCompra,
    idMadre = idMadre,
    idPadre = idPadre,
    sexo = sexo.valor,
    fechaNacimiento = fechaNacimiento,
    edadEstimadaIngresoMeses = edadEstimadaIngresoMeses,
    origen = origen.texto(),
    fechaIngreso = fechaIngreso,
    pesoIngreso = pesoIngreso,
    precioCompra = precioCompra,
    estado = estado.valor,
    fechaSalida = fechaSalida,
    motivoSalida = motivoSalida,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun EstanciaEntity.aDominio(): Estancia = Estancia(
    id = idEstancia,
    idAnimal = idAnimal,
    idPotrero = idPotrero,
    idPersonal = idPersonal,
    fechaEntrada = fechaEntrada,
    fechaSalida = fechaSalida,
    motivo = motivo,
    idMovimientoGrupo = idMovimientoGrupo,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Estancia.aEntidad(): EstanciaEntity = EstanciaEntity(
    idEstancia = id,
    idAnimal = idAnimal,
    idPotrero = idPotrero,
    idPersonal = idPersonal,
    fechaEntrada = fechaEntrada,
    fechaSalida = fechaSalida,
    motivo = motivo,
    idMovimientoGrupo = idMovimientoGrupo,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun PesajeEntity.aDominio(): Pesaje = Pesaje(
    id = idPesaje,
    idAnimal = idAnimal,
    idPersonal = idPersonal,
    fecha = fecha,
    pesoKg = pesoKg,
    metodo = MetodoPeso.desde(metodo),
    condicionCorporal = condicionCorporal,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Pesaje.aEntidad(): PesajeEntity = PesajeEntity(
    idPesaje = id,
    idAnimal = idAnimal,
    idPersonal = idPersonal,
    fecha = fecha,
    pesoKg = pesoKg,
    metodo = metodo.texto(),
    condicionCorporal = condicionCorporal,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun EventoAnimalEntity.aDominio(): EventoAnimal = EventoAnimal(
    id = idEvento,
    idAnimal = idAnimal,
    idTipoEvento = idTipoEvento,
    idPersonal = idPersonal,
    fecha = fecha,
    observaciones = observaciones,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun EventoAnimal.aEntidad(): EventoAnimalEntity = EventoAnimalEntity(
    idEvento = id,
    idAnimal = idAnimal,
    idTipoEvento = idTipoEvento,
    idPersonal = idPersonal,
    fecha = fecha,
    observaciones = observaciones,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun BajaAnimalEntity.aDominio(): BajaAnimal = BajaAnimal(
    id = idBaja,
    idAnimal = idAnimal,
    idPersonal = idPersonal,
    fecha = fecha,
    motivo = exigir(MotivoBaja.desde(motivo), "baja_animal.motivo", motivo),
    causaProbable = causaProbable,
    pesoEstimado = pesoEstimado,
    observaciones = observaciones,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun BajaAnimal.aEntidad(): BajaAnimalEntity = BajaAnimalEntity(
    idBaja = id,
    idAnimal = idAnimal,
    idPersonal = idPersonal,
    fecha = fecha,
    motivo = motivo.valor,
    causaProbable = causaProbable,
    pesoEstimado = pesoEstimado,
    observaciones = observaciones,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)
