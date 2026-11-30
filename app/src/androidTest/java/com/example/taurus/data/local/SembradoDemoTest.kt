package com.example.taurus.data.local

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.taurus.core.sesion.SesionActivaEnMemoria
import com.example.taurus.core.util.esIdValido
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.repository.AnimalRepositoryRoom
import com.example.taurus.data.repository.ExplotacionRepositoryRoom
import com.example.taurus.data.repository.InventarioRepositoryRoom
import com.example.taurus.data.repository.PesajeRepositoryRoom
import com.example.taurus.data.repository.SanidadRepositoryRoom
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.usecase.pesaje.CalcularMetricasAnimalUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Comprueba que las 31 relaciones funcionan de verdad sobre SQLite: que el
 * esquema se abre, que las claves ajenas del sembrado se satisfacen en orden y
 * que el stock de un insumo sale del saldo de `movimiento_inventario`.
 *
 * Es una prueba instrumentada porque Room necesita el SQLite de Android; se
 * ejecuta con `./gradlew :app:connectedDebugAndroidTest` y requiere un
 * dispositivo o emulador conectado.
 */
@RunWith(AndroidJUnit4::class)
class SembradoDemoTest {

    private lateinit var db: TaurusDatabase
    private lateinit var sembrado: SembradoDemo
    private lateinit var sesion: SesionActivaEnMemoria
    private lateinit var animales: AnimalRepositoryRoom
    private lateinit var pesajes: PesajeRepositoryRoom
    private lateinit var inventario: InventarioRepositoryRoom
    private lateinit var explotaciones: ExplotacionRepositoryRoom
    private lateinit var sanidad: SanidadRepositoryRoom

    private val hoy = LocalDate.of(2026, 11, 5)

    /**
     * Peso meta de la explotacion: una sola para todo el hato.
     *
     * Se lee de la base en vez de escribirla como constante en la prueba, para
     * que ademas quede comprobado que el sembrado la guardo. Si el peso meta
     * volviera a ser columna de `animal`, esta lectura fallaria.
     */
    private suspend fun metaDeLaExplotacion(): Double =
        explotaciones.observarExplotacionActiva().first()?.pesoMetaKg
            ?: error("el sembrado debe dejar el peso meta de la explotacion")

    @Before
    fun abrirBase() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = TaurusDatabase.enMemoria(context)
        sesion = SesionActivaEnMemoria()

        animales = AnimalRepositoryRoom(db, db.animalDao(), sesion)
        pesajes = PesajeRepositoryRoom(db.animalDao(), sesion)
        inventario = InventarioRepositoryRoom(db, db.inventarioDao(), sesion)
        explotaciones = ExplotacionRepositoryRoom(db.estructuraDao(), sesion)
        sanidad = SanidadRepositoryRoom(db, db.sanidadDao(), db.inventarioDao(), sesion)

