package com.example.taurus.ui.feature.sanidad.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.taurus.core.common.Resultado
import com.example.taurus.di.AppContainer
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.EstadoTratamiento
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.model.ViaAplicacion
import com.example.taurus.domain.repository.AnimalRepository
import com.example.taurus.domain.repository.CatalogoRepository
import com.example.taurus.domain.usecase.inventario.InsumoConStock
import com.example.taurus.domain.usecase.inventario.ObtenerInsumosConStockUseCase
import com.example.taurus.domain.usecase.sanidad.RegistrarTratamientoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Un producto aplicado en el tratamiento. */
data class ProductoAplicado(
    val idInsumo: String? = null,
    val dosis: String = "",
    val cantidadUsada: String = "",
    val via: ViaAplicacion = ViaAplicacion.INTRAMUSCULAR
) {
    val completo: Boolean
        get() = idInsumo != null && cantidadUsada.replace(',', '.').toDoubleOrNull()?.let { it > 0 } == true
}

data class RegistroTratamientoUiState(
    val cargando: Boolean = true,
    val animales: List<Animal> = emptyList(),
    val enfermedades: List<Enfermedad> = emptyList(),
    val insumos: List<InsumoConStock> = emptyList(),
    val idAnimal: String? = null,
    val fecha: LocalDate = LocalDate.now(),
    val idEnfermedad: String? = null,
    val motivo: String = "",
    val sintomas: String = "",
    val productos: List<ProductoAplicado> = listOf(ProductoAplicado()),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String? = null
) {
    /** Solo los insumos de sanidad: no se cura con balanceado. */
    val insumosSanitarios: List<InsumoConStock> get() = insumos.filter { it.esSanidad }

    val animalSeleccionado: Animal? get() = animales.firstOrNull { it.id == idAnimal }

    fun insumoDe(id: String?): Insumo? = insumos.firstOrNull { it.insumo.id == id }?.insumo

    /**
     * Hasta cuando no se podra vender el animal.
     *
     * Manda el producto mas restrictivo, porque la carne no puede ir a faena
     * hasta que todos hayan salido del organismo. Se calcula aqui solo para
     * **avisarlo antes de guardar**: el valor que se persiste lo deriva
     * [RegistrarTratamientoUseCase], que es quien manda.
     */
    val finRetiroPrevisto: LocalDate?
        get() = productos
            .mapNotNull { insumoDe(it.idInsumo)?.diasRetiroCarne }
            .filter { it > 0 }
            .maxOrNull()
            ?.let { fecha.plusDays(it.toLong()) }

    val puedeGuardar: Boolean
        get() = !guardando && idAnimal != null && productos.any { it.completo }
}

/**
 * Registro de un tratamiento sanitario.
 *
 * La sanidad aqui es **reactiva**: se cura al animal el dia que se enferma, no
 * hay calendario. Una semana puede ser uno y la siguiente seis, y lo hacen
 * ellos mismos sin veterinario fijo. Por eso la pantalla pide un animal, un
 * motivo y los productos aplicados, y nada mas.
 *
 * Guardar descuenta los productos del inventario y fija la fecha de fin de
 * retiro en carne, que es el dato que protege la inocuidad: desde ese momento
 * la pantalla de venta no deja vender a ese animal.
 */
