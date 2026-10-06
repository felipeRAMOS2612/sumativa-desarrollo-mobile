package com.desarrollomobile.sumativa.data.firebase

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.MensajeService
import com.desarrollomobile.sumativa.model.Mensaje
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

/**
 * CRUD de los mensajes de la view Escribir sobre el nodo `/mensajes/{uid}`.
 * Cada mensaje queda bajo la rama del usuario que lo creó, de modo que las reglas
 * de la base de datos pueden limitar el acceso a su propio contenido.
 */
class FirebaseMensajeService(
    private val referenciaPorUsuario: (String) -> DatabaseReference = FirebaseReferencias::mensajesDe
) : MensajeService {

    override suspend fun crear(mensaje: Mensaje): Resultado<Mensaje> = try {
        val nodo = referenciaPorUsuario(mensaje.uidUsuario).push()
        val identificador = nodo.key.orEmpty()
        val creado = mensaje.copy(
            id = identificador,
            fechaCreacion = if (mensaje.fechaCreacion == 0L) {
                System.currentTimeMillis()
            } else {
                mensaje.fechaCreacion
            }
        )
        nodo.setValue(creado).await()
        Resultado.Exito(creado)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al guardar el mensaje", error)
    }

    override suspend fun listar(uidUsuario: String): Resultado<List<Mensaje>> = try {
        val snapshot = referenciaPorUsuario(uidUsuario).get().await()
        val mensajes = snapshot.children
            .mapNotNull { it.getValue(Mensaje::class.java) }
            .sortedByDescending { it.fechaCreacion }
        Resultado.Exito(mensajes)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al listar los mensajes", error)
    }

    override suspend fun actualizar(mensaje: Mensaje): Resultado<Unit> = try {
        val campos = mapOf(
            "texto" to mensaje.texto,
            "categoria" to mensaje.categoria,
            "favorito" to mensaje.favorito
        )
        referenciaPorUsuario(mensaje.uidUsuario)
            .child(mensaje.id)
            .updateChildren(campos)
            .await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al actualizar el mensaje", error)
    }

    override suspend fun eliminar(uidUsuario: String, idMensaje: String): Resultado<Unit> = try {
        referenciaPorUsuario(uidUsuario).child(idMensaje).removeValue().await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al eliminar el mensaje", error)
    }
}
