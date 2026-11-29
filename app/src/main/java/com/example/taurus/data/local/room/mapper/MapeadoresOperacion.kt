package com.example.taurus.data.local.room.mapper

import com.example.taurus.data.local.room.entidad.CompraInsumoDetalleEntity
import com.example.taurus.data.local.room.entidad.CompraInsumoEntity
import com.example.taurus.data.local.room.entidad.CostoEntity
import com.example.taurus.data.local.room.entidad.InsumoEntity
import com.example.taurus.data.local.room.entidad.MovimientoInventarioEntity
import com.example.taurus.data.local.room.entidad.SuministroEntity
import com.example.taurus.data.local.room.entidad.TratamientoDetalleEntity
import com.example.taurus.data.local.room.entidad.TratamientoEntity
import com.example.taurus.data.local.room.entidad.VentaAnimalEntity
import com.example.taurus.data.local.room.entidad.VentaEntity
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.model.EstadoTratamiento
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.TipoMovimiento
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import com.example.taurus.domain.model.ViaAplicacion

// Secciones 5, 6 y 7: SANIDAD, INVENTARIO y COMERCIAL.

fun TratamientoEntity.aDominio(): Tratamiento = Tratamiento(
    id = idTratamiento,
    idAnimal = idAnimal,
    idEnfermedad = idEnfermedad,
    idPersonal = idPersonal,
    fecha = fecha,
    motivo = motivo,
    sintomas = sintomas,
    estado = exigir(EstadoTratamiento.desde(estado), "tratamiento.estado", estado),
    fechaFinRetiroCarne = fechaFinRetiroCarne,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Tratamiento.aEntidad(): TratamientoEntity = TratamientoEntity(
    idTratamiento = id,
    idAnimal = idAnimal,
    idEnfermedad = idEnfermedad,
    idPersonal = idPersonal,
    fecha = fecha,
    motivo = motivo,
    sintomas = sintomas,
    estado = estado.valor,
    fechaFinRetiroCarne = fechaFinRetiroCarne,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun TratamientoDetalleEntity.aDominio(): TratamientoDetalle = TratamientoDetalle(
    id = idTratamientoDetalle,
    idTratamiento = idTratamiento,
    idInsumo = idInsumo,
    dosis = dosis,
    unidad = unidad,
    viaAplicacion = ViaAplicacion.desde(viaAplicacion),
    cantidadUsada = cantidadUsada,
    auditoria = auditoria.aDominio()
)

fun TratamientoDetalle.aEntidad(): TratamientoDetalleEntity = TratamientoDetalleEntity(
    idTratamientoDetalle = id,
    idTratamiento = idTratamiento,
    idInsumo = idInsumo,
    dosis = dosis,
    unidad = unidad,
    viaAplicacion = viaAplicacion.texto(),
    cantidadUsada = cantidadUsada,
    auditoria = auditoria.aEntidad()
)

fun InsumoEntity.aDominio(): Insumo = Insumo(
    id = idInsumo,
    idExplotacion = idExplotacion,
    idTipoInsumo = idTipoInsumo,
    nombre = nombre,
    principioActivo = principioActivo,
    unidadMedida = unidadMedida,
    presentacion = presentacion,
    stockMinimo = stockMinimo,
    diasRetiroCarne = diasRetiroCarne,
    requiereReceta = requiereReceta,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Insumo.aEntidad(): InsumoEntity = InsumoEntity(
    idInsumo = id,
    idExplotacion = idExplotacion,
    idTipoInsumo = idTipoInsumo,
    nombre = nombre,
    principioActivo = principioActivo,
    unidadMedida = unidadMedida,
    presentacion = presentacion,
    stockMinimo = stockMinimo,
    diasRetiroCarne = diasRetiroCarne,
    requiereReceta = requiereReceta,
    activo = activo,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun CompraInsumoEntity.aDominio(): CompraInsumo = CompraInsumo(
    id = idCompraInsumo,
    idExplotacion = idExplotacion,
    idProveedor = idProveedor,
    fecha = fecha,
    montoTotal = montoTotal,
    numeroFactura = numeroFactura,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun CompraInsumo.aEntidad(): CompraInsumoEntity = CompraInsumoEntity(
    idCompraInsumo = id,
    idExplotacion = idExplotacion,
    idProveedor = idProveedor,
    fecha = fecha,
    montoTotal = montoTotal,
    numeroFactura = numeroFactura,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun CompraInsumoDetalleEntity.aDominio(): CompraInsumoDetalle = CompraInsumoDetalle(
    id = idCompraInsumoDetalle,
    idCompraInsumo = idCompraInsumo,
    idInsumo = idInsumo,
    cantidad = cantidad,
    costoUnitario = costoUnitario,
    loteFabricante = loteFabricante,
    fechaVencimiento = fechaVencimiento,
    subtotal = subtotal,
    auditoria = auditoria.aDominio()
)

fun CompraInsumoDetalle.aEntidad(): CompraInsumoDetalleEntity = CompraInsumoDetalleEntity(
    idCompraInsumoDetalle = id,
    idCompraInsumo = idCompraInsumo,
    idInsumo = idInsumo,
    cantidad = cantidad,
    costoUnitario = costoUnitario,
    loteFabricante = loteFabricante,
    fechaVencimiento = fechaVencimiento,
    subtotal = subtotal,
    auditoria = auditoria.aEntidad()
)

fun MovimientoInventarioEntity.aDominio(): MovimientoInventario = MovimientoInventario(
    id = idMovimiento,
    idInsumo = idInsumo,
    idExplotacion = idExplotacion,
    idFinca = idFinca,
    idPersonal = idPersonal,
    fecha = fecha,
    tipo = exigir(TipoMovimiento.desde(tipo), "movimiento_inventario.tipo", tipo),
    cantidad = cantidad,
    costoUnitario = costoUnitario,
    idCompraInsumoDetalle = idCompraInsumoDetalle,
    idTratamientoDetalle = idTratamientoDetalle,
    idSuministro = idSuministro,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun MovimientoInventario.aEntidad(): MovimientoInventarioEntity = MovimientoInventarioEntity(
    idMovimiento = id,
    idInsumo = idInsumo,
    idExplotacion = idExplotacion,
    idFinca = idFinca,
    idPersonal = idPersonal,
    fecha = fecha,
    tipo = tipo.valor,
    cantidad = cantidad,
    costoUnitario = costoUnitario,
    idCompraInsumoDetalle = idCompraInsumoDetalle,
    idTratamientoDetalle = idTratamientoDetalle,
    idSuministro = idSuministro,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun SuministroEntity.aDominio(): Suministro = Suministro(
    id = idSuministro,
    idPotrero = idPotrero,
    idInsumo = idInsumo,
    idPersonal = idPersonal,
    fecha = fecha,
    cantidad = cantidad,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Suministro.aEntidad(): SuministroEntity = SuministroEntity(
    idSuministro = id,
    idPotrero = idPotrero,
    idInsumo = idInsumo,
    idPersonal = idPersonal,
    fecha = fecha,
    cantidad = cantidad,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun VentaEntity.aDominio(): Venta = Venta(
    id = idVenta,
    idExplotacion = idExplotacion,
    idCliente = idCliente,
    fecha = fecha,
    modalidadPrecio = ModalidadPrecio.desde(modalidadPrecio),
    cantidadAnimales = cantidadAnimales,
    pesoTotal = pesoTotal,
    montoTotal = montoTotal,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Venta.aEntidad(): VentaEntity = VentaEntity(
    idVenta = id,
    idExplotacion = idExplotacion,
    idCliente = idCliente,
    fecha = fecha,
    modalidadPrecio = modalidadPrecio.texto(),
    cantidadAnimales = cantidadAnimales,
    pesoTotal = pesoTotal,
    montoTotal = montoTotal,
    observaciones = observaciones,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)

fun VentaAnimalEntity.aDominio(): VentaAnimal = VentaAnimal(
    id = idVentaAnimal,
    idVenta = idVenta,
    idAnimal = idAnimal,
    pesoVenta = pesoVenta,
    metodoPeso = MetodoPeso.desde(metodoPeso),
    precioKg = precioKg,
    subtotal = subtotal,
    auditoria = auditoria.aDominio()
)

fun VentaAnimal.aEntidad(): VentaAnimalEntity = VentaAnimalEntity(
    idVentaAnimal = id,
    idVenta = idVenta,
    idAnimal = idAnimal,
    pesoVenta = pesoVenta,
    metodoPeso = metodoPeso.texto(),
    precioKg = precioKg,
    subtotal = subtotal,
    auditoria = auditoria.aEntidad()
)

fun CostoEntity.aDominio(): Costo = Costo(
    id = idCosto,
    idExplotacion = idExplotacion,
    idFinca = idFinca,
    idCategoriaCosto = idCategoriaCosto,
    fecha = fecha,
    descripcion = descripcion,
    monto = monto,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aDominio()
)

fun Costo.aEntidad(): CostoEntity = CostoEntity(
    idCosto = id,
    idExplotacion = idExplotacion,
    idFinca = idFinca,
    idCategoriaCosto = idCategoriaCosto,
    fecha = fecha,
    descripcion = descripcion,
    monto = monto,
    anulado = anulado,
    creadoPor = creadoPor,
    auditoria = auditoria.aEntidad()
)
