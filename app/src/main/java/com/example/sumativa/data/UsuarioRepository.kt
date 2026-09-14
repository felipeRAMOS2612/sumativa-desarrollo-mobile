package com.example.sumativa.data

import androidx.compose.runtime.mutableStateListOf
import com.example.sumativa.model.PreferenciaComunicacion
import com.example.sumativa.model.Usuario

object UsuarioRepository {

    val usuarios = mutableStateListOf(
        Usuario(
            nombreCompleto = "María Fernández",
            correo = "maria.fernandez@correo.com",
            password = "clave123",
            tipoDiscapacidadAuditiva = "Hipoacusia leve",
            preferenciaComunicacion = PreferenciaComunicacion.LENGUA_DE_SENAS,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Carlos Ramírez",
            correo = "carlos.ramirez@correo.com",
            password = "clave123",
            tipoDiscapacidadAuditiva = "Hipoacusia moderada",
            preferenciaComunicacion = PreferenciaComunicacion.TEXTO_ESCRITO,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Valentina Rojas",
            correo = "valentina.rojas@correo.com",
            password = "clave123",
            tipoDiscapacidadAuditiva = "Hipoacusia severa",
            preferenciaComunicacion = PreferenciaComunicacion.LECTURA_LABIAL,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Diego Morales",
            correo = "diego.morales@correo.com",
            password = "clave123",
            tipoDiscapacidadAuditiva = "Sordera prelocutiva",
            preferenciaComunicacion = PreferenciaComunicacion.LENGUA_DE_SENAS,
            aceptaTerminos = true
        ),
        Usuario(
            nombreCompleto = "Sofía Herrera",
            correo = "sofia.herrera@correo.com",
            password = "clave123",
            tipoDiscapacidadAuditiva = "Sordera poslocutiva",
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

    fun buscarPorCorreo(correo: String): Usuario? {
        return usuarios.firstOrNull { it.correo.equals(correo.trim(), ignoreCase = true) }
    }
}
