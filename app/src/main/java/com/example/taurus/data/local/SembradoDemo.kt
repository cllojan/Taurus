package com.example.taurus.data.local

import androidx.room.withTransaction
import com.example.taurus.core.sesion.SesionActiva
import com.example.taurus.data.local.room.TaurusDatabase
import com.example.taurus.data.local.room.mapper.aEntidad
import com.example.taurus.domain.model.Animal
import com.example.taurus.domain.model.AptitudRaza
import com.example.taurus.domain.model.Compra
import com.example.taurus.domain.model.CompraInsumo
import com.example.taurus.domain.model.CompraInsumoDetalle
import com.example.taurus.domain.model.Enfermedad
import com.example.taurus.domain.model.Estancia
import com.example.taurus.domain.model.EstadoAnimal
import com.example.taurus.domain.model.Explotacion
import com.example.taurus.domain.model.Finca
import com.example.taurus.domain.model.Insumo
import com.example.taurus.domain.model.MetodoPeso
import com.example.taurus.domain.model.ModalidadPrecio
import com.example.taurus.domain.model.OrigenAnimal
import com.example.taurus.domain.model.Personal
import com.example.taurus.domain.model.Pesaje
import com.example.taurus.domain.model.Potrero
import com.example.taurus.domain.model.Proveedor
import com.example.taurus.domain.model.Raza
import com.example.taurus.domain.model.Rol
import com.example.taurus.domain.model.Sexo
import com.example.taurus.domain.model.Suministro
import com.example.taurus.domain.model.TipoFinca
import com.example.taurus.domain.model.TipoInsumo
import com.example.taurus.domain.model.TipoPersonal
import com.example.taurus.domain.model.Tratamiento
import com.example.taurus.domain.model.TratamientoDetalle
import com.example.taurus.domain.model.ViaAplicacion
import com.example.taurus.domain.repository.InventarioRepository
import com.example.taurus.domain.repository.SanidadRepository
import java.time.LocalDate

/**
 * Siembra una explotacion de ejemplo la primera vez que se abre la app y activa
 * la sesion sobre ella.
 *
 * Con la persistencia real ya no es un juego de datos en memoria: se escribe en
 * SQLite una sola vez, cuando la tabla `explotacion` esta vacia, y a partir de
 * ahi la app arranca con lo que el usuario tenga guardado.
 *
 * Las compras de insumos, los tratamientos y los suministros se dan de alta por
 * sus repositorios y no por los DAO, para que generen sus movimientos de
 * inventario igual que lo haria la app: asi el stock de demostracion cuadra.
 *
 * No se usan los casos de uso de escritura: varios validan leyendo un Flow, y
 * una consulta de Room por Flow no corre en la conexion de la transaccion, asi
 * que no veria las filas que este sembrado acaba de insertar.
 */
