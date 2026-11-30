package com.example.taurus.ui.navigation

/**
 * Destinos de navegacion de la app, centralizados para evitar cadenas sueltas.
 */
object Rutas {
    const val HATO = "hato"
    const val ANIMALES = "animales"
    const val POTREROS = "potreros"
    const val INSUMOS = "insumos"
    const val MAS = "mas"

    // Secciones de uso ocasional, accesibles desde "Mas".
    const val PESAJES = "pesajes"
    const val SANIDAD = "sanidad"
    const val ALIMENTACION = "alimentacion"
    const val RENTABILIDAD = "rentabilidad"
    const val CONFIGURACION = "configuracion"

    // Altas. No cuelgan de la ruta de su seccion ("animales/nuevo" chocaria
    // con "animales/{animalId}", que espera un numero).
    const val NUEVO_ANIMAL = "nuevo-animal"
    const val REGISTRO_PESAJE = "registrar-pesaje"
    const val NUEVO_POTRERO = "nuevo-potrero"
    const val NUEVO_SUMINISTRO = "nuevo-suministro"
    const val NUEVO_INSUMO = "nuevo-insumo"
    const val NUEVO_PROVEEDOR = "nuevo-proveedor"
    const val NUEVO_CLIENTE = "nuevo-cliente"
    const val MOVER_ANIMALES = "mover-animales"
    const val NUEVA_VENTA = "nueva-venta"
    const val REGISTRO_TRATAMIENTO = "registrar-tratamiento"
    const val REGISTRO_BAJA = "registrar-baja"
    const val COSTOS = "costos"
    const val COMPRA_INSUMO = "compra-insumo"
    const val REGISTRO_EVENTO = "registrar-evento"

    // Compra de animales por lote: dos pasos. El primero pide los datos
    // comunes y crea las fichas; el segundo captura pesos y precios, y por eso
    // necesita saber de que compra habla.
    const val COMPRAS = "compras"
    const val NUEVA_COMPRA = "nueva-compra"
    const val ARG_COMPRA_ID = "compraId"
    const val CAPTURA_LOTE = "compras/{$ARG_COMPRA_ID}/captura"

    fun capturaLote(idCompra: String): String = "compras/$idCompra/captura"

    const val ARG_ANIMAL_ID = "animalId"
    const val DETALLE_ANIMAL = "animales/{$ARG_ANIMAL_ID}"

    const val EDITAR_ANIMAL = "animales/{$ARG_ANIMAL_ID}/editar"

    fun detalleAnimal(idAnimal: String): String = "animales/$idAnimal"
    fun editarAnimal(idAnimal: String): String = "animales/$idAnimal/editar"
}

/**
 * Secciones que aparecen en la barra inferior.
 *
 * Son cinco y no mas: la barra se pulsa con guante y con el telefono en una
 * mano, asi que cada destino necesita su propio ancho de pulgar. Lo que se usa
 * pocas veces al mes (pesajes, sanidad, alimentacion) vive dentro de "Mas".
 *
 * "Potreros" ocupa el lugar de los antiguos lotes: en el modelo relacional los
 * animales no se agrupan en un lote sino en el potrero donde tienen su estancia
 * abierta.
 */
enum class SeccionPrincipal(val ruta: String, val titulo: String) {
    HATO(Rutas.HATO, "Hato"),
    ANIMALES(Rutas.ANIMALES, "Animales"),
    POTREROS(Rutas.POTREROS, "Potreros"),
    INSUMOS(Rutas.INSUMOS, "Insumos"),
    MAS(Rutas.MAS, "Más")
}
