package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.model.Mensaje

/** CRUD de los mensajes de la view Escribir sobre el nodo `/mensajes/{uid}`. */
interface MensajeService {

    suspend fun crear(mensaje: Mensaje): Resultado<Mensaje>

    suspend fun listar(uidUsuario: String): Resultado<List<Mensaje>>

    suspend fun actualizar(mensaje: Mensaje): Resultado<Unit>

    suspend fun eliminar(uidUsuario: String, idMensaje: String): Resultado<Unit>
}
