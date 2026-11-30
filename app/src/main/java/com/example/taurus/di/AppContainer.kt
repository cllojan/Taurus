package com.example.taurus.di

import android.content.Context
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.core.sesion.SesionActivaEnMemoria
import com.example.taurus.data.local.SembradoDemo
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.repository.AnimalRepositoryRoom
import com.example.taurus.data.repository.CatalogoRepositoryRoom
import com.example.taurus.data.repository.ComercialRepositoryRoom
import com.example.taurus.data.repository.ExplotacionRepositoryRoom
import com.example.taurus.data.repository.InventarioRepositoryRoom
import com.example.taurus.data.repository.PersonalRepositoryRoom
import com.example.taurus.data.repository.PesajeRepositoryRoom
import com.example.taurus.data.repository.SanidadRepositoryRoom
import com.example.taurus.data.repository.TerceroRepositoryRoom
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.repository.ComercialRepository
import com.example.taurus.domain.repository.ExplotacionRepository
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.PersonalRepository
import com.example.taurus.domain.repository.PesajeRepository
import com.example.taurus.domain.repository.SanidadRepository
import com.example.taurus.domain.repository.TerceroRepository
import com.example.taurus.domain.usecase.alimentacion.ObtenerSuministrosUseCase
import com.example.taurus.domain.usecase.alimentacion.RegistrarSuministroUseCase
import com.example.taurus.domain.usecase.animal.AltaAnimalUseCase
import com.example.taurus.domain.usecase.animal.EliminarAnimalUseCase
import com.example.taurus.domain.usecase.animal.GuardarAnimalUseCase
import com.example.taurus.domain.usecase.animal.MoverAnimalesUseCase
import com.example.taurus.domain.usecase.animal.RegistrarBajaUseCase
import com.example.taurus.domain.usecase.animal.RegistrarEventoUseCase
import com.example.taurus.domain.usecase.animal.ObtenerAnimalesConMetricasUseCase
import com.example.taurus.domain.usecase.animal.ObtenerDetalleAnimalUseCase
import com.example.taurus.domain.usecase.compra.CompletarCapturaLoteUseCase
import com.example.taurus.domain.usecase.compra.GenerarCodigoAnimalUseCase
import com.example.taurus.domain.usecase.compra.ObtenerCompraConAnimalesUseCase
import com.example.taurus.domain.usecase.compra.ObtenerComprasUseCase
import com.example.taurus.domain.usecase.compra.RegistrarCompraLoteUseCase
import com.example.taurus.domain.usecase.costo.CalcularCostoAnimalUseCase
import com.example.taurus.domain.usecase.costo.ObtenerConsumoInsumosUseCase
import com.example.taurus.domain.usecase.costo.ObtenerCostosAnimalUseCase
import com.example.taurus.domain.usecase.costo.ObtenerCostosUseCase
import com.example.taurus.domain.usecase.costo.ObtenerRentabilidadUseCase
import com.example.taurus.domain.usecase.costo.RegistrarCostoUseCase
import com.example.taurus.domain.usecase.dashboard.ObtenerResumenFincaUseCase
import com.example.taurus.domain.usecase.explotacion.GuardarPesoMetaUseCase
import com.example.taurus.domain.usecase.explotacion.GuardarUnidadPesoUseCase
import com.example.taurus.domain.usecase.explotacion.ObtenerUnidadPesoUseCase
import com.example.taurus.domain.usecase.tercero.GuardarClienteUseCase
import com.example.taurus.domain.usecase.tercero.GuardarProveedorUseCase
import com.example.taurus.domain.usecase.tercero.ObtenerTercerosUseCase
import com.example.taurus.domain.usecase.inventario.AltaInsumoUseCase
import com.example.taurus.domain.usecase.inventario.ObtenerInsumosConStockUseCase
import com.example.taurus.domain.usecase.inventario.RegistrarCompraInsumoUseCase
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import com.example.taurus.domain.usecase.pesaje.ObtenerPesajesUseCase
import com.example.taurus.domain.usecase.pesaje.ObtenerPesoActualUseCase
import com.example.taurus.domain.usecase.pesaje.RegistrarPesajeUseCase
import com.example.taurus.domain.usecase.potrero.GuardarPotreroUseCase
import com.example.taurus.domain.usecase.potrero.ObtenerPotrerosUseCase
import com.example.taurus.domain.usecase.potrero.ObtenerResumenPotrerosUseCase
import com.example.taurus.domain.usecase.sanidad.ObtenerTratamientosUseCase
import com.example.taurus.domain.usecase.sanidad.RegistrarTratamientoUseCase
import com.example.taurus.domain.usecase.venta.CalcularCuentaVentaUseCase
import com.example.taurus.domain.usecase.venta.RegistrarVentaUseCase

