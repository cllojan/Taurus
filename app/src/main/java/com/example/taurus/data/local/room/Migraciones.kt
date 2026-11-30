package com.example.taurus.data.local.room

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/*
 * Migraciones escritas a mano, de la version 5 en adelante.
 *
 * Hasta la v5 el esquema se descartaba y se volvia a crear, porque no habia
 * ninguna instalacion con datos reales. De la v5 en adelante si los hay: la app
 * ya se usa en el potrero, y lo que se registro ahi no se puede recuperar de
 * ninguna otra parte -- no hay papel del que volver a copiarlo.
 */

/**
 * v5 -> v6: el peso meta deja de ser de cada animal y pasa a ser UNA constante
 * de la explotacion.
 *
 * Era un error de modelado. Nadie decide que un toro llegue a 250 kg y otro a
 * 200: la meta es la misma para todos. Tenerla repetida en cada fila de
 * `animal` solo abria la puerta a que una quedara distinta por descuido, y
 * obligaba a teclearla en tres formularios.
 *
 * La migracion **no pierde lo ya capturado**: la meta nueva de la explotacion
 * se hereda de la que mas se repetia entre los animales. Si todos tenian 430,
 * la explotacion queda en 430 y nadie tiene que volver a escribirla.
 */
val MIGRACION_5_6 = object : Migration(5, 6) {

    override fun migrate(db: SupportSQLiteDatabase) {
        // 1. La columna nueva, en explotacion.
        db.execSQL("ALTER TABLE `explotacion` ADD COLUMN `peso_meta_kg` REAL")

        // 2. Se hereda la meta que mas animales tenian. El desempate por valor
        //    descendente es arbitrario pero estable: si hay empate entre dos
        //    metas igual de frecuentes, se queda la mas alta, que es la que deja
        //    menos animales marcados como "listos para venta" por accidente.
        db.execSQL(
            """
            UPDATE `explotacion` SET `peso_meta_kg` = (
                SELECT `peso_meta_kg` FROM `animal`
                 WHERE `peso_meta_kg` IS NOT NULL
                   AND `animal`.`id_explotacion` = `explotacion`.`id_explotacion`
                 GROUP BY `peso_meta_kg`
                 ORDER BY COUNT(*) DESC, `peso_meta_kg` DESC
                 LIMIT 1
            )
            """.trimIndent()
        )

        // 3. Y sale de animal.
        //
        //    `ALTER TABLE ... DROP COLUMN` existe desde SQLite 3.35, pero
        //    minSdk es 24 y ahi la version empaquetada es anterior. Asi que se
        //    recrea la tabla, que es el camino que funciona en todas: tabla
        //    nueva, copia de las columnas que quedan, se borra la vieja y se
        //    renombra.
        //
        //    El DDL es exactamente el que Room exporto para la v6
        //    (app/schemas/.../6.json). Si no coincide al caracter, Room lo
        //    detecta al abrir y falla con una diferencia de esquema -- que es
        //    justo lo que uno quiere que pase, en vez de descubrirlo despues.
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `animal_nueva` (" +
                "`id_animal` TEXT NOT NULL, `id_explotacion` TEXT NOT NULL, " +
                "`codigo_interno` TEXT NOT NULL, `arete` TEXT, `marca` TEXT, " +
                "`apodo` TEXT, `chip` TEXT, `id_raza` TEXT, `id_compra` TEXT, " +
                "`id_madre` TEXT, `id_padre` TEXT, `sexo` TEXT NOT NULL, " +
                "`fecha_nacimiento` INTEGER, `edad_estimada_ingreso_meses` INTEGER, " +
                "`origen` TEXT, `fecha_ingreso` INTEGER NOT NULL, " +
                "`peso_ingreso` REAL, `precio_compra` REAL, `estado` TEXT NOT NULL, " +
                "`fecha_salida` INTEGER, `motivo_salida` TEXT, `creado_por` TEXT, " +
                "`creado_en` INTEGER NOT NULL, `actualizado_en` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id_animal`), " +
                "FOREIGN KEY(`id_explotacion`) REFERENCES `explotacion`(`id_explotacion`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT , " +
                "FOREIGN KEY(`id_raza`) REFERENCES `raza`(`id_raza`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT , " +
                "FOREIGN KEY(`id_compra`) REFERENCES `compra`(`id_compra`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT , " +
                "FOREIGN KEY(`id_madre`) REFERENCES `animal`(`id_animal`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL , " +
                "FOREIGN KEY(`id_padre`) REFERENCES `animal`(`id_animal`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL , " +
                "FOREIGN KEY(`creado_por`) REFERENCES `personal`(`id_personal`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT )"
        )

        db.execSQL(
            """
            INSERT INTO `animal_nueva` (
                `id_animal`, `id_explotacion`, `codigo_interno`, `arete`, `marca`,
                `apodo`, `chip`, `id_raza`, `id_compra`, `id_madre`, `id_padre`,
                `sexo`, `fecha_nacimiento`, `edad_estimada_ingreso_meses`, `origen`,
                `fecha_ingreso`, `peso_ingreso`, `precio_compra`, `estado`,
                `fecha_salida`, `motivo_salida`, `creado_por`, `creado_en`,
                `actualizado_en`
            )
            SELECT
                `id_animal`, `id_explotacion`, `codigo_interno`, `arete`, `marca`,
                `apodo`, `chip`, `id_raza`, `id_compra`, `id_madre`, `id_padre`,
                `sexo`, `fecha_nacimiento`, `edad_estimada_ingreso_meses`, `origen`,
                `fecha_ingreso`, `peso_ingreso`, `precio_compra`, `estado`,
                `fecha_salida`, `motivo_salida`, `creado_por`, `creado_en`,
                `actualizado_en`
            FROM `animal`
            """.trimIndent()
        )

        db.execSQL("DROP TABLE `animal`")
        db.execSQL("ALTER TABLE `animal_nueva` RENAME TO `animal`")

        // Los indices se van con la tabla vieja: hay que recrearlos todos.
        // Faltara uno y la app seguira funcionando, mas lenta y sin la
        // unicidad del codigo interno ni la del arete, que son reglas de
        // negocio, no una optimizacion.
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS " +
                "`index_animal_id_explotacion_codigo_interno` " +
                "ON `animal` (`id_explotacion`, `codigo_interno`)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_animal_id_explotacion_arete` " +
                "ON `animal` (`id_explotacion`, `arete`)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_id_raza` ON `animal` (`id_raza`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_id_compra` ON `animal` (`id_compra`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_id_madre` ON `animal` (`id_madre`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_id_padre` ON `animal` (`id_padre`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_creado_por` ON `animal` (`creado_por`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animal_estado` ON `animal` (`estado`)")
    }
}

/**
 * v6 -> v7: la finca elige en que unidad dice los pesos.
 *
 * Solo agrega la columna. **Ningun peso se convierte ni se toca**: en la base
 * todo peso esta y seguira estando en kilogramos, y la unidad solo decide como
 * se muestra y como se interpreta lo que se teclea. Convertir los datos
 * guardados seria el error que esta columna existe para evitar.
 */
val MIGRACION_6_7 = object : Migration(6, 7) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `explotacion` ADD COLUMN `unidad_peso` TEXT NOT NULL DEFAULT 'kg'"
        )
    }
}
