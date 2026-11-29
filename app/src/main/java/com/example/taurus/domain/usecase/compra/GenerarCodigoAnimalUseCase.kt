package com.example.taurus.domain.usecase.compra

import com.example.taurus.domain.repository.AnimalRepository
import java.time.LocalDate

/**
 * Emite los codigos internos de los animales nuevos.
 *
 * El codigo interno (`A-2026-0001`) es el identificador que ve el usuario, y
 * hasta ahora habia que teclearlo a mano. Para un lote de diez animales eso son
 * diez codigos inventados en el corral, con el telefono en una mano: la via mas
 * rapida a dos animales con el mismo codigo, o a que nadie registre la compra.
 *
 * El formato es `A-<año>-<secuencial de 4 cifras>`, con ceros delante para que
 * ordene igual como texto que como numero.
 *
 * ## El secuencial y la sincronizacion
 *
 * El secuencial se calcula del ultimo codigo que hay **en este dispositivo**.
 * Mientras cada lote lo registre una sola persona -- que es como se trabaja --
 * no hay colision. Si dos telefonos registran lotes distintos sin verse,
 * ambos pueden emitir `A-2026-0007` y el indice unico del servidor rechazara
 * el segundo al sincronizar.
 *
 * Se asume ese riesgo a cambio de un codigo que se puede leer en voz alta y
 * escribir en un arete. Cuando entre la sincronizacion, la solucion es un
 * prefijo por dispositivo (`A-2026-B3-0007`) y se cambia **solo aqui**: por eso
 * la emision de codigos es un caso de uso y no una linea suelta en un
 * ViewModel.
 */
class GenerarCodigoAnimalUseCase(
    private val animalRepository: AnimalRepository
) {
    /**
     * Devuelve [cantidad] codigos consecutivos, listos para asignar.
     *
     * Se piden todos de una vez y no uno por uno porque un lote se crea en un
     * solo gesto: asi el bloque de codigos es contiguo y el lote se reconoce de
     * un vistazo en la lista (`A-2026-0007` a `A-2026-0016`).
     */
    suspend operator fun invoke(cantidad: Int, fecha: LocalDate = LocalDate.now()): List<String> {
        require(cantidad > 0) { "La cantidad de codigos debe ser mayor a cero" }

        val prefijo = prefijoDe(fecha)
        val ultimo = animalRepository.ultimoCodigoConPrefijo(prefijo)
        val desde = (ultimo?.let { secuencialDe(it) } ?: 0) + 1

        return (desde until desde + cantidad).map { n ->
            prefijo + n.toString().padStart(ANCHO_SECUENCIAL, '0')
        }
    }

    /** Un solo codigo, para el alta individual. */
    suspend fun uno(fecha: LocalDate = LocalDate.now()): String = invoke(1, fecha).first()

    private fun prefijoDe(fecha: LocalDate) = "A-${fecha.year}-"

    /**
     * Numero al final del codigo. Si el codigo no termina en numero -- porque
     * alguien lo escribio a mano antes de que existiera este generador -- se
     * ignora en lugar de romper el alta.
     */
    private fun secuencialDe(codigo: String): Int =
        codigo.takeLastWhile { it.isDigit() }.toIntOrNull() ?: 0

    private companion object {
        const val ANCHO_SECUENCIAL = 4
    }
}