/**
 * Grafo de dependencias de la aplicacion.
 *
 * Se resuelve a mano a proposito: la UI solo depende de esta interfaz, asi que
 * migrar a Hilt es cambiar esta clase por modulos sin tocar ninguna pantalla.
 */
interface AppContainer {
    val sesion: SesionActiva
    val sembradoDemo: SembradoDemo

    // Un repositorio por seccion del modelo relacional.
    val explotacionRepository: ExplotacionRepository
    val personalRepository: PersonalRepository
    val catalogoRepository: CatalogoRepository
    val terceroRepository: TerceroRepository
    val animalRepository: AnimalRepository
    val pesajeRepository: PesajeRepository
    val sanidadRepository: SanidadRepository
    val inventarioRepository: InventarioRepository
    val comercialRepository: ComercialRepository

    val calcularMetricasAnimal: CalcularMetricasAnimalUseCase
    val obtenerResumenFinca: ObtenerResumenFincaUseCase
    val guardarPesoMeta: GuardarPesoMetaUseCase
    val guardarUnidadPeso: GuardarUnidadPesoUseCase
    val obtenerUnidadPeso: ObtenerUnidadPesoUseCase
    val obtenerAnimalesConMetricas: ObtenerAnimalesConMetricasUseCase
    val obtenerDetalleAnimal: ObtenerDetalleAnimalUseCase
    val guardarAnimal: GuardarAnimalUseCase
    val altaAnimal: AltaAnimalUseCase

    // Compra de animales por lote
    val generarCodigoAnimal: GenerarCodigoAnimalUseCase
    val registrarCompraLote: RegistrarCompraLoteUseCase
    val completarCapturaLote: CompletarCapturaLoteUseCase
    val obtenerCompraConAnimales: ObtenerCompraConAnimalesUseCase
    val obtenerCompras: ObtenerComprasUseCase

    // Terceros
    val obtenerTerceros: ObtenerTercerosUseCase
    val guardarProveedor: GuardarProveedorUseCase
    val guardarCliente: GuardarClienteUseCase
    val eliminarAnimal: EliminarAnimalUseCase
    val moverAnimales: MoverAnimalesUseCase
    val registrarBaja: RegistrarBajaUseCase
    val registrarEvento: RegistrarEventoUseCase

    // Gastos generales
    val registrarCosto: RegistrarCostoUseCase
    val obtenerCostos: ObtenerCostosUseCase

    // Costos por animal y rentabilidad
    val calcularCostoAnimal: CalcularCostoAnimalUseCase
    val obtenerCostosAnimal: ObtenerCostosAnimalUseCase
    val obtenerRentabilidad: ObtenerRentabilidadUseCase
    val obtenerConsumoInsumos: ObtenerConsumoInsumosUseCase
    val obtenerPotreros: ObtenerPotrerosUseCase
    val obtenerResumenPotreros: ObtenerResumenPotrerosUseCase
    val guardarPotrero: GuardarPotreroUseCase
    val obtenerPesajes: ObtenerPesajesUseCase
    val obtenerPesoActual: ObtenerPesoActualUseCase
    val registrarPesaje: RegistrarPesajeUseCase
    val obtenerTratamientos: ObtenerTratamientosUseCase
    val registrarTratamiento: RegistrarTratamientoUseCase
    val obtenerSuministros: ObtenerSuministrosUseCase
    val obtenerInsumosConStock: ObtenerInsumosConStockUseCase
    val altaInsumo: AltaInsumoUseCase
    val registrarCompraInsumo: RegistrarCompraInsumoUseCase
    val registrarSuministro: RegistrarSuministroUseCase
    val calcularCuentaVenta: CalcularCuentaVentaUseCase
    val registrarVenta: RegistrarVentaUseCase
}

/**
 * Implementacion por defecto sobre Room. Todo se crea de forma perezosa y vive
 * mientras viva el proceso, equivalente a un singleton de Hilt.
 */
