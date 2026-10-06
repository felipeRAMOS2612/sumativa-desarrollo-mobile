package com.desarrollomobile.sumativa.data

/**
 * Resultado de una operación de servicio. Evita que las views tengan que capturar
 * excepciones de Firebase y permite verificar en las pruebas unitarias tanto el
 * camino feliz como el de error.
 */
sealed interface Resultado<out T> {

    data class Exito<out T>(val valor: T) : Resultado<T>

    data class Error(val mensaje: String, val causa: Throwable? = null) : Resultado<Nothing>

    val esExito: Boolean get() = this is Exito

    /** Valor de la operación cuando fue exitosa, o `null` cuando falló. */
    fun valorONull(): T? = (this as? Exito)?.valor

    /** Mensaje de error cuando la operación falló, o `null` cuando fue exitosa. */
    fun mensajeDeError(): String? = (this as? Error)?.mensaje
}
