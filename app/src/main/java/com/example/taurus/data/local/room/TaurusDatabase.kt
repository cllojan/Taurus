package com.example.taurus.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.taurus.data.local.room.dao.AnimalDao
import com.example.taurus.data.local.room.dao.CatalogoDao
import com.example.taurus.data.local.room.dao.ComercialDao
import com.example.taurus.data.local.room.dao.EstructuraDao
import com.example.taurus.data.local.room.dao.InventarioDao
import com.example.taurus.data.local.room.dao.SanidadDao
import com.example.taurus.data.local.room.entidad.AnimalEntity
import com.example.taurus.data.local.room.entidad.BajaAnimalEntity
import com.example.taurus.data.local.room.entidad.CategoriaAnimalEntity
import com.example.taurus.data.local.room.entidad.CategoriaCostoEntity
import com.example.taurus.data.local.room.entidad.ClienteEntity
import com.example.taurus.data.local.room.entidad.CompraEntity
import com.example.taurus.data.local.room.entidad.CompraInsumoDetalleEntity
import com.example.taurus.data.local.room.entidad.CompraInsumoEntity
import com.example.taurus.data.local.room.entidad.CostoEntity
import com.example.taurus.data.local.room.entidad.EnfermedadEntity
import com.example.taurus.data.local.room.entidad.EstanciaEntity
import com.example.taurus.data.local.room.entidad.EventoAnimalEntity
import com.example.taurus.data.local.room.entidad.ExplotacionEntity
import com.example.taurus.data.local.room.entidad.FincaEntity
import com.example.taurus.data.local.room.entidad.InsumoEntity
import com.example.taurus.data.local.room.entidad.MovimientoInventarioEntity
import com.example.taurus.data.local.room.entidad.PersonalEntity
import com.example.taurus.data.local.room.entidad.PesajeEntity
import com.example.taurus.data.local.room.entidad.PotreroEntity
import com.example.taurus.data.local.room.entidad.ProveedorEntity
import com.example.taurus.data.local.room.entidad.RazaEntity
import com.example.taurus.data.local.room.entidad.RolEntity
import com.example.taurus.data.local.room.entidad.SuministroEntity
import com.example.taurus.data.local.room.entidad.TipoEventoEntity
import com.example.taurus.data.local.room.entidad.TipoFincaEntity
import com.example.taurus.data.local.room.entidad.TipoInsumoEntity
import com.example.taurus.data.local.room.entidad.TratamientoDetalleEntity
import com.example.taurus.data.local.room.entidad.TratamientoEntity
import com.example.taurus.data.local.room.entidad.UsuarioEntity
import com.example.taurus.data.local.room.entidad.VentaAnimalEntity
import com.example.taurus.data.local.room.entidad.VentaEntity

/**
 * Base de datos local: las 31 relaciones de MODELO-RELACIONAL.md sobre SQLite.
 *
 * El esquema se exporta a `app/schemas/` (configurado en `app/build.gradle.kts`)
 * para poder revisar en code review lo que cambia en cada version y escribir
 * pruebas de migracion.
 *
 * Room activa `PRAGMA foreign_keys = ON`, asi que las claves ajenas declaradas
 * en las entidades se verifican de verdad en tiempo de ejecucion.
 */
@Database(
    entities = [
        // 1. Estructura y seguridad
        ExplotacionEntity::class,
        TipoFincaEntity::class,
        FincaEntity::class,
        PotreroEntity::class,
        PersonalEntity::class,
        RolEntity::class,
        UsuarioEntity::class,
        // 2. Catalogos
        RazaEntity::class,
        CategoriaAnimalEntity::class,
        TipoEventoEntity::class,
        EnfermedadEntity::class,
        TipoInsumoEntity::class,
        CategoriaCostoEntity::class,
        // 3. Terceros
        ProveedorEntity::class,
        ClienteEntity::class,
        // 4. Animales y trazabilidad
        CompraEntity::class,
        AnimalEntity::class,
        EstanciaEntity::class,
        PesajeEntity::class,
        EventoAnimalEntity::class,
        BajaAnimalEntity::class,
        // 5. Sanidad
        TratamientoEntity::class,
        TratamientoDetalleEntity::class,
        // 6. Insumos, inventario y alimentacion
        InsumoEntity::class,
        CompraInsumoEntity::class,
        CompraInsumoDetalleEntity::class,
        MovimientoInventarioEntity::class,
        SuministroEntity::class,
        // 7. Comercial y costos
        VentaEntity::class,
        VentaAnimalEntity::class,
        CostoEntity::class
    ],
    version = 7,
    exportSchema = true
)
@TypeConverters(Conversores::class)
abstract class TaurusDatabase : RoomDatabase() {

