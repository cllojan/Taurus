package com.example.taurus.domain.repository

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.BajaAnimal
import com.example.taurus.domain.model.CategoriaAnimal
import com.example.taurus.domain.model.CategoriaCosto
import com.example.taurus.domain.model.Cliente
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Costo
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.Explotacion
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.MovimientoInventario
import com.example.taurus.domain.model.Personal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Rol
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.TipoEvento
import com.example.taurus.domain.model.TipoFinca
import com.example.taurus.domain.model.TipoInsumo
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.model.Usuario
import com.example.taurus.domain.model.Venta
import com.example.taurus.domain.model.VentaAnimal
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/*
 * Contratos de persistencia que declara el dominio y cumple la capa de datos.
 *
 * Hay un repositorio por seccion de MODELO-RELACIONAL.md y no uno por relacion:
 * las 31 relaciones no son 31 agregados independientes, sino siete grupos que se
 * consultan y se escriben juntos (una venta con su detalle, un tratamiento con
 * sus insumos, un animal con sus estancias).
 *
 * Ninguna firma pide el id de la explotacion: los repositorios ya trabajan
 * acotados a la explotacion activa de la sesion.
 */

/** Seccion 1: explotacion, tipo_finca, finca, potrero. */
interface ExplotacionRepository {
    fun observarExplotaciones(): Flow<List<Explotacion>>
    fun observarExplotacionActiva(): Flow<Explotacion?>
    fun observarTiposFinca(): Flow<List<TipoFinca>>
    fun observarFincas(): Flow<List<Finca>>
    fun observarPotreros(): Flow<List<Potrero>>
    fun observarPotrerosDeFinca(idFinca: String): Flow<List<Potrero>>

    suspend fun guardarExplotacion(explotacion: Explotacion): String
    suspend fun guardarTipoFinca(tipoFinca: TipoFinca): String
    suspend fun guardarFinca(finca: Finca): String
    suspend fun guardarPotrero(potrero: Potrero): String
    suspend fun eliminarPotrero(id: String)
}

/** Seccion 1: personal, rol, usuario. */
interface PersonalRepository {
    fun observarPersonal(): Flow<List<Personal>>
    fun observarRoles(): Flow<List<Rol>>
    fun observarUsuarioDePersona(idPersonal: String): Flow<Usuario?>

    suspend fun guardarPersonal(personal: Personal): String
    suspend fun guardarRol(rol: Rol): String
    suspend fun guardarUsuario(usuario: Usuario): String
    suspend fun usuarioPorNombre(username: String): Usuario?
    suspend fun eliminarPersonal(id: String)
}

/** Seccion 2: los seis catalogos. */
interface CatalogoRepository {
    fun observarRazas(): Flow<List<Raza>>
    fun observarCategoriasAnimal(): Flow<List<CategoriaAnimal>>
    fun observarTiposEvento(): Flow<List<TipoEvento>>
    fun observarEnfermedades(): Flow<List<Enfermedad>>
    fun observarTiposInsumo(): Flow<List<TipoInsumo>>
    fun observarCategoriasCosto(): Flow<List<CategoriaCosto>>

    suspend fun guardarRaza(raza: Raza): String
    suspend fun guardarCategoriaAnimal(categoria: CategoriaAnimal): String
    suspend fun guardarTipoEvento(tipoEvento: TipoEvento): String
    suspend fun guardarEnfermedad(enfermedad: Enfermedad): String
    suspend fun guardarTipoInsumo(tipoInsumo: TipoInsumo): String
    suspend fun guardarCategoriaCosto(categoria: CategoriaCosto): String
}

/** Seccion 3: proveedor, cliente. */
interface TerceroRepository {
    fun observarProveedores(): Flow<List<Proveedor>>
    fun observarClientes(): Flow<List<Cliente>>

    suspend fun guardarProveedor(proveedor: Proveedor): String
    suspend fun guardarCliente(cliente: Cliente): String
    suspend fun eliminarProveedor(id: String)
    suspend fun eliminarCliente(id: String)
}

/** Seccion 4: compra, animal, estancia, evento_animal, baja_animal. */
interface AnimalRepository {
    fun observarAnimales(): Flow<List<Animal>>
    fun observarAnimal(id: String): Flow<Animal?>
    fun observarAnimalesDePotrero(idPotrero: String): Flow<List<Animal>>
    fun observarAnimalesDeCompra(idCompra: String): Flow<List<Animal>>
    fun observarCompra(id: String): Flow<Compra?>
    fun observarCompras(): Flow<List<Compra>>
    fun observarEstancias(): Flow<List<Estancia>>
    fun observarEstanciasDeAnimal(idAnimal: String): Flow<List<Estancia>>
    fun observarEventos(): Flow<List<EventoAnimal>>
    fun observarEventosDeAnimal(idAnimal: String): Flow<List<EventoAnimal>>
    fun observarBajas(): Flow<List<BajaAnimal>>

    suspend fun guardarAnimal(animal: Animal): String
    suspend fun eliminarAnimal(id: String)
    suspend fun guardarCompra(compra: Compra): String
    suspend fun guardarEstancia(estancia: Estancia): String
    suspend fun guardarEvento(evento: EventoAnimal): String
    suspend fun guardarBaja(baja: BajaAnimal): String

