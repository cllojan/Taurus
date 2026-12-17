package com.example.taurus.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.taurus.di.LocalAppContainer
import com.example.taurus.domain.model.UnidadPeso
import com.example.taurus.ui.components.CabeceraSeccion
import com.example.taurus.ui.components.IconoTaurus
import com.example.taurus.ui.theme.ColoresOperativos
import com.example.taurus.ui.theme.Dimensiones
import com.example.taurus.ui.theme.FormaCapsula
import com.example.taurus.ui.theme.IconosTaurus
import com.example.taurus.ui.theme.LocalUnidadPeso
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Armazon de la app: cabecera verde, barra inferior y grafo de navegacion.
 *
 * ## Por que la cabecera no va en el `topBar` del `Scaffold`
 *
 * Porque el `Scaffold` de Material **dibuja la barra superior encima del
 * contenido**, para que una barra translucida deje ver lo que pasa por debajo.
 * Aqui hace falta justo lo contrario: la tarjeta montada tiene que taparle al
 * verde sus ultimos 60dp. Puesta en el `topBar`, el verde se dibujaria encima
 * de la tarjeta y el montaje no se veria.
 *
 * Asi que la cabecera vive dentro del contenido, como primer hijo de una
 * `Column`: se dibuja antes que el grafo de navegacion, y lo que el grafo
 * pinte queda por encima.
 */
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
    val cabecera = cabeceraDe(rutaActual)

    Scaffold(
        floatingActionButton = {
            val alta = altaDe(rutaActual)
            if (alta != null) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(alta.ruta) },
                    containerColor = ColoresOperativos.ok,
                    contentColor = ColoresOperativos.sobreOk,
                    shape = FormaCapsula,
                    icon = {
                        IconoTaurus(
                            icono = IconosTaurus.agregar,
                            contentDescription = null,
                            lado = 20.dp
                        )
                    },
                    text = { Text(alta.texto, style = MaterialTheme.typography.labelLarge) }
                )
            }
        },
        bottomBar = {
            if (esSeccionPrincipal) {
                BarraInferior(navController = navController, rutaActual = rutaActual)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ColoresOperativos.lienzo
    ) { padding ->
        // La unidad de peso de la finca, provista una vez para toda la app.
        // Vive aqui, por encima del grafo, porque es ambiental: ninguna
        // pantalla decide nada con ella, solo escribe el numero con su unidad.
        CompositionLocalProvider(LocalUnidadPeso provides unidadPeso) {
            Column(modifier = Modifier.padding(padding)) {
                CabeceraSeccion(
                    titulo = cabecera.titulo,
                    subtitulo = cabecera.subtitulo,
                    alto = cabecera.alto,
                    montaje = cabecera.montaje,
                    onVolver = if (!esSeccionPrincipal && rutaActual != null) {
                        { navController.navigateUp() }
                    } else {
                        null
                    }
                )
                TaurusNavHost(
                    navController = navController,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }
}

/**
 * Como abre cada pantalla: que dice la cabecera y cuanto verde se ve.
 *
 * @param montaje cuanto del verde queda tapado por lo primero que dibuja la
 *   pantalla. **Solo se pone distinto de cero si esa pantalla empieza con algo
 *   opaco** -- una `TarjetaMontada` o un buscador. Si no, por el hueco se ve el
 *   verde asomando donde no toca.
 */
private data class Cabecera(
    val titulo: String,
    val subtitulo: String? = null,
    val alto: Dp = Dimensiones.cabeceraBaja,
    val montaje: Dp = 0.dp
)

/** "Martes, 16 de diciembre", con la inicial en mayuscula. */
@Composable
private fun fechaDeHoy(): String {
    val hoy = LocalDate.now()
    val formato = remember {
        DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-EC"))
    }
    return hoy.format(formato).replaceFirstChar { it.uppercase() }
}

/**
 * El saludo del hato cambia con la hora: a las seis de la mañana, cuando se
 * sale al potrero, "buenos dias" es lo que se dice.
 */
@Composable
private fun saludo(): String = "Hola, " + when (java.time.LocalTime.now().hour) {
    in 0..11 -> "buenos días"
    in 12..18 -> "buenas tardes"
    else -> "buenas noches"
}

@Composable
private fun cabeceraDe(ruta: String?): Cabecera = when (ruta) {
    // El hato es la pantalla de inicio: saludo, fecha y la tarjeta del
    // resumen montada sobre el verde.
    Rutas.HATO -> Cabecera(
        titulo = saludo(),
        subtitulo = fechaDeHoy(),
        alto = Dimensiones.cabeceraAlta,
        montaje = Dimensiones.montaje
    )
    // La lista monta su buscador sobre el verde.
    Rutas.ANIMALES -> Cabecera(
        titulo = "Animales",
        montaje = Dimensiones.montajeCorto
    )
    Rutas.RENTABILIDAD -> Cabecera(
        titulo = "Dinero",
        alto = Dimensiones.cabeceraMedia,
        montaje = Dimensiones.montaje
    )
    else -> Cabecera(titulo = tituloDe(ruta))
}

/**
 * Barra inferior del sistema de diseño: pildora detras del icono activo,
 * icono relleno cuando lo esta y de contorno cuando no, etiqueta siempre
 * visible.
 *
 * No es la `NavigationBar` de Material. Esa dibuja la pildora en un tono de
 * `secondaryContainer` que aqui significa advertencia -- el destino activo
 * saldria en ambar, como si algo fuera mal -- y su alto fijo de 80dp no deja
 * sitio al icono de 24dp con etiqueta de 13sp debajo.
 *
 * Cinco destinos y no los cuatro del diseño: el diseño es de un modelo anterior
 * que no conocia los potreros, y los potreros son donde vive la estancia de
 * cada animal. Lo que se copia es la forma de la barra, no cuantas cosas lleva.
 */
@Composable
private fun BarraInferior(navController: NavHostController, rutaActual: String?) {
    val backStackEntry by navController.currentBackStackEntryAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColoresOperativos.lienzoAlto)
    ) {
        // Lo unico que separa la barra del contenido: una linea del tono del
        // contenedor. No es un borde decorativo, es el limite de una superficie
        // que flota sobre lo que se desplaza por debajo.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimensiones.borde)
                .background(ColoresOperativos.lienzoApoyo)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = Dimensiones.espacioSM,
                    vertical = Dimensiones.espacioSM
                )
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Dimensiones.espacioXS)
        ) {
            SeccionPrincipal.entries.forEach { seccion ->
                val seleccionada = backStackEntry?.destination?.hierarchy
                    ?.any { it.route == seccion.ruta } == true || rutaActual == seccion.ruta

                DestinoBarra(
                    seccion = seccion,
                    seleccionada = seleccionada,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navController.navigate(seccion.ruta) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DestinoBarra(
    seccion: SeccionPrincipal,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondoPildora by animateColorAsState(
        targetValue = if (seleccionada) {
            ColoresOperativos.okContenedor
        } else {
            Color.Transparent
        },
        label = "pildoraDestino"
    )
    val tinte = if (seleccionada) {
        ColoresOperativos.sobreOkContenedor
    } else {
        ColoresOperativos.tintaSuave
    }

    Column(
        modifier = modifier
            .heightIn(min = Dimensiones.filaControlAlto)
            .selectable(
                selected = seleccionada,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .clip(FormaCapsula)
                .background(fondoPildora),
            contentAlignment = Alignment.Center
        ) {
            IconoTaurus(
                icono = if (seleccionada) iconoActivoDe(seccion) else iconoDe(seccion),
                contentDescription = null,
                tinte = tinte
            )
        }
        Text(
            text = seccion.titulo,
            style = MaterialTheme.typography.labelSmall,
            color = if (seleccionada) ColoresOperativos.tinta else ColoresOperativos.tintaSuave,
            modifier = Modifier.padding(top = Dimensiones.espacioXS)
        )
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

private fun iconoDe(seccion: SeccionPrincipal): Int = when (seccion) {
    SeccionPrincipal.HATO -> IconosTaurus.inicio
    SeccionPrincipal.ANIMALES -> IconosTaurus.animales
    SeccionPrincipal.POTREROS -> IconosTaurus.potreros
    SeccionPrincipal.INSUMOS -> IconosTaurus.insumos
    SeccionPrincipal.MAS -> IconosTaurus.mas
}

private fun iconoActivoDe(seccion: SeccionPrincipal): Int = when (seccion) {
    SeccionPrincipal.HATO -> IconosTaurus.inicioActivo
    SeccionPrincipal.ANIMALES -> IconosTaurus.animalesActivo
    SeccionPrincipal.POTREROS -> IconosTaurus.potrerosActivo
    SeccionPrincipal.INSUMOS -> IconosTaurus.insumosActivo
    // "Mas" no tiene version rellena: son tres puntos, y rellenos son los
    // mismos tres puntos. La pildora de detras ya dice que esta activo.
    SeccionPrincipal.MAS -> IconosTaurus.mas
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
