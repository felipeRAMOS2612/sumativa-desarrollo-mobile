package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.firebase.FirebaseAutenticacionService
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoRecuperarPassword(
    val correo: String = "",
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val esExito: Boolean = false
)

/**
 * Lógica de la view Recuperar contraseña. A diferencia de la entrega anterior, el
 * restablecimiento dejó de ser una simulación: Firebase Authentication envía al buzón
 * de la persona usuaria el enlace para definir una contraseña nueva.
 */
class RecuperarPasswordViewModel(
    private val autenticacion: AutenticacionService = FirebaseAutenticacionService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRecuperarPassword())
    val estado: StateFlow<EstadoRecuperarPassword> = _estado.asStateFlow()

    fun onCorreoCambia(valor: String) {
        _estado.update { it.copy(correo = valor, mensaje = null, esExito = false) }
    }

    fun enviarInstrucciones() {
        val correo = _estado.value.correo.trim()
        val error = validar(correo)
        if (error != null) {
            _estado.update { it.copy(mensaje = error, esExito = false) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            when (val envio = autenticacion.enviarCorreoDeRecuperacion(correo)) {
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, mensaje = envio.mensaje, esExito = false)
                }

                is Resultado.Exito -> _estado.update {
                    it.copy(
                        cargando = false,
                        esExito = true,
                        mensaje = "Te enviamos un correo con las instrucciones para restablecer tu contraseña"
                    )
                }
            }
        }
    }

    private fun validar(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo electrónico"
        !tieneFormatoDeCorreo(correo) -> "Ingresa un correo electrónico válido"
        else -> null
    }

    private fun tieneFormatoDeCorreo(correo: String): Boolean {
        val partes = correo.split("@")
        return partes.size == 2 && partes[0].isNotBlank() && partes[1].contains(".")
    }
}
