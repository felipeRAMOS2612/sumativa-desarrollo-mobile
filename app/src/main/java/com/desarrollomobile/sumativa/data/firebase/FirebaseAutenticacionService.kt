package com.desarrollomobile.sumativa.data.firebase

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await

/**
 * Autorización y autenticación resueltas con Firebase Authentication.
 * Traduce las excepciones del SDK a mensajes en español que las views muestran
 * directamente en pantalla.
 */
class FirebaseAutenticacionService(
    private val autenticacion: FirebaseAuth = FirebaseReferencias.autenticacion
) : AutenticacionService {

    override suspend fun registrar(correo: String, clave: String): Resultado<String> = try {
        val credencial = autenticacion
            .createUserWithEmailAndPassword(correo.trim(), clave)
            .await()
        val uid = credencial.user?.uid
        if (uid.isNullOrBlank()) {
            Resultado.Error("No fue posible crear la cuenta. Inténtalo nuevamente.")
        } else {
            Resultado.Exito(uid)
        }
    } catch (error: FirebaseAuthUserCollisionException) {
        Resultado.Error("El correo ingresado ya está registrado", error)
    } catch (error: FirebaseAuthWeakPasswordException) {
        Resultado.Error("La contraseña debe tener al menos 6 caracteres", error)
    } catch (error: FirebaseAuthInvalidCredentialsException) {
        Resultado.Error("El correo ingresado no tiene un formato válido", error)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al registrar la cuenta", error)
    }

    override suspend fun iniciarSesion(correo: String, clave: String): Resultado<String> = try {
        val credencial = autenticacion
            .signInWithEmailAndPassword(correo.trim(), clave)
            .await()
        val uid = credencial.user?.uid
        if (uid.isNullOrBlank()) {
            Resultado.Error("No fue posible iniciar sesión. Inténtalo nuevamente.")
        } else {
            Resultado.Exito(uid)
        }
    } catch (error: FirebaseAuthInvalidUserException) {
        Resultado.Error("Correo o contraseña incorrectos", error)
    } catch (error: FirebaseAuthInvalidCredentialsException) {
        Resultado.Error("Correo o contraseña incorrectos", error)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al iniciar sesión", error)
    }

    override suspend fun enviarCorreoDeRecuperacion(correo: String): Resultado<Unit> = try {
        autenticacion.sendPasswordResetEmail(correo.trim()).await()
        Resultado.Exito(Unit)
    } catch (error: FirebaseAuthInvalidUserException) {
        Resultado.Error("No existe una cuenta registrada con ese correo", error)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al enviar el correo de recuperación", error)
    }

    override fun cerrarSesion() {
        autenticacion.signOut()
    }

    override fun uidActual(): String? = autenticacion.currentUser?.uid
}
