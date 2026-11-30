package com.example.taurus.domain.usecase.compra

import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.BajaAnimal
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EventoAnimal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * [AnimalRepository] en memoria, para probar el dominio sin Room ni emulador.
 *
 * Imita dos comportamientos de la base real que importan para estas pruebas:
 *
 * - **Guardar es `UPSERT` por id**, asi que volver a guardar un animal lo
 *   reemplaza en vez de duplicarlo. Es lo que hace `@Upsert` en Room.
 * - **El pesaje tiene clave candidata `(id_animal, fecha)`**: corregir el peso
 *   de un animal el mismo dia sustituye la fila, no agrega otra. Sin esto una
 *   prueba de "guardar dos veces" pasaria aqui y fallaria en el dispositivo.
 */
class AnimalRepositoryFalso(
    private val idExplotacion: String = "explotacion-1"
) : AnimalRepository {

    private val animales = MutableStateFlow<List<Animal>>(emptyList())
    private val compras = MutableStateFlow<List<Compra>>(emptyList())
    private val estancias = MutableStateFlow<List<Estancia>>(emptyList())

    /** Pesajes escritos, para comprobar que el peso queda en el historial. */
    val pesajes = MutableStateFlow<List<Pesaje>>(emptyList())

    /** Cuantas veces se abrio una transaccion de alta de lote. */
    var altasDeLote: Int = 0
        private set

    fun animalesAhora(): List<Animal> = animales.value
    fun comprasAhora(): List<Compra> = compras.value
    fun estanciasAhora(): List<Estancia> = estancias.value

    fun sembrar(animales: List<Animal> = emptyList(), compras: List<Compra> = emptyList()) {
        this.animales.value = animales
        this.compras.value = compras
    }

    // --- lectura ---

    override fun observarAnimales(): Flow<List<Animal>> = animales

    override fun observarAnimal(id: String): Flow<Animal?> =
        animales.map { lista -> lista.firstOrNull { it.id == id } }

    override fun observarAnimalesDePotrero(idPotrero: String): Flow<List<Animal>> =
        animales.map { lista ->
            val deEsePotrero = estancias.value
                .filter { it.idPotrero == idPotrero && it.estaAbierta }
                .map { it.idAnimal }
            lista.filter { it.id in deEsePotrero }
        }

    override fun observarAnimalesDeCompra(idCompra: String): Flow<List<Animal>> =
        animales.map { lista -> lista.filter { it.idCompra == idCompra }.sortedBy { it.codigoInterno } }

    override fun observarCompra(id: String): Flow<Compra?> =
        compras.map { lista -> lista.firstOrNull { it.id == id } }

    override fun observarCompras(): Flow<List<Compra>> = compras

    override fun observarEstancias(): Flow<List<Estancia>> = estancias

    override fun observarEstanciasDeAnimal(idAnimal: String): Flow<List<Estancia>> =
        estancias.map { lista -> lista.filter { it.idAnimal == idAnimal } }

    override fun observarEventos(): Flow<List<EventoAnimal>> = MutableStateFlow(emptyList())

    override fun observarEventosDeAnimal(idAnimal: String): Flow<List<EventoAnimal>> =
        MutableStateFlow(emptyList())

    override fun observarBajas(): Flow<List<BajaAnimal>> = MutableStateFlow(emptyList())

    // --- escritura ---

    override suspend fun guardarAnimal(animal: Animal): String {
        animales.value = animales.value.upsert(animal) { it.id }
        return animal.id
    }

    override suspend fun eliminarAnimal(id: String) {
        animales.value = animales.value.filterNot { it.id == id }
    }

    override suspend fun guardarCompra(compra: Compra): String {
        compras.value = compras.value.upsert(compra) { it.id }
        return compra.id
    }

    override suspend fun guardarEstancia(estancia: Estancia): String {
        estancias.value = estancias.value.upsert(estancia) { it.id }
        return estancia.id
    }

    override suspend fun guardarEvento(evento: EventoAnimal): String = evento.id

    override suspend fun guardarBaja(baja: BajaAnimal): String = baja.id

    override suspend fun registrarCompraConAnimales(
        compra: Compra,
        animales: List<Animal>,
        estancias: List<Estancia>,
        pesajes: List<Pesaje>
    ): String {
        altasDeLote++
        guardarCompra(compra)
        animales.forEach { guardarAnimal(it) }
        estancias.forEach { guardarEstancia(it) }
        pesajes.forEach { guardarPesaje(it) }
        return compra.id
    }

    override suspend fun actualizarAnimalesDeCompra(
        compra: Compra,
        animales: List<Animal>,
        pesajes: List<Pesaje>,
        estancias: List<Estancia>
    ) {
        animales.forEach { guardarAnimal(it) }
        pesajes.forEach { guardarPesaje(it) }
        // Mismo id: se reescribe la estancia de ingreso, no se crea otra.
        estancias.forEach { guardarEstancia(it) }
        guardarCompra(compra)
    }

    override suspend fun ultimoCodigoConPrefijo(prefijo: String): String? =
        animales.value
            .map { it.codigoInterno }
            .filter { it.startsWith(prefijo) }
            .maxOrNull()

    override suspend fun estanciaAbiertaDe(idAnimal: String): Estancia? =
        estancias.value.firstOrNull { it.idAnimal == idAnimal && it.estaAbierta }

    override suspend fun existeCodigoInterno(codigoInterno: String, excluyendoId: String?): Boolean =
        animales.value.any { it.codigoInterno == codigoInterno && it.id != excluyendoId }

    override suspend fun existeArete(arete: String, excluyendoId: String?): Boolean =
        animales.value.any { it.arete == arete && it.id != excluyendoId }

    override suspend fun idExplotacionActiva(): String = idExplotacion

    /** `(id_animal, fecha)` es clave candidata: un pesaje por animal y dia. */
    private fun guardarPesaje(pesaje: Pesaje) {
        pesajes.value = pesajes.value
            .filterNot { it.idAnimal == pesaje.idAnimal && it.fecha == pesaje.fecha }
            .plus(pesaje)
    }
}

/** Reemplaza por clave si ya existe; agrega si no. Equivale a `@Upsert`. */
private fun <T, K> List<T>.upsert(fila: T, clave: (T) -> K): List<T> =
    filterNot { clave(it) == clave(fila) } + fila
