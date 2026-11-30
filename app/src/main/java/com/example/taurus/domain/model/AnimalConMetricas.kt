package com.example.taurus.domain.model

import java.time.LocalDate
import kotlin.math.ceil

/**
 * [Animal] con las metricas de engorde derivadas de sus pesajes y con las
 * relaciones que la UI necesita ya resueltas ([raza], [potreroActual]).
 *
 * Es el equivalente en la capa de dominio de la vista `v_animal_estado`, que
 * es la que alimenta la pantalla principal. Existe por duplicado a proposito:
 * las vistas y los triggers viven en PostgreSQL, que **no corre en el
 * telefono**, asi que la app tiene que poder calcular lo mismo sin conexion.
 * Cuando se cambie el calculo hay que cambiarlo en los dos lados, y
 * `CalcularMetricasAnimalUseCaseTest` es lo que fija el contrato.
 *
 * Es un modelo de **lectura**: se construye a partir de varias relaciones y no
 * se persiste, por eso no lleva id ni auditoria.
 *
 * @param pesoBaseKg peso desde el que se mide la ganancia: el peso de ingreso
 *   del animal o, si no se registro, su primer pesaje.
 * @param gdpKgDia ganancia diaria de peso en kg/dia.
 * @param enPeriodoRetiro el animal recibio un tratamiento cuyo periodo de
 *   retiro en carne sigue vigente: no puede venderse.
 * @param pesoMetaKg meta de kilos de la explotacion, la misma para todos los
 *   animales. Llega como parametro y no se lee del animal porque no es un dato
 *   suyo: vive en [Explotacion].
 */
data class AnimalConMetricas(
    val animal: Animal,
    val raza: Raza? = null,
    val potreroActual: Potrero? = null,
    val pesoBaseKg: Double,
    val pesoActualKg: Double,
    val fechaUltimoPesaje: LocalDate?,
    val gananciaTotalKg: Double,
    val gdpKgDia: Double,
    val diasEnFinca: Long,
    val enPeriodoRetiro: Boolean = false,
    val pesoMetaKg: Double? = null
) {
    val tieneHistorial: Boolean get() = fechaUltimoPesaje != null

    val nombreRaza: String get() = raza?.nombre ?: "Sin raza"

    val nombrePotrero: String get() = potreroActual?.nombre ?: "Sin ubicar"

    /**
     * Alcanzo el peso meta y puede venderse.
     *
     * Es un dato **derivado**, no un estado que alguien marque: espeja la
     * columna `listo_para_venta` de `v_animal_estado`. El periodo de retiro
     * manda sobre el peso — un animal que llego a la meta pero esta curandose
     * no se puede vender, y es justo el caso en que un campo marcado a mano
     * mentiria.
     */
    val listoParaVenta: Boolean
        get() {
            val meta = pesoMetaKg ?: return false
            return animal.sigueEnFinca && pesoActualKg >= meta && !enPeriodoRetiro
        }

    /**
     * Dias estimados para alcanzar el peso meta al ritmo actual de engorde.
     *
     * Null cuando no hay meta, cuando ya la alcanzo, cuando todavia no hay
     * ganancia medible -- sin GDP no hay ritmo que proyectar, e inventar un
     * numero seria peor que no mostrarlo -- y cuando **el animal ya salio del
     * hato**: proyectar el engorde de un animal vendido o muerto no significa
     * nada. Un animal muerto llegaba a decir que le faltaban 577 dias.
     */
    val diasParaMeta: Long?
        get() {
            if (!animal.sigueEnFinca) return null
            val meta = pesoMetaKg ?: return null
            if (pesoActualKg >= meta || gdpKgDia <= 0.0) return null
            return ceil((meta - pesoActualKg) / gdpKgDia).toLong()
        }
}
