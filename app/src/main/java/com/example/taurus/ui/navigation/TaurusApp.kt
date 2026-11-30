package com.example.taurus.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taurus.di.LocalAppContainer
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.LocalUnidadPeso
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * Armazon de la app: barra superior, barra inferior y grafo de navegacion.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaurusApp(navController: NavHostController = rememberNavController()) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Mientras la explotacion activa no se resuelva, kilogramos.
    val explotacion by LocalAppContainer.current.explotacionRepository
        .observarExplotacionActiva()
        .collectAsStateWithLifecycle(initialValue = null)
    val unidadPeso = explotacion?.unidadPeso ?: UnidadPeso.KILOGRAMO

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val esSeccionPrincipal = SeccionPrincipal.entries.any { it.ruta == rutaActual }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tituloDe(rutaActual)) },
                navigationIcon = {
                    if (!esSeccionPrincipal && rutaActual != null) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            val alta = altaDe(rutaActual)
            if (alta != null) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(alta.ruta) },
                    containerColor = ColoresOperativos.ok,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(alta.texto) }
                )
            }
        },
        bottomBar = {
            if (esSeccionPrincipal) {
                BarraInferior(navController = navController, rutaActual = rutaActual)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        // La unidad de peso de la finca, provista una vez para toda la app.
        // Vive aqui, por encima del grafo, porque es ambiental: ninguna
        // pantalla decide nada con ella, solo escribe el numero con su unidad.
        CompositionLocalProvider(LocalUnidadPeso provides unidadPeso) {
            TaurusNavHost(
                navController = navController,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun BarraInferior(navController: NavHostController, rutaActual: String?) {
    val backStackEntry by navController.currentBackStackEntryAsState()

    NavigationBar {
        SeccionPrincipal.entries.forEach { seccion ->
            val seleccionada = backStackEntry?.destination?.hierarchy
                ?.any { it.route == seccion.ruta } == true || rutaActual == seccion.ruta

            NavigationBarItem(
                selected = seleccionada,
                onClick = {
                    navController.navigate(seccion.ruta) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(iconoDe(seccion), contentDescription = seccion.titulo) },
                label = { Text(seccion.titulo) }
            )
        }
    }
}

/** Alta que ofrece cada seccion desde su boton flotante. */
private data class AltaDisponible(val texto: String, val ruta: String)

private fun altaDe(ruta: String?): AltaDisponible? = when (ruta) {
    Rutas.HATO, Rutas.ANIMALES -> AltaDisponible("Nuevo animal", Rutas.NUEVO_ANIMAL)
    Rutas.POTREROS -> AltaDisponible("Nuevo potrero", Rutas.NUEVO_POTRERO)
    Rutas.INSUMOS -> AltaDisponible("Nuevo insumo", Rutas.NUEVO_INSUMO)
    Rutas.PESAJES -> AltaDisponible("Registrar pesaje", Rutas.REGISTRO_PESAJE)
    Rutas.ALIMENTACION -> AltaDisponible("Registrar entrega", Rutas.NUEVO_SUMINISTRO)
    Rutas.COMPRAS -> AltaDisponible("Nueva compra", Rutas.NUEVA_COMPRA)
    Rutas.SANIDAD -> AltaDisponible("Registrar tratamiento", Rutas.REGISTRO_TRATAMIENTO)
    else -> null
}

private fun iconoDe(seccion: SeccionPrincipal): ImageVector = when (seccion) {
    SeccionPrincipal.HATO -> Icons.Default.Home
    SeccionPrincipal.ANIMALES -> Icons.AutoMirrored.Filled.List
    SeccionPrincipal.POTREROS -> Icons.Default.Place
    SeccionPrincipal.INSUMOS -> Icons.Default.ShoppingCart
    SeccionPrincipal.MAS -> Icons.Default.Menu
}

private fun tituloDe(ruta: String?): String = when (ruta) {
    null -> "Taurus"
    Rutas.PESAJES -> "Pesajes"
    Rutas.SANIDAD -> "Sanidad"
    Rutas.ALIMENTACION -> "Alimentación"
    Rutas.DETALLE_ANIMAL -> "Ficha del animal"
    Rutas.EDITAR_ANIMAL -> "Editar ficha"
    Rutas.COMPRAS -> "Compras"
    Rutas.MOVER_ANIMALES -> "Mover animales"
    Rutas.NUEVA_VENTA -> "Nueva venta"
    Rutas.REGISTRO_TRATAMIENTO -> "Registrar tratamiento"
    Rutas.REGISTRO_BAJA -> "Dar de baja"
    Rutas.COSTOS -> "Gastos generales"
    Rutas.COMPRA_INSUMO -> "Comprar insumos"
    Rutas.REGISTRO_EVENTO -> "Evento de manejo"
    Rutas.NUEVO_CLIENTE -> "Nuevo cliente"
    Rutas.NUEVA_COMPRA -> "Nueva compra"
    Rutas.CAPTURA_LOTE -> "Pesos y precios del lote"
    Rutas.NUEVO_PROVEEDOR -> "Nuevo proveedor"
    else -> SeccionPrincipal.entries.firstOrNull { it.ruta == ruta }?.titulo ?: "Taurus"
}
