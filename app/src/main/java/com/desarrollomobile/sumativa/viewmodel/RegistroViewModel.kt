package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.firebase.FirebaseAutenticacionService
import com.desarrollomobile.sumativa.data.firebase.FirebaseUsuarioService
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.PreferenciaComunicacion
import com.desarrollomobile.sumativa.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoRegistro(
    val nombreCompleto: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val tipoDiscapacidadAuditiva: String = "",
    val preferenciaComunicacion: PreferenciaComunicacion = PreferenciaComunicacion.TEXTO_ESCRITO,
    val aceptaTerminos: Boolean = false,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val registroExitoso: Boolean = false,
    val usuariosRegistrados: List<Usuario> = emptyList(),
    /** Aviso propio de la tabla de usuarios; no se mezcla con los errores del formulario. */
    val mensajeTabla: String? = null
)

/**
 * Lógica de la view Registro. Crea la cuenta en Firebase Authentication y, con el uid
 * que devuelve, persiste el perfil de accesibilidad en Realtime Database. La tabla de
 * usuarios registrados que muestra la pantalla se alimenta de ese mismo nodo.
 */
class RegistroViewModel(
    private val autenticacion: AutenticacionService = FirebaseAutenticacionService(),
    private val usuarios: UsuarioService = FirebaseUsuarioService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRegistro())
    val estado: StateFlow<EstadoRegistro> = _estado.asStateFlow()

    fun onNombreCambia(valor: String) = actualizarFormulario { it.copy(nombreCompleto = valor) }

    fun onCorreoCambia(valor: String) = actualizarFormulario { it.copy(correo = valor) }

    fun onClaveCambia(valor: String) = actualizarFormulario { it.copy(clave = valor) }

    fun onConfirmacionCambia(valor: String) = actualizarFormulario { it.copy(confirmacion = valor) }

    fun onTipoDiscapacidadCambia(valor: String) =
        actualizarFormulario { it.copy(tipoDiscapacidadAuditiva = valor) }

    fun onPreferenciaCambia(valor: PreferenciaComunicacion) =
        actualizarFormulario { it.copy(preferenciaComunicacion = valor) }

    fun onAceptaTerminosCambia(valor: Boolean) =
        actualizarFormulario { it.copy(aceptaTerminos = valor) }

    private fun actualizarFormulario(cambio: (EstadoRegistro) -> EstadoRegistro) {
        _estado.update { cambio(it).copy(mensajeError = null) }
    }

    fun cargarUsuarios() {
        viewModelScope.launch { leerUsuariosRegistrados() }
    }

    fun registrar() {
        val actual = _estado.value
        val error = validar(actual)
        if (error != null) {
            _estado.update { it.copy(mensajeError = error) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val correo = actual.correo.trim()
            when (val cuenta = autenticacion.registrar(correo, actual.clave)) {
                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = cuenta.mensaje) }

                is Resultado.Exito -> {
                    val perfil = Usuario(
                        uid = cuenta.valor,
                        nombreCompleto = actual.nombreCompleto.trim(),
                        correo = correo,
                        tipoDiscapacidadAuditiva = actual.tipoDiscapacidadAuditiva,
                        preferenciaComunicacion = actual.preferenciaComunicacion,
                        aceptaTerminos = true
                    )
                    when (val guardado = usuarios.guardarPerfil(perfil)) {
                        is Resultado.Error ->
                            _estado.update { it.copy(cargando = false, mensajeError = guardado.mensaje) }

                        is Resultado.Exito -> {
                            _estado.update {
                                it.copy(cargando = false, mensajeError = null, registroExitoso = true)
                            }
                            leerUsuariosRegistrados()
                        }
                    }
                }
            }
        }
    }

    /** Marca la navegación de vuelta al Login como consumida. */
    fun consumirRegistroExitoso() {
        _estado.update { it.copy(registroExitoso = false) }
    }

    /**
     * Lee la tabla de usuarios registrados. El resultado se informa en [EstadoRegistro.mensajeTabla]
     * y nunca en el mensaje del formulario: la lectura exige sesion iniciada y su fallo no es
     * un error que la persona que se esta registrando haya cometido.
     */
    private suspend fun leerUsuariosRegistrados() {
        when (val listado = usuarios.listarUsuarios()) {
            is Resultado.Exito -> _estado.update {
                it.copy(usuariosRegistrados = listado.valor, mensajeTabla = null)
            }

            is Resultado.Error -> _estado.update {
                it.copy(usuariosRegistrados = emptyList(), mensajeTabla = listado.mensaje)
            }
        }
    }

    private fun validar(estado: EstadoRegistro): String? = when {
        estado.nombreCompleto.isBlank() ||
            estado.correo.isBlank() ||
            estado.clave.isBlank() ||
            estado.confirmacion.isBlank() ||
            estado.tipoDiscapacidadAuditiva.isBlank() -> "Completa todos los campos del formulario"

        estado.clave != estado.confirmacion -> "Las contraseñas no coinciden"

        !estado.aceptaTerminos -> "Debes aceptar los términos y condiciones"

        else -> null
    }
}