    abstract fun estructuraDao(): EstructuraDao
    abstract fun catalogoDao(): CatalogoDao
    abstract fun animalDao(): AnimalDao
    abstract fun sanidadDao(): SanidadDao
    abstract fun inventarioDao(): InventarioDao
    abstract fun comercialDao(): ComercialDao

    companion object {
        private const val NOMBRE = "taurus.db"

        @Volatile
        private var instancia: TaurusDatabase? = null

        /** Instancia unica de la base de datos para todo el proceso. */
        fun obtener(context: Context): TaurusDatabase =
            instancia ?: synchronized(this) {
                instancia ?: construir(context).also { instancia = it }
            }

        private fun construir(context: Context): TaurusDatabase =
            Room.databaseBuilder(context.applicationContext, TaurusDatabase::class.java, NOMBRE)
                // Dos cambios sin migracion posible, ambos previos a cualquier
                // instalacion real:
                //
                //  v1 -> v2  Las llaves pasaron de INTEGER autoincremental a
                //            UUID en texto. Conservar los datos exigiria
                //            inventar un UUID por fila y reescribir las 78
                //            llaves ajenas que apuntan a ella.
                //  v2 -> v3  Los literales de los tipos enumerados pasaron al
                //            vocabulario de PostgreSQL ('activo' en vez de
                //            'EN_ENGORDE', 'M' en vez de 'MACHO'...), asi que
                //            las filas v2 guardan valores que el servidor
                //            rechaza. Ademas entro la columna peso_meta_kg.
                //
                //  v3 -> v4  Entro compra.precio_acordado_kg, donde vive el precio por
                //            kilo negociado con el proveedor. Antes no habia donde
                //            guardarlo y se perdia entre el paso 1 y el 2 de la
                //            compra.
                //
                //  v4 -> v5  Entro estancia.id_movimiento_grupo, la marca que
                //            dice que N animales se movieron de potrero de una
                //            vez. Sin ella no se podia saber que iban juntos ni
                //            deshacer el traslado completo.
                //
                // El descarte esta acotado A PROPOSITO a las versiones 1 a 4:
                // de la 5 en adelante cada cambio de esquema necesita su
                // migracion escrita, porque de ahi en adelante si hay datos
                // reales que perder.
                //
                //  v5 -> v6  El peso meta dejo de ser columna de `animal` y
                //            paso a ser una constante de `explotacion`: la
                //            meta es la misma para todos los animales. Lleva
                //            migracion escrita ([MIGRACION_5_6]), que hereda
                //            la meta mas frecuente para no perderla.
                //
                //  v6 -> v7  Entro explotacion.unidad_peso: la finca elige si
                //            dice los pesos en kilogramos o en arrobas. Los
                //            pesos se siguen guardando en kilogramos, asi que
                //            la migracion solo agrega la columna con 'kg' por
                //            defecto y ningun dato cambia de significado.
                .fallbackToDestructiveMigrationFrom(false, 1, 2, 3, 4)
                .addMigrations(MIGRACION_5_6, MIGRACION_6_7)
                .build()

        /** Base de datos en memoria, para pruebas. */
        fun enMemoria(context: Context): TaurusDatabase =
            Room.inMemoryDatabaseBuilder(context, TaurusDatabase::class.java)
                .build()
    }
}
