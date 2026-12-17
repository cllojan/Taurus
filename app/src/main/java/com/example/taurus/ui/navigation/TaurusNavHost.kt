package com.example.taurus.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.taurus.di.LocalAppContainer
import com.example.taurus.ui.feature.alimentacion.AlimentacionScreen
import com.example.taurus.ui.feature.alimentacion.AlimentacionViewModel
import com.example.taurus.ui.feature.alimentacion.registro.NuevoSuministroScreen
import com.example.taurus.ui.feature.alimentacion.registro.NuevoSuministroViewModel
import com.example.taurus.ui.feature.animales.alta.NuevoAnimalScreen
import com.example.taurus.ui.feature.animales.alta.NuevoAnimalViewModel
import com.example.taurus.ui.feature.animales.detalle.DetalleAnimalScreen
import com.example.taurus.ui.feature.animales.detalle.DetalleAnimalViewModel
import com.example.taurus.ui.feature.animales.editar.EditarAnimalScreen
import com.example.taurus.ui.feature.animales.editar.EditarAnimalViewModel
import com.example.taurus.ui.components.AccesoBento
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.feature.animales.lista.AnimalesScreen
import com.example.taurus.ui.feature.animales.lista.AnimalesViewModel
import com.example.taurus.ui.feature.compras.alta.NuevaCompraScreen
import com.example.taurus.ui.feature.compras.alta.NuevaCompraViewModel
import com.example.taurus.ui.feature.compras.captura.CapturaLoteScreen
import com.example.taurus.ui.feature.compras.captura.CapturaLoteViewModel
import com.example.taurus.ui.feature.compras.lista.ComprasScreen
import com.example.taurus.ui.feature.compras.lista.ComprasViewModel
import com.example.taurus.ui.feature.bajas.RegistroBajaScreen
import com.example.taurus.ui.feature.bajas.RegistroBajaViewModel
import com.example.taurus.ui.feature.costos.CostosScreen
import com.example.taurus.ui.feature.costos.CostosViewModel
import com.example.taurus.ui.feature.dashboard.DashboardScreen
import com.example.taurus.ui.feature.eventos.RegistroEventoScreen
import com.example.taurus.ui.feature.eventos.RegistroEventoViewModel
import com.example.taurus.ui.feature.dashboard.DashboardViewModel
import com.example.taurus.ui.feature.insumos.InsumosScreen
import com.example.taurus.ui.feature.insumos.InsumosViewModel
import com.example.taurus.ui.feature.insumos.alta.NuevoInsumoScreen
import com.example.taurus.ui.feature.insumos.alta.NuevoInsumoViewModel
import com.example.taurus.ui.feature.insumos.compra.CompraInsumoScreen
import com.example.taurus.ui.feature.insumos.compra.CompraInsumoViewModel
import com.example.taurus.ui.feature.mas.MasScreen
import com.example.taurus.ui.feature.movimientos.MoverAnimalesScreen
import com.example.taurus.ui.feature.movimientos.MoverAnimalesViewModel
import com.example.taurus.ui.feature.mas.OpcionMas
import com.example.taurus.ui.feature.configuracion.ConfiguracionScreen
import com.example.taurus.ui.feature.configuracion.ConfiguracionViewModel
import com.example.taurus.ui.feature.potreros.PotrerosScreen
import com.example.taurus.ui.feature.potreros.PotrerosViewModel
import com.example.taurus.ui.feature.potreros.alta.NuevoPotreroScreen
import com.example.taurus.ui.feature.potreros.alta.NuevoPotreroViewModel
import com.example.taurus.ui.feature.pesajes.PesajesScreen
import com.example.taurus.ui.feature.pesajes.PesajesViewModel
import com.example.taurus.ui.feature.pesajes.registro.RegistroPesajeScreen
import com.example.taurus.ui.feature.pesajes.registro.RegistroPesajeViewModel
import com.example.taurus.ui.feature.rentabilidad.RentabilidadScreen
import com.example.taurus.ui.feature.rentabilidad.RentabilidadViewModel
import com.example.taurus.ui.feature.sanidad.SanidadScreen
import com.example.taurus.ui.feature.sanidad.SanidadViewModel
import com.example.taurus.ui.feature.sanidad.registro.RegistroTratamientoScreen
import com.example.taurus.ui.feature.sanidad.registro.RegistroTratamientoViewModel
import com.example.taurus.ui.feature.terceros.alta.NuevoProveedorScreen
import com.example.taurus.ui.feature.terceros.alta.NuevoClienteViewModel
import com.example.taurus.ui.feature.terceros.alta.NuevoProveedorViewModel
import com.example.taurus.ui.feature.ventas.NuevaVentaScreen
import com.example.taurus.ui.feature.ventas.NuevaVentaViewModel

