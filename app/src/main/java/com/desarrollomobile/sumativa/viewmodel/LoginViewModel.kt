package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.firebase.FirebaseAutenticacionService
import com.desarrollomobile.sumativa.data.firebase.FirebaseUsuarioService
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoLogin(
    val correo: String = "",
    val clave: String = "",
    val mostrarClave: Boolean = false,
    val recordarCorreo: Boolean = false,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val usuarioAutenticado: Usuario? = null
)

/**
 * Lógica de la view Login. Valida las credenciales contra Firebase Authentication y,
 * cuando la sesión queda abierta, recupera el perfil del usuario desde Realtime
 * Database para que las demás views dispongan de sus datos de accesibilidad.
 */
class LoginViewModel(
    private val autenticacion: AutenticacionService = FirebaseAutenticacionService(),
    private val usuarios: UsuarioService = FirebaseUsuarioService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado.asStateFlow()

    fun onCorreoCambia(valor: String) {
        _estado.update { it.copy(correo = valor, mensajeError = null) }
    }

    fun onClaveCambia(valor: String) {
        _estado.update { it.copy(clave = valor, mensajeError = null) }
    }

    fun onMostrarClaveCambia() {
        _estado.update { it.copy(mostrarClave = !it.mostrarClave) }
    }

    fun onRecordarCorreoCambia(valor: Boolean) {
        _estado.update { it.copy(recordarCorreo = valor) }
    }

    fun iniciarSesion() {
        val actual = _estado.value
        if (actual.correo.isBlank() || actual.clave.isBlank()) {
            _estado.update { it.copy(mensajeError = "Ingresa tu correo y tu contraseña") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val correo = actual.correo.trim()
            when (val sesion = autenticacion.iniciarSesion(correo, actual.clave)) {
                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = sesion.mensaje) }

                is Resultado.Exito -> {
                    val uid = sesion.valor
                    // Si la cuenta existe en Authentication pero aún no tiene perfil en la
                    // base de datos, se trabaja con un perfil mínimo para no bloquear el acceso.
                    val perfil = usuarios.obtenerPerfil(uid).valorONull()
                        ?: Usuario(uid = uid, correo = correo)
                    _estado.update {
                        it.copy(cargando = false, mensajeError = null, usuarioAutenticado = perfil)
                    }
                }
            }
        }
    }

    /** Marca la navegación como consumida para que no se repita al recomponer. */
    fun consumirUsuarioAutenticado() {
        _estado.update { it.copy(usuarioAutenticado = null) }
    }
}
