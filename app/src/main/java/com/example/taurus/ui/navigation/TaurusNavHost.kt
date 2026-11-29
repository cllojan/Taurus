package com.example.taurus.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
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
import com.example.taurus.ui.feature.animales.lista.AnimalesScreen
import com.example.taurus.ui.feature.animales.lista.AnimalesViewModel
import com.example.taurus.ui.feature.compras.alta.NuevaCompraScreen
import com.example.taurus.ui.feature.compras.alta.NuevaCompraViewModel
import com.example.taurus.ui.feature.compras.captura.CapturaLoteScreen
import com.example.taurus.ui.feature.compras.captura.CapturaLoteViewModel
import com.example.taurus.ui.feature.dashboard.DashboardScreen
import com.example.taurus.ui.feature.dashboard.DashboardViewModel
import com.example.taurus.ui.feature.insumos.InsumosScreen
import com.example.taurus.ui.feature.insumos.InsumosViewModel
import com.example.taurus.ui.feature.insumos.alta.NuevoInsumoScreen
import com.example.taurus.ui.feature.insumos.alta.NuevoInsumoViewModel
import com.example.taurus.ui.feature.mas.MasScreen
import com.example.taurus.ui.feature.mas.OpcionMas
import com.example.taurus.ui.feature.potreros.PotrerosScreen
import com.example.taurus.ui.feature.potreros.PotrerosViewModel
import com.example.taurus.ui.feature.potreros.alta.NuevoPotreroScreen
import com.example.taurus.ui.feature.potreros.alta.NuevoPotreroViewModel
import com.example.taurus.ui.feature.pesajes.PesajesScreen
import com.example.taurus.ui.feature.pesajes.PesajesViewModel
import com.example.taurus.ui.feature.pesajes.registro.RegistroPesajeScreen
import com.example.taurus.ui.feature.pesajes.registro.RegistroPesajeViewModel
import com.example.taurus.ui.feature.sanidad.SanidadScreen
import com.example.taurus.ui.feature.sanidad.SanidadViewModel
import com.example.taurus.ui.feature.terceros.alta.NuevoProveedorScreen
import com.example.taurus.ui.feature.terceros.alta.NuevoProveedorViewModel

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
            DashboardScreen(uiState = uiState)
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

            DetalleAnimalScreen(uiState = uiState)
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
        titulo = "Nueva compra",
        descripcion = "Registrar un lote de animales comprado",
        icono = Icons.Default.ShoppingCart,
        ruta = Rutas.NUEVA_COMPRA
    ),
    OpcionMas(
        titulo = "Proveedores",
        descripcion = "A quien se le compran animales e insumos",
        icono = Icons.Default.Person,
        ruta = Rutas.NUEVO_PROVEEDOR
    ),
    OpcionMas(
        titulo = "Pesajes",
        descripcion = "Báscula, cinta y ganancia diaria",
        icono = Icons.Default.DateRange,
        ruta = Rutas.PESAJES
    ),
    OpcionMas(
        titulo = "Sanidad",
        descripcion = "Tratamientos y días de retiro",
        icono = Icons.Default.Favorite,
        ruta = Rutas.SANIDAD
    ),
    OpcionMas(
        titulo = "Alimentación",
        descripcion = "Entregas de alimento por potrero",
        icono = Icons.Default.ShoppingCart,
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
