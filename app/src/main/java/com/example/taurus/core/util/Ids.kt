package com.example.taurus.core.util

import java.util.UUID

/**
 * Identidades del modelo.
 *
 * Las llaves primarias son UUID en texto y no enteros autoincrementales. La
 * razon es operativa, no estetica: **la app se usa en el potrero sin señal**,
 * y dos telefonos registrando animales a la vez con un contador local
 * produciran el mismo id. Con UUID cada dispositivo genera llaves que no
 * chocan, y sincronizar es un UPSERT sin renumerar nada.
 *
 * De ahi se desprenden dos cosas:
 *
 * - **La fila tiene identidad desde que se construye**, no desde que se
 *   guarda. Por eso [nuevoId] es el valor por defecto del campo `id` de cada
 *   entidad de dominio y no existe un "id vacio" que signifique "sin
 *   persistir": el dispositivo es quien decide el id, no la base de datos.
 * - **El orden de subida importa.** Como el id de un padre se conoce antes de
 *   guardarlo, se pueden armar hijos en el mismo gesto (una compra con sus
 *   animales, una venta con su detalle) y subirlos respetando la dependencia
 *   `compra -> animal -> estancia`.
 *
 * El formato es el canonico de 36 caracteres con guiones, el mismo que
 * imprime `gen_random_uuid()` en PostgreSQL, para que el contenido de SQLite
 * y el del servidor se comparen sin convertir nada.
 */
fun nuevoId(): String = UUID.randomUUID().toString()

/** Un id en blanco o mal formado no deberia llegar a la base. */
fun String.esIdValido(): Boolean = runCatching { UUID.fromString(this) }.isSuccess
