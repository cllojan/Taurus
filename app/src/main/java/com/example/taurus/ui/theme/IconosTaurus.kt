package com.example.taurus.ui.theme

import androidx.annotation.DrawableRes
import com.example.taurus.R

/**
 * Los iconos del sistema de diseño: **Material Symbols Rounded**.
 *
 * No son los `Icons.Filled.*` de Compose. Esos son Material Icons, el juego
 * anterior: mismo dibujo con las esquinas en angulo recto. Puestos al lado de
 * tipografia geometrica y radios de 20dp cantan, y el sistema de diseño pide
 * Rounded por nombre.
 *
 * Van como vectores en `res/drawable`, bajados del juego oficial y convertidos
 * uno a uno, en vez de con `material-icons-extended`: esa dependencia trae mil
 * y pico de iconos para usar cuarenta, y ademas es del juego equivocado.
 *
 * Los de la barra inferior tienen dos versiones. **Relleno el destino activo,
 * contorno los demas**: es lo que permite saber donde se esta sin leer la
 * etiqueta, que es justamente lo que se hace con el telefono en una mano y una
 * jeringa en la otra.
 */
object IconosTaurus {

    // --- Barra inferior ---
    @DrawableRes val inicio = R.drawable.ic_home
    @DrawableRes val inicioActivo = R.drawable.ic_home_fill
    @DrawableRes val animales = R.drawable.ic_pets
    @DrawableRes val animalesActivo = R.drawable.ic_pets_fill
    @DrawableRes val potreros = R.drawable.ic_grass
    @DrawableRes val potrerosActivo = R.drawable.ic_grass_fill
    @DrawableRes val insumos = R.drawable.ic_inventory_2
    @DrawableRes val insumosActivo = R.drawable.ic_inventory_2_fill
    @DrawableRes val mas = R.drawable.ic_more_horiz

    // --- Operaciones del hato ---
    @DrawableRes val pesaje = R.drawable.ic_monitor_weight
    @DrawableRes val sanidad = R.drawable.ic_vaccines
    @DrawableRes val mover = R.drawable.ic_swap_horiz
    @DrawableRes val dinero = R.drawable.ic_payments
    @DrawableRes val alimentacion = R.drawable.ic_nutrition
    @DrawableRes val venta = R.drawable.ic_sell
    @DrawableRes val compra = R.drawable.ic_shopping_cart
    @DrawableRes val proveedor = R.drawable.ic_local_shipping
    @DrawableRes val cinta = R.drawable.ic_straighten
    @DrawableRes val ojo = R.drawable.ic_visibility

    // --- Estados ---
    @DrawableRes val espera = R.drawable.ic_schedule
    @DrawableRes val problema = R.drawable.ic_error
    @DrawableRes val conforme = R.drawable.ic_check_circle
    @DrawableRes val subir = R.drawable.ic_cloud_upload
    @DrawableRes val sincronizar = R.drawable.ic_sync
    @DrawableRes val sinConexion = R.drawable.ic_cloud_off
    @DrawableRes val alza = R.drawable.ic_trending_up

    // --- Navegacion y formularios ---
    @DrawableRes val volver = R.drawable.ic_arrow_back
    @DrawableRes val hacia = R.drawable.ic_arrow_forward
    @DrawableRes val avanzar = R.drawable.ic_chevron_right
    @DrawableRes val desplegar = R.drawable.ic_expand_more
    @DrawableRes val buscar = R.drawable.ic_search
    @DrawableRes val compartir = R.drawable.ic_share
    @DrawableRes val agregar = R.drawable.ic_add
    @DrawableRes val quitar = R.drawable.ic_remove
    @DrawableRes val cerrar = R.drawable.ic_close
    @DrawableRes val marca = R.drawable.ic_check
    @DrawableRes val borrar = R.drawable.ic_backspace
    @DrawableRes val editar = R.drawable.ic_edit
    @DrawableRes val eliminar = R.drawable.ic_delete
    @DrawableRes val fecha = R.drawable.ic_calendar_month
    @DrawableRes val rejilla = R.drawable.ic_grid_view
    @DrawableRes val ajustes = R.drawable.ic_settings
    @DrawableRes val gente = R.drawable.ic_groups
    @DrawableRes val lugar = R.drawable.ic_location_on
    @DrawableRes val foto = R.drawable.ic_photo_camera
    @DrawableRes val escanear = R.drawable.ic_qr_code_scanner
    @DrawableRes val entra = R.drawable.ic_south_east
    @DrawableRes val sale = R.drawable.ic_north_east
}
