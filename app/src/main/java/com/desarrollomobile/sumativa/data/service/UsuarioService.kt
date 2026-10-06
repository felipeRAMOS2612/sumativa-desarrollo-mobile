package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.model.Usuario

/** CRUD del perfil de usuario sobre el nodo `/usuarios` de Realtime Database. */
interface UsuarioService {

    suspend fun guardarPerfil(usuario: Usuario): Resultado<Unit>

    suspend fun obtenerPerfil(uid: String): Resultado<Usuario?>

    suspend fun listarUsuarios(): Resultado<List<Usuario>>

    suspend fun actualizarPerfil(usuario: Usuario): Resultado<Unit>

    suspend fun eliminarPerfil(uid: String): Resultado<Unit>
}