/**
 * Grafo de navegacion. Aqui se crean los ViewModels con el AppContainer y se
 * conecta cada pantalla con su estado; las pantallas no conocen el contenedor.
 */
@Composable
fun TaurusNavHost(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current

    NavHost(
        navController = navController,
        startDestination = Rutas.HATO,
        modifier = modifier
    ) {
        composable(Rutas.HATO) {
            val viewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.fabrica(container)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Los seis accesos de la rejilla bento. Se arman aqui y no dentro
            // de la pantalla porque navegar es cosa del grafo: el tablero no
            // sabe que rutas existen, solo pinta lo que se le pasa.
            DashboardScreen(
                uiState = uiState,
                accesos = listOf(
                    AccesoBento("Animales", IconosTaurus.animales) {
                        navController.navigate(Rutas.ANIMALES)
                    },
                    AccesoBento("Pesaje", IconosTaurus.pesaje) {
                        navController.navigate(Rutas.REGISTRO_PESAJE)
                    },
                    AccesoBento("Mover", IconosTaurus.mover) {
                        navController.navigate(Rutas.MOVER_ANIMALES)
                    },
                    AccesoBento("Sanidad", IconosTaurus.sanidad) {
                        navController.navigate(Rutas.REGISTRO_TRATAMIENTO)
                    },
                    AccesoBento("Insumos", IconosTaurus.insumos) {
                        navController.navigate(Rutas.INSUMOS)
                    },
                    AccesoBento("Compra y venta", IconosTaurus.dinero) {
                        navController.navigate(Rutas.COMPRAS)
                    }
                ),
                onEnRetiro = { navController.navigate(Rutas.SANIDAD) },
                onInsumosBajoMinimo = { navController.navigate(Rutas.INSUMOS) }
            )
        }

        composable(Rutas.ANIMALES) {
            val viewModel: AnimalesViewModel = viewModel(
                factory = AnimalesViewModel.fabrica(container)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            AnimalesScreen(
                uiState = uiState,
                onBusquedaCambiada = viewModel::onBusquedaCambiada,
                onFiltroCambiado = viewModel::onFiltroCambiado,
                onAnimalSeleccionado = { navController.navigate(Rutas.detalleAnimal(it)) }
            )
        }

        composable(
            route = Rutas.DETALLE_ANIMAL,
            // La clave primaria de `animal` es un UUID, asi que el argumento
            // viaja como texto. No hay valor de respaldo que signifique "ningun
            // animal": si la ruta llega sin id, no hay ficha que abrir.
            arguments = listOf(navArgument(Rutas.ARG_ANIMAL_ID) { type = NavType.StringType })
        ) { entry ->
            val idAnimal = entry.arguments?.getString(Rutas.ARG_ANIMAL_ID).orEmpty()
            val viewModel: DetalleAnimalViewModel = viewModel(
                factory = DetalleAnimalViewModel.fabrica(container, idAnimal)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            DetalleAnimalScreen(
                uiState = uiState,
                onEditar = { navController.navigate(Rutas.editarAnimal(idAnimal)) }
            )
        }

        composable(
            route = Rutas.EDITAR_ANIMAL,
            arguments = listOf(navArgument(Rutas.ARG_ANIMAL_ID) { type = NavType.StringType })
        ) { entry ->
            val idAnimal = entry.arguments?.getString(Rutas.ARG_ANIMAL_ID).orEmpty()
            val viewModel: EditarAnimalViewModel =
                viewModel(factory = EditarAnimalViewModel.fabrica(container, idAnimal))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            EditarAnimalScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.POTREROS) {
            val viewModel: PotrerosViewModel =
                viewModel(factory = PotrerosViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            PotrerosScreen(uiState = uiState)
        }

        composable(Rutas.PESAJES) {
            val viewModel: PesajesViewModel = viewModel(factory = PesajesViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            PesajesScreen(uiState = uiState)
        }

        composable(Rutas.SANIDAD) {
            val viewModel: SanidadViewModel = viewModel(factory = SanidadViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            SanidadScreen(uiState = uiState)
        }

        composable(Rutas.INSUMOS) {
            val viewModel: InsumosViewModel = viewModel(factory = InsumosViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            InsumosScreen(
                uiState = uiState,
                onFamiliaCambiada = viewModel::onFamiliaCambiada
            )
        }

        composable(Rutas.MAS) {
            MasScreen(
                opciones = opcionesDeMas(),
                onOpcionSeleccionada = { ruta -> navController.navigate(ruta) }
            )
        }

        composable(Rutas.ALIMENTACION) {
            val viewModel: AlimentacionViewModel = viewModel(
                factory = AlimentacionViewModel.fabrica(container)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            AlimentacionScreen(uiState = uiState)
        }

        // --- Altas ---

        composable(Rutas.NUEVO_ANIMAL) {
            val viewModel: NuevoAnimalViewModel =
                viewModel(factory = NuevoAnimalViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevoAnimalScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.REGISTRO_PESAJE) {
            val viewModel: RegistroPesajeViewModel =
                viewModel(factory = RegistroPesajeViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            // No cierra al guardar: la jornada de bascula encadena animales.
            RegistroPesajeScreen(
                uiState = uiState,
                onAnimalSeleccionado = viewModel::onAnimalSeleccionado,
                onDigito = viewModel::onDigito,
                onBorrar = viewModel::onBorrar,
                onMetodoCambiado = viewModel::onMetodoCambiado,
                onFechaCambiada = viewModel::onFechaCambiada,
                onGuardar = viewModel::guardar
            )
        }

        composable(Rutas.NUEVO_POTRERO) {
            val viewModel: NuevoPotreroViewModel =
                viewModel(factory = NuevoPotreroViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevoPotreroScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.NUEVO_SUMINISTRO) {
            val viewModel: NuevoSuministroViewModel =
                viewModel(factory = NuevoSuministroViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevoSuministroScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.NUEVO_CLIENTE) {
            val viewModel: NuevoClienteViewModel =
                viewModel(factory = NuevoClienteViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            // Misma forma que el proveedor: en el esquema son tablas gemelas.
            NuevoProveedorScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() },
                tercero = "cliente",
                marcadorNombre = "Comerciante Pedro Zambrano",
                marcadorTipo = "comerciante, camal..."
            )
        }

        composable(Rutas.REGISTRO_BAJA) {
            val viewModel: RegistroBajaViewModel =
                viewModel(factory = RegistroBajaViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            RegistroBajaScreen(
                uiState = uiState,
                onAnimalSeleccionado = viewModel::onAnimalSeleccionado,
                onMotivoCambiado = viewModel::onMotivoCambiado,
                onCausaCambiada = viewModel::onCausaCambiada,
                onPesoCambiado = viewModel::onPesoCambiado,
                onObservacionesCambiadas = viewModel::onObservacionesCambiadas,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.REGISTRO_EVENTO) {
            val viewModel: RegistroEventoViewModel =
                viewModel(factory = RegistroEventoViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            RegistroEventoScreen(
                uiState = uiState,
                onAnimalSeleccionado = viewModel::onAnimalSeleccionado,
                onTipoCambiado = viewModel::onTipoCambiado,
                onObservacionesCambiadas = viewModel::onObservacionesCambiadas,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.COMPRA_INSUMO) {
            val viewModel: CompraInsumoViewModel =
                viewModel(factory = CompraInsumoViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            CompraInsumoScreen(
                uiState = uiState,
                onProveedorCambiado = viewModel::onProveedorCambiado,
                onFacturaCambiada = viewModel::onFacturaCambiada,
                onLineaCambiada = viewModel::onLineaCambiada,
                onAgregarLinea = viewModel::onAgregarLinea,
                onQuitarLinea = viewModel::onQuitarLinea,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.CONFIGURACION) {
            val viewModel: ConfiguracionViewModel =
                viewModel(factory = ConfiguracionViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            ConfiguracionScreen(
                uiState = uiState,
                onUnidadCambiada = viewModel::onUnidadCambiada,
                onTextoCambiado = viewModel::onTextoCambiado,
                onGuardarMeta = viewModel::guardarMeta
            )
        }

        composable(Rutas.RENTABILIDAD) {
            val viewModel: RentabilidadViewModel =
                viewModel(factory = RentabilidadViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            RentabilidadScreen(
                uiState = uiState,
                onVistaCambiada = viewModel::onVistaCambiada,
                onAnimalSeleccionado = { navController.navigate(Rutas.detalleAnimal(it)) }
            )
        }

        composable(Rutas.COSTOS) {
            val viewModel: CostosViewModel = viewModel(factory = CostosViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            CostosScreen(
                uiState = uiState,
                onCategoriaCambiada = viewModel::onCategoriaCambiada,
                onFincaCambiada = viewModel::onFincaCambiada,
                onMontoCambiado = viewModel::onMontoCambiado,
                onDescripcionCambiada = viewModel::onDescripcionCambiada,
                onGuardar = viewModel::guardar
            )
        }

        composable(Rutas.REGISTRO_TRATAMIENTO) {
            val viewModel: RegistroTratamientoViewModel =
                viewModel(factory = RegistroTratamientoViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            RegistroTratamientoScreen(
                uiState = uiState,
                onAnimalSeleccionado = viewModel::onAnimalSeleccionado,
                onEnfermedadCambiada = viewModel::onEnfermedadCambiada,
                onMotivoCambiado = viewModel::onMotivoCambiado,
                onSintomasCambiados = viewModel::onSintomasCambiados,
                onProductoCambiado = viewModel::onProductoCambiado,
                onAgregarProducto = viewModel::onAgregarProducto,
                onQuitarProducto = viewModel::onQuitarProducto,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.NUEVA_VENTA) {
            val viewModel: NuevaVentaViewModel =
                viewModel(factory = NuevaVentaViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevaVentaScreen(
                uiState = uiState,
                onClienteCambiado = viewModel::onClienteCambiado,
                onModalidadCambiada = viewModel::onModalidadCambiada,
                onPrecioKiloCambiado = viewModel::onPrecioKiloCambiado,
                onMontoLoteCambiado = viewModel::onMontoLoteCambiado,
                onMetodoPesoCambiado = viewModel::onMetodoPesoCambiado,
                onObservacionesCambiadas = viewModel::onObservacionesCambiadas,
                onMarcar = viewModel::onMarcar,
                onPesoCambiado = viewModel::onPesoCambiado,
                onPrecioAnimalCambiado = viewModel::onPrecioAnimalCambiado,
                onGuardar = viewModel::guardar,
                onNuevoCliente = { navController.navigate(Rutas.NUEVO_CLIENTE) },
                onGuardado = { navController.popBackStack() }
            )
        }

        composable(Rutas.MOVER_ANIMALES) {
            val viewModel: MoverAnimalesViewModel =
                viewModel(factory = MoverAnimalesViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            // No cierra al mover: una rotacion suele seguir con otro grupo.
            LaunchedEffect(uiState.movido) {
                if (uiState.movido) viewModel.consumirMovido()
            }

            MoverAnimalesScreen(
                uiState = uiState,
                onOrigenCambiado = viewModel::onOrigenCambiado,
                onDestinoCambiado = viewModel::onDestinoCambiado,
                onMarcar = viewModel::onMarcar,
                onMarcarTodos = viewModel::onMarcarTodos,
                onMover = viewModel::mover
            )
        }

        composable(Rutas.NUEVO_PROVEEDOR) {
            val viewModel: NuevoProveedorViewModel =
                viewModel(factory = NuevoProveedorViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevoProveedorScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }

        // --- Compra de animales por lote ---

        composable(Rutas.COMPRAS) {
            val viewModel: ComprasViewModel =
                viewModel(factory = ComprasViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            ComprasScreen(
                uiState = uiState,
                onCompraSeleccionada = { navController.navigate(Rutas.capturaLote(it)) },
                onNuevaCompra = { navController.navigate(Rutas.NUEVA_COMPRA) }
            )
        }

        composable(Rutas.NUEVA_COMPRA) {
            val viewModel: NuevaCompraViewModel =
                viewModel(factory = NuevaCompraViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevaCompraScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onCantidadCambiada = viewModel::onCantidadCambiada,
                onCrear = viewModel::crearFichas,
                onNuevoProveedor = { navController.navigate(Rutas.NUEVO_PROVEEDOR) },
                // Al crear las fichas se reemplaza el paso 1 en la pila: volver
                // atras desde la captura lleva a la lista, no a crear otro lote.
                onFichasCreadas = { idCompra ->
                    navController.navigate(Rutas.capturaLote(idCompra)) {
                        popUpTo(Rutas.NUEVA_COMPRA) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.CAPTURA_LOTE,
            arguments = listOf(navArgument(Rutas.ARG_COMPRA_ID) { type = NavType.StringType })
        ) { entry ->
            val idCompra = entry.arguments?.getString(Rutas.ARG_COMPRA_ID).orEmpty()
            val viewModel: CapturaLoteViewModel =
                viewModel(factory = CapturaLoteViewModel.fabrica(container, idCompra))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            // No cierra al guardar: guardar a medias es valido y se sigue
            // capturando. Se sale con la flecha de volver.
            LaunchedEffect(uiState.guardado) {
                if (uiState.guardado) viewModel.consumirGuardado()
            }

            CapturaLoteScreen(
                uiState = uiState,
                onColumnaCambiada = viewModel::onColumnaCambiada,
                onFilaSeleccionada = viewModel::onFilaSeleccionada,
                onDigito = viewModel::onDigito,
                onBorrar = viewModel::onBorrar,
                onSiguiente = viewModel::onSiguiente,
                onMismoValorParaTodos = viewModel::onMismoValorParaTodos,
                onPotreroElegido = viewModel::onPotreroElegido,
                onGuardar = viewModel::guardar
            )
        }

        composable(Rutas.NUEVO_INSUMO) {
            val viewModel: NuevoInsumoViewModel =
                viewModel(factory = NuevoInsumoViewModel.fabrica(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MostrarMensaje(uiState.mensaje, snackbarHostState) { viewModel.consumirMensaje() }

            NuevoInsumoScreen(
                uiState = uiState,
                onFormularioCambiado = viewModel::onFormularioCambiado,
                onGuardar = viewModel::guardar,
                onGuardado = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Destinos de uso ocasional que cuelgan de "Mas".
 *
 * Se declaran aqui, junto al grafo, para que agregar una seccion sea tocar un
 * solo archivo y no dos.
 */
private fun opcionesDeMas(): List<OpcionMas> = listOf(
    OpcionMas(
        titulo = "Comprar insumos",
        descripcion = "Reponer bodega y sumar al inventario",
        icono = IconosTaurus.insumos,
        ruta = Rutas.COMPRA_INSUMO
    ),
    OpcionMas(
        titulo = "Evento de manejo",
        descripcion = "Marcaje, revision, cambio de arete",
        icono = IconosTaurus.editar,
        ruta = Rutas.REGISTRO_EVENTO
    ),
    OpcionMas(
        titulo = "Dar de baja",
        descripcion = "Muerte, robo o descarte de un animal",
        icono = IconosTaurus.eliminar,
        ruta = Rutas.REGISTRO_BAJA
    ),
    OpcionMas(
        titulo = "Configuración",
        descripcion = "Peso meta y unidad de peso",
        icono = IconosTaurus.ajustes,
        ruta = Rutas.CONFIGURACION
    ),
    OpcionMas(
        titulo = "Costos y rentabilidad",
        descripcion = "Cuánto lleva puesto cada animal y qué dejó lo vendido",
        icono = IconosTaurus.alza,
        ruta = Rutas.RENTABILIDAD
    ),
    OpcionMas(
        titulo = "Gastos generales",
        descripcion = "Jornales, mantenimiento y transporte",
        icono = IconosTaurus.dinero,
        ruta = Rutas.COSTOS
    ),
    OpcionMas(
        titulo = "Nueva venta",
        descripcion = "Vender un grupo de animales a un cliente",
        icono = IconosTaurus.venta,
        ruta = Rutas.NUEVA_VENTA
    ),
    OpcionMas(
        titulo = "Clientes",
        descripcion = "A quien se le venden los animales",
        icono = IconosTaurus.gente,
        ruta = Rutas.NUEVO_CLIENTE
    ),
    OpcionMas(
        titulo = "Mover animales",
        descripcion = "Rotar un grupo completo de potrero",
        icono = IconosTaurus.mover,
        ruta = Rutas.MOVER_ANIMALES
    ),
    OpcionMas(
        titulo = "Compras",
        descripcion = "Lotes comprados y los que faltan capturar",
        icono = IconosTaurus.compra,
        ruta = Rutas.COMPRAS
    ),
    OpcionMas(
        titulo = "Proveedores",
        descripcion = "A quien se le compran animales e insumos",
        icono = IconosTaurus.proveedor,
        ruta = Rutas.NUEVO_PROVEEDOR
    ),
    OpcionMas(
        titulo = "Pesajes",
        descripcion = "Báscula, cinta y ganancia diaria",
        icono = IconosTaurus.pesaje,
        ruta = Rutas.PESAJES
    ),
    OpcionMas(
        titulo = "Sanidad",
        descripcion = "Tratamientos y días de retiro",
        icono = IconosTaurus.sanidad,
        ruta = Rutas.SANIDAD
    ),
    OpcionMas(
        titulo = "Alimentación",
        descripcion = "Entregas de alimento por potrero",
        icono = IconosTaurus.alimentacion,
        ruta = Rutas.ALIMENTACION
    )
)

/** Muestra un snackbar cuando el ViewModel publica un mensaje y lo consume. */
@Composable
private fun MostrarMensaje(
    mensaje: String?,
    snackbarHostState: SnackbarHostState,
    onConsumido: () -> Unit
) {
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            snackbarHostState.showSnackbar(mensaje)
            onConsumido()
        }
    }
}
