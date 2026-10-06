package com.desarrollomobile.sumativa.model

/**
 * Mensaje escrito por la persona usuaria y persistido en el nodo
 * `/mensajes/{uid}/{id}` de Firebase Realtime Database. Es la entidad sobre la que
 * opera el CRUD de la view Escribir.
 */
data class Mensaje(
    val id: String = "",
    val uidUsuario: String = "",
    val texto: String = "",
    val categoria: String = CATEGORIA_POR_DEFECTO,
    val favorito: Boolean = false,
    val fechaCreacion: Long = 0L
) {
    companion object {
        const val CATEGORIA_POR_DEFECTO = "General"
    }
}
