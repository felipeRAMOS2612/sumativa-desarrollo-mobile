package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.desarrollomobile.sumativa.data.firebase.FirebaseAutenticacionService
import com.desarrollomobile.sumativa.data.firebase.FirebaseUsuarioService
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Mantiene el perfil de la sesión activa mientras la persona usuaria navega entre las
 * views. Vive en el ámbito de la Activity, de modo que HomeMenú, Escribir, Hablar y
 * BuscarDispositivo comparten el mismo usuario sin tener que volver a consultarlo en
 * Firebase en cada pantalla.
 *
 * Al arrancar recupera la sesión que Firebase Authentication mantiene abierta en el
 * dispositivo: si la persona ya había iniciado sesión, no se le vuelve a pedir.
 */
class SesionViewModel(
    private val autenticacion: AutenticacionService = FirebaseAutenticacionService(),
    private val usuarios: UsuarioService = FirebaseUsuarioService()
) : ViewModel() {

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _restaurandoSesion = MutableStateFlow(true)
    val restaurandoSesion: StateFlow<Boolean> = _restaurandoSesion.asStateFlow()

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        viewModelScope.launch {
            val uid = autenticacion.uidActual()
            if (!uid.isNullOrBlank()) {
                _usuarioActual.value = usuarios.obtenerPerfil(uid).valorONull()
            }
            _restaurandoSesion.value = false
        }
    }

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
