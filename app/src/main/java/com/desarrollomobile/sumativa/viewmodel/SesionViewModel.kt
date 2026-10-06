package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import com.desarrollomobile.sumativa.data.firebase.FirebaseAutenticacionService
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Mantiene el perfil de la sesión activa mientras la persona usuaria navega entre las
 * views. Vive en el ámbito de la Activity, de modo que HomeMenú, Escribir, Hablar y
 * BuscarDispositivo comparten el mismo usuario sin tener que volver a consultarlo en
 * Firebase en cada pantalla.
 */
class SesionViewModel(
    private val autenticacion: AutenticacionService = FirebaseAutenticacionService()
) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    fun abrirSesion(usuario: Usuario) {
        _usuarioActual.value = usuario
    }

    fun cerrarSesion() {
        autenticacion.cerrarSesion()
        _usuarioActual.value = null
    }

    /** uid de la sesión activa; cadena vacía cuando todavía no hay nadie autenticado. */
    fun uidActual(): String = _usuarioActual.value?.uid.orEmpty()
}
