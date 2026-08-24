package com.example.sumativa.data

import androidx.compose.runtime.mutableStateListOf
import com.example.sumativa.model.PreferenciaComunicacion
import com.example.sumativa.model.Usuario

// Repositorio en memoria con usuarios simulados para la demo de autenticación.
object UsuarioRepository {

    val usuarios = mutableStateListOf(
        Usuario(
            nombreCompleto = "María Fernández",
            correo = "maria.fernandez@correo.com",
            password = "clave123",
            pais = "Argentina",
            preferenciaComunicacion = PreferenciaComunicacion.LENGUA_DE_SENAS,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Carlos Ramírez",
            correo = "carlos.ramirez@correo.com",
            password = "clave123",
            pais = "México",
            preferenciaComunicacion = PreferenciaComunicacion.TEXTO_ESCRITO,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Valentina Rojas",
            correo = "valentina.rojas@correo.com",
            password = "clave123",
            pais = "Colombia",
            preferenciaComunicacion = PreferenciaComunicacion.LECTURA_LABIAL,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Diego Morales",
            correo = "diego.morales@correo.com",
            password = "clave123",
            pais = "Chile",
            preferenciaComunicacion = PreferenciaComunicacion.LENGUA_DE_SENAS,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Sofía Herrera",
            correo = "sofia.herrera@correo.com",
            password = "clave123",
            pais = "Perú",
            preferenciaComunicacion = PreferenciaComunicacion.TEXTO_ESCRITO,
            aceptaTerminos = true
        )
    )

    fun agregarUsuario(usuario: Usuario) {
        usuarios.add(usuario)
    }

    fun validarCredenciales(correo: String, password: String): Boolean {
        return usuarios.any { it.correo.equals(correo, ignoreCase = true) && it.password == password }
    }

    fun existeCorreo(correo: String): Boolean {
        return usuarios.any { it.correo.equals(correo, ignoreCase = true) }
    }
}