        sembrado = SembradoDemo(db, sesion, inventario, sanidad)
    }

    @After
    fun cerrarBase() {
        db.close()
    }

    @Test
    fun siembra_la_explotacion_y_activa_la_sesion() = runTest {
        val idExplotacion = sembrado.preparar(hoy)

        // Con llaves UUID no hay "id sin asignar" que comprobar: lo que importa
        // es que sea un UUID bien formado, porque es el id con el que esta fila
        // viajara al servidor desde este dispositivo.
        assertTrue("el id debe ser un UUID valido", idExplotacion.esIdValido())
        assertEquals(idExplotacion, sesion.idExplotacion.value)

        val explotacion = explotaciones.observarExplotacionActiva().first()
        assertNotNull(explotacion)
        assertEquals("Hacienda Taurus", explotacion?.nombre)
    }

    @Test
    fun sembrar_dos_veces_no_duplica_la_explotacion() = runTest {
        val primero = sembrado.preparar(hoy)
        val segundo = sembrado.preparar(hoy)

        assertEquals(primero, segundo)
        assertEquals(1, explotaciones.observarExplotaciones().first().size)
    }

    @Test
    fun los_animales_quedan_ubicados_por_su_estancia_abierta() = runTest {
        sembrado.preparar(hoy)

        val lista = animales.observarAnimales().first()
        assertEquals(4, lista.size)
        assertTrue(lista.all { it.estado.estaEnFinca })

        val potreros = explotaciones.observarPotreros().first()
        assertEquals(3, potreros.size)

        // Dos animales en La Loma, dos en El Rio y el corral vacio.
        val laLoma = potreros.first { it.nombre == "La Loma" }
        val corral = potreros.first { it.nombre == "Corral de engorde" }
        assertEquals(2, animales.observarAnimalesDePotrero(laLoma.id).first().size)
        assertEquals(0, animales.observarAnimalesDePotrero(corral.id).first().size)

        lista.forEach { animal ->
            assertNotNull(
                "cada animal sembrado debe tener estancia abierta",
                animales.estanciaAbiertaDe(animal.id)
            )
        }
    }

    @Test
    fun el_stock_es_el_saldo_de_los_movimientos() = runTest {
        sembrado.preparar(hoy)

        val insumos = inventario.observarInsumos().first()
        val concentrado = insumos.first { it.nombre.startsWith("Concentrado") }
        val ivermectina = insumos.first { it.nombre.startsWith("Ivermectina") }

        // Concentrado: entran 2000 kg y salen 420 + 380 hacia los potreros.
        assertEquals(1_200.0, inventario.observarStock(concentrado.id).first(), 0.001)

        // Ivermectina: entran 1000 ml y salen 8 por el tratamiento.
        assertEquals(992.0, inventario.observarStock(ivermectina.id).first(), 0.001)
    }

    @Test
    fun el_tratamiento_deja_al_animal_en_periodo_de_retiro() = runTest {
        sembrado.preparar(hoy)

        val tratamientos = sanidad.observarTratamientos().first()
        assertEquals(1, tratamientos.size)

        val tratamiento = tratamientos.single()
        assertEquals(hoy.minusDays(30).plusDays(35), tratamiento.fechaFinRetiroCarne)
        assertTrue(tratamiento.enPeriodoDeRetiro(hoy))

        assertEquals(1, sanidad.observarAnimalesEnRetiro(hoy).first())
    }

    @Test
    fun las_metricas_de_engorde_salen_de_los_pesajes_guardados() = runTest {
        sembrado.preparar(hoy)

        val todos = animales.observarAnimales().first()
        val primero = todos.first { it.codigoInterno == "TA-001" }
        val suyos = pesajes.observarPesajesDeAnimal(primero.id).first()

        assertEquals(2, suyos.size)

        val metricas = CalcularMetricasAnimalUseCase()(
            primero,
            suyos,
            hoy,
            pesoMetaKg = metaDeLaExplotacion()
        )

        // Entro con 280 kg y el ultimo pesaje, 15 dias atras, dio 405.
        assertEquals(280.0, metricas.pesoBaseKg, 0.001)
        assertEquals(405.0, metricas.pesoActualKg, 0.001)
        assertEquals(125.0, metricas.gananciaTotalKg, 0.001)
        assertEquals(120L, metricas.diasEnFinca)
        // 125 kg en los 105 dias entre el ingreso y el ultimo pesaje.
        assertEquals(125.0 / 105.0, metricas.gdpKgDia, 0.001)
    }

    @Test
    fun un_animal_sin_codigo_repetido_se_detecta_antes_de_guardar() = runTest {
        sembrado.preparar(hoy)

        assertTrue(animales.existeCodigoInterno("TA-001"))
        assertTrue(animales.existeArete("0750001"))
        assertEquals(false, animales.existeCodigoInterno("TA-999"))

        // Excluyendo el propio animal, su codigo deja de estar "ocupado".
        val propio = animales.observarAnimales().first().first { it.codigoInterno == "TA-001" }
        assertEquals(false, animales.existeCodigoInterno("TA-001", excluyendoId = propio.id))
    }

    /**
     * "Listo para venta" es un dato DERIVADO del peso meta, no un estado que
     * alguien marque. Esta prueba fija ese contrato: el animal que supero su
     * meta sale marcado y, a la vez, sigue contando como inventario -- porque
     * todavia no ha salido del hato.
     */
    @Test
    fun listo_para_venta_se_deriva_del_peso_meta_y_sigue_siendo_inventario() = runTest {
        sembrado.preparar(hoy)

        val lista = animales.observarAnimales().first()
        val todosLosPesajes = pesajes.observarPesajes().first()
        val calcular = CalcularMetricasAnimalUseCase()

        val meta = metaDeLaExplotacion()

        val metricas = lista.map { calcular(it, todosLosPesajes, hoy, pesoMetaKg = meta) }
        val listo = metricas.first { it.listoParaVenta }

        assertEquals("TA-002", listo.animal.codigoInterno)
        // Alcanzo la meta, luego no le quedan dias por recorrer.
        assertTrue(listo.pesoActualKg >= meta)
        assertEquals(null, listo.diasParaMeta)
        // Y no por eso deja de estar en la finca.
        assertTrue(listo.animal.sigueEnFinca)
        assertEquals(EstadoAnimal.ACTIVO, listo.animal.estado)
    }

    /** El que todavia no llega a la meta trae la proyeccion de dias al ritmo actual. */
    @Test
    fun el_que_no_llega_a_la_meta_trae_los_dias_que_le_faltan() = runTest {
        sembrado.preparar(hoy)

        val lista = animales.observarAnimales().first()
        val todosLosPesajes = pesajes.observarPesajes().first()
        val calcular = CalcularMetricasAnimalUseCase()

        val meta = metaDeLaExplotacion()

        val enCeba = lista
            .map { calcular(it, todosLosPesajes, hoy, pesoMetaKg = meta) }
            .first { !it.listoParaVenta && it.gdpKgDia > 0.0 }

        assertTrue("debe faltarle peso", enCeba.pesoActualKg < meta)
        assertTrue("debe proyectar dias", (enCeba.diasParaMeta ?: 0L) > 0L)
    }
}
