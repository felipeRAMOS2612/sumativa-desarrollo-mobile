package com.desarrollomobile.sumativa.data.firebase

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.Usuario
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

/**
 * CRUD del perfil de usuario sobre el nodo `/usuarios/{uid}` de Realtime Database.
 * El uid proviene de Firebase Authentication, de modo que la cuenta y su perfil
 * comparten la misma clave.
 */
class FirebaseUsuarioService(
    private val referencia: DatabaseReference = FirebaseReferencias.usuarios()
) : UsuarioService {

    override suspend fun guardarPerfil(usuario: Usuario): Resultado<Unit> = try {
        referencia.child(usuario.uid).setValue(usuario).await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al guardar el perfil del usuario", error)
    }

    override suspend fun obtenerPerfil(uid: String): Resultado<Usuario?> = try {
        val snapshot = referencia.child(uid).get().await()
        Resultado.Exito(snapshot.getValue(Usuario::class.java))
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al obtener el perfil del usuario", error)
    }

    override suspend fun listarUsuarios(): Resultado<List<Usuario>> = try {
        val snapshot = referencia.get().await()
        val usuarios = snapshot.children
            .mapNotNull { it.getValue(Usuario::class.java) }
            .sortedBy { it.nombreCompleto }
        Resultado.Exito(usuarios)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al listar los usuarios registrados", error)
    }

    override suspend fun actualizarPerfil(usuario: Usuario): Resultado<Unit> = try {
        val campos = mapOf(
            "nombreCompleto" to usuario.nombreCompleto,
            "tipoDiscapacidadAuditiva" to usuario.tipoDiscapacidadAuditiva,
            "preferenciaComunicacion" to usuario.preferenciaComunicacion.name
        )
        referencia.child(usuario.uid).updateChildren(campos).await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al actualizar el perfil del usuario", error)
    }

    override suspend fun eliminarPerfil(uid: String): Resultado<Unit> = try {
        referencia.child(uid).removeValue().await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al eliminar el perfil del usuario", error)
    }
}