class SembradoDemo(
    private val db: TaurusDatabase,
    private val sesion: SesionActiva,
    private val inventarioRepository: InventarioRepository,
    private val sanidadRepository: SanidadRepository
) {

    /**
     * Activa la explotacion existente o crea la de demostracion si no hay
     * ninguna. Devuelve el id de la explotacion activa.
     */
    suspend fun preparar(hoy: LocalDate = LocalDate.now()): String {
        val existente = db.estructuraDao().primeraExplotacion()
        if (existente != null) {
            sesion.activar(existente.idExplotacion)
            return existente.idExplotacion
        }

        // En una transaccion: un sembrado a medias dejaria una explotacion sin
        // sus datos y, al reiniciar, `primeraExplotacion` ya no seria nula, asi
        // que nunca se completaria.
        return db.withTransaction { sembrar(hoy) }
    }

    private suspend fun sembrar(hoy: LocalDate): String {
        val estructura = db.estructuraDao()
        val catalogo = db.catalogoDao()
        val animales = db.animalDao()

        // --- 1. Explotacion, personal y seguridad ---

        val idExplotacion = Explotacion(
            nombre = "Hacienda Taurus",
            propietario = "Carlos Campoverde",
            ruc = "0912345678001",
            ubicacion = "Balzar, Guayas"
        ).also { estructura.guardarExplotacion(it.aEntidad()) }.id

        // Se activa ya: los repositorios que se usan mas abajo (insumos,
        // tratamientos, suministros) leen de la sesion la explotacion en que
        // deben escribir sus movimientos de inventario.
        sesion.activar(idExplotacion)

        val idAdministrador = Personal(
            idExplotacion = idExplotacion,
            cedula = "0912345678",
            nombres = "Carlos",
            apellidos = "Campoverde",
            tipo = TipoPersonal.PROPIETARIO,
            telefono = "0991234567"
        ).also { estructura.guardarPersonal(it.aEntidad()) }.id

        val idVeterinario = Personal(
            idExplotacion = idExplotacion,
            cedula = "0923456789",
            nombres = "Lucia",
            apellidos = "Moran",
            tipo = TipoPersonal.VETERINARIO_EXTERNO,
            registroProfesional = "MV-4521",
            telefono = "0987654321"
        ).also { estructura.guardarPersonal(it.aEntidad()) }.id

        val idVaquero = Personal(
            idExplotacion = idExplotacion,
            cedula = "0934567890",
            nombres = "Jose",
            apellidos = "Ponce",
            tipo = TipoPersonal.TRABAJADOR
        ).also { estructura.guardarPersonal(it.aEntidad()) }.id

        val idRolAdmin = Rol(nombre = "ADMINISTRADOR", descripcion = "Acceso total").also { estructura.guardarRol(it.aEntidad()) }.id
        estructura.guardarRol(
            Rol(nombre = "OPERADOR", descripcion = "Registra pesajes y suministros").aEntidad()
        )
        estructura.guardarUsuario(
            com.example.taurus.domain.model.Usuario(
                idPersonal = idAdministrador,
                idRol = idRolAdmin,
                username = "admin",
                // Marcador: la autenticacion real debe guardar un hash de verdad.
                passwordHash = "pendiente-de-definir"
            ).aEntidad()
        )

        // --- 2. Estructura fisica ---

        val idTipoEngorde = TipoFinca(
            idExplotacion = idExplotacion,
            nombre = "Engorde",
            descripcion = "Finca dedicada a la ceba",
            creadoPor = idAdministrador
        ).also { estructura.guardarTipoFinca(it.aEntidad()) }.id

        val idFinca = Finca(
            idExplotacion = idExplotacion,
            idTipoFinca = idTipoEngorde,
            nombre = "La Esperanza",
            ubicacion = "Km 12 via Balzar",
            areaHa = 85.0,
            creadoPor = idAdministrador
        ).also { estructura.guardarFinca(it.aEntidad()) }.id

        val idLaLoma = Potrero(
            idFinca = idFinca,
            nombre = "La Loma",
            areaHa = 12.5,
            tipoPasto = "Brachiaria",
            capacidadAnimales = 40,
            creadoPor = idAdministrador
        ).also { estructura.guardarPotrero(it.aEntidad()) }.id

        val idElRio = Potrero(
            idFinca = idFinca,
            nombre = "El Rio",
            areaHa = 8.0,
            tipoPasto = "Estrella",
            capacidadAnimales = 25,
            creadoPor = idAdministrador
        ).also { estructura.guardarPotrero(it.aEntidad()) }.id

        estructura.guardarPotrero(
            Potrero(
                idFinca = idFinca,
                nombre = "Corral de engorde",
                areaHa = 1.5,
                capacidadAnimales = 60,
                creadoPor = idAdministrador
            ).aEntidad()
        )

        // --- 3. Catalogos y terceros ---

        val idBrahman = Raza(
            idExplotacion = idExplotacion,
            nombre = "Brahman",
            origen = "India",
            aptitud = AptitudRaza.CARNE,
            creadoPor = idAdministrador
        ).also { catalogo.guardarRaza(it.aEntidad()) }.id

        val idNelore = Raza(
            idExplotacion = idExplotacion,
            nombre = "Nelore",
            origen = "Brasil",
            aptitud = AptitudRaza.CARNE,
            creadoPor = idAdministrador
        ).also { catalogo.guardarRaza(it.aEntidad()) }.id

        val idAftosa = Enfermedad(nombre = "Fiebre aftosa", tipo = "Viral", esNotificable = true).also { catalogo.guardarEnfermedad(it.aEntidad()) }.id
        catalogo.guardarEnfermedad(
            Enfermedad(nombre = "Parasitosis gastrointestinal", tipo = "Parasitaria").aEntidad()
        )

        val idTipoMedicamento = TipoInsumo(nombre = "Medicamento", categoria = "Sanidad").also { catalogo.guardarTipoInsumo(it.aEntidad()) }.id
        val idTipoAlimento = TipoInsumo(nombre = "Alimento", categoria = "Nutricion").also { catalogo.guardarTipoInsumo(it.aEntidad()) }.id

        val idProveedor = Proveedor(
            idExplotacion = idExplotacion,
            nombre = "Agroinsumos del Litoral",
            ruc = "0991234567001",
            telefono = "042345678",
            creadoPor = idAdministrador
        ).also { catalogo.guardarProveedor(it.aEntidad()) }.id

        catalogo.guardarCliente(
            com.example.taurus.domain.model.Cliente(
                idExplotacion = idExplotacion,
                nombre = "Camal Municipal de Daule",
                ruc = "0968765432001",
                creadoPor = idAdministrador
            ).aEntidad()
        )

        // --- 4. Insumos ---

        val idIvermectina = inventarioRepository.guardarInsumo(
            Insumo(
                idExplotacion = idExplotacion,
                idTipoInsumo = idTipoMedicamento,
                nombre = "Ivermectina 1%",
                principioActivo = "Ivermectina",
                unidadMedida = "ml",
                presentacion = "Frasco 500 ml",
                stockMinimo = 200.0,
                diasRetiroCarne = 35,
                requiereReceta = true,
                creadoPor = idAdministrador
            )
        )

        val idConcentrado = inventarioRepository.guardarInsumo(
            Insumo(
                idExplotacion = idExplotacion,
                idTipoInsumo = idTipoAlimento,
                nombre = "Concentrado engorde 18%",
                unidadMedida = "kg",
                presentacion = "Saco 40 kg",
                stockMinimo = 500.0,
                creadoPor = idAdministrador
            )
        )

        val idSalMineral = inventarioRepository.guardarInsumo(
            Insumo(
                idExplotacion = idExplotacion,
                idTipoInsumo = idTipoAlimento,
                nombre = "Sal mineral 8%",
                unidadMedida = "kg",
                presentacion = "Saco 25 kg",
                stockMinimo = 100.0,
                creadoPor = idAdministrador
            )
        )

        // Compra de insumos: genera las entradas de inventario.
        //
        // La cabecera se construye antes de la llamada porque su id ya existe:
        // con llaves UUID el detalle puede apuntar a su compra sin esperar a
        // que la base asigne nada.
        val compraInsumos = CompraInsumo(
            idExplotacion = idExplotacion,
            idProveedor = idProveedor,
            fecha = hoy.minusDays(40),
            numeroFactura = "001-001-000012345",
            montoTotal = 1_930.0,
            creadoPor = idAdministrador
        )
        inventarioRepository.registrarCompraInsumo(
            compra = compraInsumos,
            detalles = listOf(
                CompraInsumoDetalle(
                    idCompraInsumo = compraInsumos.id,
                    idInsumo = idConcentrado,
                    cantidad = 2_000.0,
                    costoUnitario = 0.80,
                    subtotal = 1_600.0
                ),
                CompraInsumoDetalle(
                    idCompraInsumo = compraInsumos.id,
                    idInsumo = idSalMineral,
                    cantidad = 200.0,
                    costoUnitario = 1.50,
                    subtotal = 300.0
                ),
                CompraInsumoDetalle(
                    idCompraInsumo = compraInsumos.id,
                    idInsumo = idIvermectina,
                    cantidad = 1_000.0,
                    costoUnitario = 0.03,
                    loteFabricante = "LT-7781",
                    fechaVencimiento = hoy.plusMonths(18),
                    subtotal = 30.0
                )
            )
        )

        // --- 5. Compra de animales e inventario ganadero ---

        val idCompra = Compra(
            idExplotacion = idExplotacion,
            idProveedor = idProveedor,
            fecha = hoy.minusDays(120),
            modalidadPrecio = ModalidadPrecio.POR_KILO,
            cantidadAnimales = 4,
            pesoTotal = 1_150.0,
            montoTotal = 5_730.0,
            creadoPor = idAdministrador
        ).also { animales.guardarCompra(it.aEntidad()) }.id

        // El peso meta es lo que hace que un animal salga como "listo para
        // venta": no se marca, se deriva de compararlo con el peso actual. A
        // TA-002 se le pone una meta que su ultimo pesaje ya supera, para que
        // el tablero arranque con ese caso visible.
        val fichas = listOf(
            Ficha("TA-001", "0750001", null, idBrahman, Sexo.MACHO, 20, 120, 280.0, 1_400.0, 460.0),
            Ficha("TA-002", "0750002", null, idBrahman, Sexo.MACHO, 22, 120, 295.0, 1_480.0, 440.0),
            Ficha("TA-003", "0750003", "Moro", idNelore, Sexo.MACHO, 18, 60, 310.0, 1_550.0, 460.0),
            Ficha("TA-004", "0750004", null, idNelore, Sexo.HEMBRA, 17, 60, 265.0, 1_300.0, 420.0)
        )

        val idsAnimales = fichas.map { ficha ->
            Animal(
                idExplotacion = idExplotacion,
                codigoInterno = ficha.codigo,
                arete = ficha.arete,
                apodo = ficha.apodo,
                idRaza = ficha.idRaza,
                idCompra = idCompra,
                sexo = ficha.sexo,
                fechaNacimiento = hoy.minusMonths(ficha.edadMeses),
                origen = OrigenAnimal.COMPRADO,
                fechaIngreso = hoy.minusDays(ficha.diasEnFinca),
                pesoIngreso = ficha.pesoIngreso,
                precioCompra = ficha.precioCompra,
                pesoMetaKg = ficha.pesoMetaKg,
                estado = EstadoAnimal.ACTIVO,
                creadoPor = idAdministrador
            ).also { animales.guardarAnimal(it.aEntidad()) }.id
        }

        // Estancias: los dos primeros en La Loma, los otros dos en El Rio.
        idsAnimales.forEachIndexed { indice, idAnimal ->
            animales.guardarEstancia(
                Estancia(
                    idAnimal = idAnimal,
                    idPotrero = if (indice < 2) idLaLoma else idElRio,
                    idPersonal = idVaquero,
                    fechaEntrada = hoy.minusDays(fichas[indice].diasEnFinca),
                    motivo = "Ingreso a la finca",
                    creadoPor = idAdministrador
                ).aEntidad()
            )
        }

        // --- 6. Pesajes ---

        val basculadas = listOf(
            Triple(0, 60L, 352.0), Triple(0, 15L, 405.0),
            Triple(1, 60L, 374.0), Triple(1, 15L, 448.0),
            Triple(2, 30L, 352.0), Triple(2, 5L, 379.0),
            Triple(3, 30L, 298.0), Triple(3, 5L, 318.0)
        )

        basculadas.forEach { (indice, diasAtras, peso) ->
            animales.guardarPesaje(
                Pesaje(
                    idAnimal = idsAnimales[indice],
                    idPersonal = idVaquero,
                    fecha = hoy.minusDays(diasAtras),
                    pesoKg = peso,
                    metodo = MetodoPeso.BASCULA,
                    creadoPor = idVaquero
                ).aEntidad()
            )
        }

        // --- 7. Sanidad: descuenta ivermectina del inventario ---
        //
        // `fechaFinRetiroCarne` se fija aqui a mano con los 35 dias de retiro de
        // la ivermectina, que es lo que derivaria RegistrarTratamientoUseCase en
        // la app. Aplicado hace 30 dias, el animal sigue en retiro hoy: asi el
        // tablero arranca con ese caso visible y no con la metrica en cero.

        val fechaTratamiento = hoy.minusDays(30)
        val tratamientoInicial = Tratamiento(
            idAnimal = idsAnimales[0],
            idEnfermedad = idAftosa,
            idPersonal = idVeterinario,
            fecha = fechaTratamiento,
            motivo = "Desparasitacion preventiva",
            fechaFinRetiroCarne = fechaTratamiento.plusDays(35),
            creadoPor = idVeterinario
        )
        sanidadRepository.guardarTratamientoCompleto(
            tratamiento = tratamientoInicial,
            detalles = listOf(
                TratamientoDetalle(
                    idTratamiento = tratamientoInicial.id,
                    idInsumo = idIvermectina,
                    dosis = 1.0,
                    unidad = "ml / 50 kg",
                    viaAplicacion = ViaAplicacion.SUBCUTANEA,
                    cantidadUsada = 8.0
                )
            )
        )

        // --- 8. Alimentacion: salidas de almacen hacia los potreros ---

        val entregas = listOf(
            Entrega(idLaLoma, idConcentrado, 20L, 420.0),
            Entrega(idLaLoma, idSalMineral, 8L, 35.0),
            Entrega(idElRio, idConcentrado, 12L, 380.0),
            Entrega(idElRio, idSalMineral, 3L, 25.0)
        )

        entregas.forEach { entrega ->
            inventarioRepository.registrarSuministro(
                Suministro(
                    idPotrero = entrega.idPotrero,
                    idInsumo = entrega.idInsumo,
                    idPersonal = idVaquero,
                    fecha = hoy.minusDays(entrega.diasAtras),
                    cantidad = entrega.cantidad,
                    creadoPor = idVaquero
                )
            )
        }

        return idExplotacion
    }

    private data class Ficha(
        val codigo: String,
        val arete: String,
        val apodo: String?,
        val idRaza: String,
        val sexo: Sexo,
        val edadMeses: Long,
        val diasEnFinca: Long,
        val pesoIngreso: Double,
        val precioCompra: Double,
        val pesoMetaKg: Double
    )

    private data class Entrega(
        val idPotrero: String,
        val idInsumo: String,
        val diasAtras: Long,
        val cantidad: Double
    )
}