    /**
     * Guarda una compra con todos sus animales en una sola operacion.
     *
     * Es el alta de un lote: la cabecera, los N animales, sus estancias de
     * ingreso y sus pesajes de entrada. Va en una transaccion porque a medias
     * no sirve de nada -- una compra sin animales, o animales sin potrero --, y
     * porque al sincronizar el orden importa: `compra` antes que `animal`,
     * `animal` antes que `estancia`.
     *
     * Los pesajes y las estancias llegan ya armados y pueden venir vacios: un
     * lote se puede registrar sin pesar todavia.
     */
    suspend fun registrarCompraConAnimales(
        compra: Compra,
        animales: List<Animal>,
        estancias: List<Estancia>,
        pesajes: List<Pesaje>
    ): String

    /**
     * Reemplaza los datos de varios animales y recalcula la cabecera de su
     * compra.
     *
     * [estancias] permite corregir el potrero de entrada de algunos animales
     * del lote: cuando se compran viejos y jovenes juntos, los viejos pasan a
     * engorde y los jovenes a desarrollo, y la separacion se hace el mismo dia
     * de la compra. No es un traslado -- el animal nunca estuvo en el otro
     * potrero --, asi que se corrige la estancia de ingreso en vez de cerrarla
     * y abrir otra.
     */
    suspend fun actualizarAnimalesDeCompra(
        compra: Compra,
        animales: List<Animal>,
        pesajes: List<Pesaje>,
        estancias: List<Estancia> = emptyList()
    )

    /** Ultimo codigo interno emitido con ese prefijo en la explotacion activa. */
    suspend fun ultimoCodigoConPrefijo(prefijo: String): String?

    /** Estancia abierta del animal, es decir el potrero en que esta ahora. */
    suspend fun estanciaAbiertaDe(idAnimal: String): Estancia?

    suspend fun existeCodigoInterno(codigoInterno: String, excluyendoId: String? = null): Boolean
    suspend fun existeArete(arete: String, excluyendoId: String? = null): Boolean

    /** Id de la explotacion activa, para crear filas nuevas. */
    suspend fun idExplotacionActiva(): String
}

/** Seccion 4: pesaje. Separado porque es la relacion que mas se escribe. */
interface PesajeRepository {
    fun observarPesajes(): Flow<List<Pesaje>>
    fun observarPesajesDeAnimal(idAnimal: String): Flow<List<Pesaje>>

    suspend fun guardar(pesaje: Pesaje): String
    suspend fun eliminar(id: String)

    /** Pesaje ya registrado ese dia para ese animal, si existe. */
    suspend fun pesajeDelDia(idAnimal: String, fecha: LocalDate): Pesaje?
}

/** Seccion 5: tratamiento, tratamiento_detalle. */
interface SanidadRepository {
    fun observarTratamientos(): Flow<List<Tratamiento>>
    fun observarTratamientosDeAnimal(idAnimal: String): Flow<List<Tratamiento>>
    fun observarDetalles(): Flow<List<TratamientoDetalle>>
    fun observarDetallesDeTratamiento(idTratamiento: String): Flow<List<TratamientoDetalle>>
    fun observarAnimalesEnRetiro(hoy: LocalDate): Flow<List<String>>

    /**
     * Guarda la cabecera y su detalle en una sola operacion, y descuenta del
     * inventario los insumos aplicados.
     */
    suspend fun guardarTratamientoCompleto(
        tratamiento: Tratamiento,
        detalles: List<TratamientoDetalle>
    ): String

    suspend fun eliminarTratamiento(id: String)
}

/** Seccion 6: insumo, compra_insumo, detalle, movimiento_inventario, suministro. */
interface InventarioRepository {
    fun observarInsumos(): Flow<List<Insumo>>
    fun observarMovimientos(): Flow<List<MovimientoInventario>>
    fun observarMovimientosDeInsumo(idInsumo: String): Flow<List<MovimientoInventario>>
    fun observarStock(idInsumo: String): Flow<Double>
    fun observarComprasInsumo(): Flow<List<CompraInsumo>>
    fun observarDetallesCompraInsumo(): Flow<List<CompraInsumoDetalle>>
    fun observarSuministros(): Flow<List<Suministro>>
    fun observarSuministrosDePotrero(idPotrero: String): Flow<List<Suministro>>
    fun observarCostoSuministrosDesde(desde: LocalDate): Flow<Double>

    suspend fun guardarInsumo(insumo: Insumo): String

    /** Registra la compra con su detalle y genera los movimientos de entrada. */
    suspend fun registrarCompraInsumo(
        compra: CompraInsumo,
        detalles: List<CompraInsumoDetalle>
    ): String

    /** Registra el suministro y genera el movimiento de salida correspondiente. */
    suspend fun registrarSuministro(suministro: Suministro): String

    suspend fun eliminarSuministro(id: String)
}

/** Seccion 7: venta, venta_animal, costo. */
interface ComercialRepository {
    fun observarVentas(): Flow<List<Venta>>
    fun observarDetallesVenta(): Flow<List<VentaAnimal>>
    fun observarAnimalesDeVenta(idVenta: String): Flow<List<VentaAnimal>>
    fun observarCostos(): Flow<List<Costo>>
    fun observarCostoTotalDesde(desde: LocalDate): Flow<Double>

    /**
     * Guarda la venta con su detalle, marca los animales como vendidos y cierra
     * sus estancias abiertas.
     */
    suspend fun registrarVenta(venta: Venta, detalles: List<VentaAnimal>): String

    suspend fun guardarCosto(costo: Costo): String
    suspend fun eliminarVenta(id: String)
}
