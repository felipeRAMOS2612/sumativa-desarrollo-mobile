package com.desarrollomobile.sumativa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.desarrollomobile.sumativa.data.FraseRepository
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.firebase.FirebaseFraseService
import com.desarrollomobile.sumativa.data.firebase.FirebaseMensajeService
import com.desarrollomobile.sumativa.data.service.FraseService
import com.desarrollomobile.sumativa.data.service.MensajeService
import com.desarrollomobile.sumativa.model.FraseRapida
import com.desarrollomobile.sumativa.model.Mensaje
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Texto que muestra el tablero mientras no hay un mensaje publicado. */
const val TABLERO_VACIO = "Escribe un mensaje para mostrarlo aquí"

data class EstadoEscribir(
    val borrador: String = "",
    val categoria: String = Mensaje.CATEGORIA_POR_DEFECTO,
    val mensajeEnTablero: String = TABLERO_VACIO,
    val mensajes: List<Mensaje> = emptyList(),
    val frases: List<FraseRapida> = emptyList(),
    val idEnEdicion: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

/**
 * Lógica de la view Escribir. Resuelve el CRUD completo de los mensajes de la persona
 * usuaria sobre Firebase Realtime Database: crear, listar, editar, marcar como
 * favorito y eliminar.
 */
class EscribirViewModel(
    private val uidUsuario: String,
    private val mensajes: MensajeService = FirebaseMensajeService(),
    private val frases: FraseService = FirebaseFraseService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoEscribir())
    val estado: StateFlow<EstadoEscribir> = _estado.asStateFlow()

    fun onBorradorCambia(valor: String) {
        _estado.update { it.copy(borrador = valor, mensajeError = null) }
    }

    fun onCategoriaCambia(valor: String) {
        _estado.update { it.copy(categoria = valor) }
    }

    fun seleccionarFrase(frase: FraseRapida) {
        _estado.update { it.copy(borrador = frase.texto, categoria = frase.categoria) }
    }

    fun cargarMensajes() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            when (val listado = mensajes.listar(uidUsuario)) {
                is Resultado.Exito ->
                    _estado.update { it.copy(cargando = false, mensajes = listado.valor) }

                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = listado.mensaje) }
            }
        }
    }

    fun cargarFrases() {
        viewModelScope.launch {
            val catalogo = frases.listar()
            _estado.update {
                it.copy(frases = catalogo.valorONull() ?: FraseRepository.frases)
            }
        }
    }

    fun guardar() {
        val actual = _estado.value
        val texto = actual.borrador.trim()
        if (texto.isEmpty()) {
            _estado.update { it.copy(mensajeError = "Escribe un mensaje antes de guardarlo") }
            return
        }

        val enEdicion = actual.idEnEdicion?.let { id -> actual.mensajes.firstOrNull { it.id == id } }
        if (enEdicion != null) {
            actualizarExistente(enEdicion.copy(texto = texto, categoria = actual.categoria))
        } else {
            crearNuevo(texto, actual.categoria)
        }
    }

    private fun crearNuevo(texto: String, categoria: String) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val nuevo = Mensaje(uidUsuario = uidUsuario, texto = texto, categoria = categoria)
            when (val creado = mensajes.crear(nuevo)) {
                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = creado.mensaje) }

                is Resultado.Exito -> _estado.update {
                    it.copy(
                        cargando = false,
                        mensajeError = null,
                        borrador = "",
                        mensajeEnTablero = texto,
                        mensajes = listOf(creado.valor) + it.mensajes
                    )
                }
            }
        }
    }

    private fun actualizarExistente(mensaje: Mensaje) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            when (val actualizado = mensajes.actualizar(mensaje)) {
                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = actualizado.mensaje) }

                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(
                        cargando = false,
                        mensajeError = null,
                        borrador = "",
                        idEnEdicion = null,
                        mensajeEnTablero = mensaje.texto,
                        mensajes = estado.mensajes.map { if (it.id == mensaje.id) mensaje else it }
                    )
                }
            }
        }
    }

    fun editar(mensaje: Mensaje) {
        _estado.update {
            it.copy(
                idEnEdicion = mensaje.id,
                borrador = mensaje.texto,
                categoria = mensaje.categoria,
                mensajeError = null
            )
        }
    }

    fun cancelarEdicion() {
        _estado.update { it.copy(idEnEdicion = null, borrador = "") }
    }

    fun mostrarEnTablero(mensaje: Mensaje) {
        _estado.update { it.copy(mensajeEnTablero = mensaje.texto) }
    }

    fun alternarFavorito(mensaje: Mensaje) {
        val modificado = mensaje.copy(favorito = !mensaje.favorito)
        viewModelScope.launch {
            when (val actualizado = mensajes.actualizar(modificado)) {
                is Resultado.Error ->
                    _estado.update { it.copy(mensajeError = actualizado.mensaje) }

                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(
                        mensajes = estado.mensajes.map { if (it.id == modificado.id) modificado else it }
                    )
                }
            }
        }
    }

    fun eliminar(mensaje: Mensaje) {
        viewModelScope.launch {
            when (val eliminado = mensajes.eliminar(uidUsuario, mensaje.id)) {
                is Resultado.Error ->
                    _estado.update { it.copy(mensajeError = eliminado.mensaje) }

                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(mensajes = estado.mensajes.filterNot { it.id == mensaje.id })
                }
            }
        }
    }

    companion object {
        /** Factoría necesaria porque el ViewModel recibe el uid de la sesión activa. */
        fun factoria(uidUsuario: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { EscribirViewModel(uidUsuario) }
        }
    }
}