class RegistroTratamientoViewModel(
    private val registrarTratamiento: RegistrarTratamientoUseCase,
    animalRepository: AnimalRepository,
    catalogoRepository: CatalogoRepository,
    obtenerInsumos: ObtenerInsumosConStockUseCase
) : ViewModel() {

    private val seleccion = MutableStateFlow(Seleccion())
    private val productos = MutableStateFlow(listOf(ProductoAplicado()))
    private val proceso = MutableStateFlow(Proceso())

    private val catalogos = combine(
        animalRepository.observarAnimales(),
        catalogoRepository.observarEnfermedades(),
        obtenerInsumos()
    ) { animales, enfermedades, insumos ->
        // Solo se cura a un animal que sigue en el hato; el esquema rechaza lo
        // demas con fn_animal_debe_estar_activo.
        Triple(animales.filter { it.sigueEnFinca }, enfermedades, insumos)
    }

    val uiState: StateFlow<RegistroTratamientoUiState> =
        combine(catalogos, seleccion, productos, proceso) { catalogo, sel, prods, pro ->
            val (animales, enfermedades, insumos) = catalogo
            RegistroTratamientoUiState(
                cargando = false,
                animales = animales,
                enfermedades = enfermedades,
                insumos = insumos,
                idAnimal = sel.idAnimal,
                fecha = sel.fecha,
                idEnfermedad = sel.idEnfermedad,
                motivo = sel.motivo,
                sintomas = sel.sintomas,
                productos = prods,
                guardando = pro.guardando,
                guardado = pro.guardado,
                mensaje = pro.mensaje
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RegistroTratamientoUiState()
        )

    fun onAnimalSeleccionado(id: String) {
        seleccion.value = seleccion.value.copy(idAnimal = id)
    }

    fun onFechaCambiada(fecha: LocalDate) {
        seleccion.value = seleccion.value.copy(fecha = fecha)
    }

    fun onEnfermedadCambiada(id: String) {
        seleccion.value = seleccion.value.copy(idEnfermedad = id)
    }

    fun onMotivoCambiado(texto: String) {
        seleccion.value = seleccion.value.copy(motivo = texto)
    }

    fun onSintomasCambiados(texto: String) {
        seleccion.value = seleccion.value.copy(sintomas = texto)
    }

    fun onProductoCambiado(indice: Int, producto: ProductoAplicado) {
        productos.value = productos.value.toMutableList().also { it[indice] = producto }
    }

    fun onAgregarProducto() {
        productos.value = productos.value + ProductoAplicado()
    }

    fun onQuitarProducto(indice: Int) {
        // Siempre queda al menos una fila: sin producto no hay tratamiento.
        if (productos.value.size <= 1) return
        productos.value = productos.value.toMutableList().also { it.removeAt(indice) }
    }

    fun guardar() {
        val estado = uiState.value
        val idAnimal = estado.idAnimal ?: return
        if (!estado.puedeGuardar) return

        proceso.value = proceso.value.copy(guardando = true)
        viewModelScope.launch {
            val tratamiento = Tratamiento(
                idAnimal = idAnimal,
                idEnfermedad = estado.idEnfermedad,
                fecha = estado.fecha,
                motivo = estado.motivo.trim().takeIf { it.isNotBlank() },
                sintomas = estado.sintomas.trim().takeIf { it.isNotBlank() },
                estado = EstadoTratamiento.FINALIZADO
            )
            val detalles = estado.productos.filter { it.completo }.map { producto ->
                TratamientoDetalle(
                    idTratamiento = tratamiento.id,
                    idInsumo = producto.idInsumo!!,
                    dosis = producto.dosis.replace(',', '.').toDoubleOrNull(),
                    unidad = estado.insumoDe(producto.idInsumo)?.unidadMedida,
                    viaAplicacion = producto.via,
                    cantidadUsada = producto.cantidadUsada.replace(',', '.').toDoubleOrNull()
                )
            }

            proceso.value = when (val r = registrarTratamiento(tratamiento, detalles)) {
                is Resultado.Exito -> Proceso(
                    guardado = true,
                    mensaje = estado.finRetiroPrevisto?.let {
                        "Tratamiento guardado. No se puede vender hasta el $it"
                    } ?: "Tratamiento guardado"
                )

                is Resultado.Error -> Proceso(mensaje = r.mensaje)
            }
        }
    }

    fun consumirMensaje() {
        proceso.value = proceso.value.copy(mensaje = null)
    }

    private data class Seleccion(
        val idAnimal: String? = null,
        val fecha: LocalDate = LocalDate.now(),
        val idEnfermedad: String? = null,
        val motivo: String = "",
        val sintomas: String = ""
    )

    private data class Proceso(
        val guardando: Boolean = false,
        val guardado: Boolean = false,
        val mensaje: String? = null
    )

    companion object {
        fun fabrica(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RegistroTratamientoViewModel(
                    registrarTratamiento = container.registrarTratamiento,
                    animalRepository = container.animalRepository,
                    catalogoRepository = container.catalogoRepository,
                    obtenerInsumos = container.obtenerInsumosConStock
                )
            }
        }
    }
}