class AppContainerPorDefecto(
    context: Context,
    private val db: TaurusDatabase = TaurusDatabase.obtener(context)
) : AppContainer {

    override val sesion: SesionActiva = SesionActivaEnMemoria()

    // --- Repositorios ---

    override val explotacionRepository: ExplotacionRepository by lazy {
        ExplotacionRepositoryRoom(db.estructuraDao(), sesion)
    }
    override val personalRepository: PersonalRepository by lazy {
        PersonalRepositoryRoom(db.estructuraDao(), sesion)
    }
    override val catalogoRepository: CatalogoRepository by lazy {
        CatalogoRepositoryRoom(db.catalogoDao(), sesion)
    }
    override val terceroRepository: TerceroRepository by lazy {
        TerceroRepositoryRoom(db.catalogoDao(), sesion)
    }
    override val animalRepository: AnimalRepository by lazy {
        AnimalRepositoryRoom(db, db.animalDao(), sesion)
    }
    override val pesajeRepository: PesajeRepository by lazy {
        PesajeRepositoryRoom(db.animalDao(), sesion)
    }
    override val sanidadRepository: SanidadRepository by lazy {
        SanidadRepositoryRoom(db, db.sanidadDao(), db.inventarioDao(), sesion)
    }
    override val inventarioRepository: InventarioRepository by lazy {
        InventarioRepositoryRoom(db, db.inventarioDao(), sesion)
    }
    override val comercialRepository: ComercialRepository by lazy {
        ComercialRepositoryRoom(db, db.comercialDao(), db.animalDao(), sesion)
    }

    override val sembradoDemo: SembradoDemo by lazy {
        SembradoDemo(db, sesion, inventarioRepository, sanidadRepository)
    }

    // --- Casos de uso ---

    override val calcularMetricasAnimal by lazy { CalcularMetricasAnimalUseCase() }
    override val guardarPesoMeta by lazy { GuardarPesoMetaUseCase(explotacionRepository) }
    override val guardarUnidadPeso by lazy {
        GuardarUnidadPesoUseCase(explotacionRepository)
    }
    override val obtenerUnidadPeso by lazy {
        ObtenerUnidadPesoUseCase(explotacionRepository)
    }

    override val obtenerResumenFinca by lazy {
        ObtenerResumenFincaUseCase(
            animalRepository = animalRepository,
            explotacionRepository = explotacionRepository,
            pesajeRepository = pesajeRepository,
            sanidadRepository = sanidadRepository,
            inventarioRepository = inventarioRepository,
            calcularMetricas = calcularMetricasAnimal
        )
    }

    override val obtenerAnimalesConMetricas by lazy {
        ObtenerAnimalesConMetricasUseCase(
            animalRepository = animalRepository,
            pesajeRepository = pesajeRepository,
            catalogoRepository = catalogoRepository,
            explotacionRepository = explotacionRepository,
            sanidadRepository = sanidadRepository,
            calcularMetricas = calcularMetricasAnimal
        )
    }

    override val obtenerDetalleAnimal by lazy {
        ObtenerDetalleAnimalUseCase(
            animalRepository = animalRepository,
            obtenerPotreros = obtenerPotreros,
            pesajeRepository = pesajeRepository,
            sanidadRepository = sanidadRepository,
            catalogoRepository = catalogoRepository,
            explotacionRepository = explotacionRepository,
            calcularMetricas = calcularMetricasAnimal
        )
    }

    override val guardarAnimal by lazy { GuardarAnimalUseCase(animalRepository) }
    override val altaAnimal by lazy {
        AltaAnimalUseCase(
            animalRepository = animalRepository,
            guardarAnimal = guardarAnimal,
            registrarPesaje = registrarPesaje,
            generarCodigo = generarCodigoAnimal
        )
    }

    // --- Compra de animales por lote ---

    override val generarCodigoAnimal by lazy { GenerarCodigoAnimalUseCase(animalRepository) }

    override val registrarCompraLote by lazy {
        RegistrarCompraLoteUseCase(animalRepository, generarCodigoAnimal)
    }
    override val completarCapturaLote by lazy { CompletarCapturaLoteUseCase(animalRepository) }
    override val obtenerCompraConAnimales by lazy {
        ObtenerCompraConAnimalesUseCase(animalRepository, terceroRepository, obtenerPotreros)
    }
    override val obtenerCompras by lazy {
        ObtenerComprasUseCase(animalRepository, terceroRepository)
    }

    // --- Terceros ---

    override val obtenerTerceros by lazy { ObtenerTercerosUseCase(terceroRepository) }
    override val guardarProveedor by lazy {
        GuardarProveedorUseCase(terceroRepository, animalRepository)
    }
    override val guardarCliente by lazy {
        GuardarClienteUseCase(terceroRepository, animalRepository)
    }
    override val eliminarAnimal by lazy { EliminarAnimalUseCase(animalRepository) }
    override val moverAnimales by lazy { MoverAnimalesUseCase(animalRepository) }
    override val registrarBaja by lazy { RegistrarBajaUseCase(animalRepository) }
    override val registrarEvento by lazy { RegistrarEventoUseCase(animalRepository) }

    // --- Gastos generales ---

    override val registrarCosto by lazy {
        RegistrarCostoUseCase(comercialRepository, animalRepository)
    }
    override val obtenerCostos by lazy {
        ObtenerCostosUseCase(comercialRepository, catalogoRepository, explotacionRepository)
    }

    // --- Costos por animal y rentabilidad ---

    override val calcularCostoAnimal by lazy { CalcularCostoAnimalUseCase() }

    override val obtenerCostosAnimal by lazy {
        ObtenerCostosAnimalUseCase(
            animalRepository = animalRepository,
            inventarioRepository = inventarioRepository,
            sanidadRepository = sanidadRepository,
            calcular = calcularCostoAnimal
        )
    }

    override val obtenerRentabilidad by lazy {
        ObtenerRentabilidadUseCase(
            animalRepository = animalRepository,
            comercialRepository = comercialRepository,
            pesajeRepository = pesajeRepository,
            obtenerCostosAnimal = obtenerCostosAnimal,
            obtenerPesoActual = obtenerPesoActual
        )
    }

    override val obtenerConsumoInsumos by lazy {
        ObtenerConsumoInsumosUseCase(inventarioRepository, explotacionRepository)
    }

    override val obtenerSuministros by lazy {
        ObtenerSuministrosUseCase(inventarioRepository, explotacionRepository)
    }

    override val obtenerInsumosConStock by lazy {
        ObtenerInsumosConStockUseCase(inventarioRepository, catalogoRepository)
    }
    override val altaInsumo by lazy { AltaInsumoUseCase(inventarioRepository, sesion) }
    override val registrarCompraInsumo by lazy {
        RegistrarCompraInsumoUseCase(inventarioRepository, animalRepository)
    }
    override val guardarPotrero by lazy { GuardarPotreroUseCase(explotacionRepository) }
    override val obtenerPotreros by lazy { ObtenerPotrerosUseCase(explotacionRepository) }

    override val obtenerResumenPotreros by lazy {
        ObtenerResumenPotrerosUseCase(
            explotacionRepository = explotacionRepository,
            animalRepository = animalRepository,
            pesajeRepository = pesajeRepository,
            obtenerSuministros = obtenerSuministros,
            calcularMetricas = calcularMetricasAnimal
        )
    }

    override val obtenerPesajes by lazy {
        ObtenerPesajesUseCase(pesajeRepository, animalRepository, personalRepository)
    }
    override val obtenerPesoActual by lazy { ObtenerPesoActualUseCase(pesajeRepository) }
    override val registrarPesaje by lazy { RegistrarPesajeUseCase(pesajeRepository) }

    override val obtenerTratamientos by lazy {
        ObtenerTratamientosUseCase(
            sanidadRepository = sanidadRepository,
            animalRepository = animalRepository,
            catalogoRepository = catalogoRepository,
            inventarioRepository = inventarioRepository
        )
    }
    override val registrarTratamiento by lazy {
        RegistrarTratamientoUseCase(sanidadRepository, inventarioRepository)
    }

    override val registrarSuministro by lazy { RegistrarSuministroUseCase(inventarioRepository) }
    override val calcularCuentaVenta by lazy { CalcularCuentaVentaUseCase() }
    override val registrarVenta by lazy {
        RegistrarVentaUseCase(comercialRepository, animalRepository, calcularCuentaVenta)
    }
}
