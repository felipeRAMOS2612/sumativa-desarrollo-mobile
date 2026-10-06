package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado

/**
 * Contrato de autorización y autenticación de usuarios registrados.
 * La implementación productiva delega en Firebase Authentication.
 */
interface AutenticacionService {

    /** Crea la cuenta y devuelve el identificador único (uid) asignado por Firebase. */
    suspend fun registrar(correo: String, clave: String): Resultado<String>

    /** Valida las credenciales y devuelve el uid de la sesión iniciada. */
    suspend fun iniciarSesion(correo: String, clave: String): Resultado<String>

    /** Envía el correo de restablecimiento de contraseña al buzón indicado. */
    suspend fun enviarCorreoDeRecuperacion(correo: String): Resultado<Unit>

    /** Cierra la sesión activa en el dispositivo. */
    fun cerrarSesion()

    /** uid de la sesión activa, o `null` cuando no hay nadie autenticado. */
    fun uidActual(): String?
}
