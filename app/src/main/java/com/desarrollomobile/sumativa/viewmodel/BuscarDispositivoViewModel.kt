package com.desarrollomobile.sumativa.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.firebase.FirebaseDispositivoService
import com.desarrollomobile.sumativa.data.firebase.GeolocalizacionService
import com.desarrollomobile.sumativa.data.service.DispositivoService
import com.desarrollomobile.sumativa.data.service.UbicacionService
import com.desarrollomobile.sumativa.model.Dispositivo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoBuscarDispositivo(
    val nombre: String = "",
    val ubicaciones: List<Dispositivo> = emptyList(),
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
)

/**
 * Lógica de la view BuscarDispositivo. Obtiene la posición actual del teléfono por
 * geolocalización y la persiste en Firebase, de modo que la persona usuaria —o quien
 * la acompañe— pueda consultar dónde quedó registrado el dispositivo.
 */
class BuscarDispositivoViewModel(
    private val uidUsuario: String,
    private val ubicaciones: UbicacionService,
    private val dispositivos: DispositivoService = FirebaseDispositivoService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoBuscarDispositivo())
    val estado: StateFlow<EstadoBuscarDispositivo> = _estado.asStateFlow()

    fun onNombreCambia(valor: String) {
        _estado.update { it.copy(nombre = valor, mensajeError = null) }
    }

    fun cargarUbicaciones() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            when (val listado = dispositivos.listar(uidUsuario)) {
                is Resultado.Exito ->
                    _estado.update { it.copy(cargando = false, ubicaciones = listado.valor) }

                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = listado.mensaje) }
            }
        }
    }

    fun buscarYRegistrar() {
        if (!ubicaciones.tienePermisoDeUbicacion()) {
            _estado.update {
                it.copy(mensajeError = "Concede el permiso de ubicación para buscar tu dispositivo")
            }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            when (val posicion = ubicaciones.ubicacionActual()) {
                is Resultado.Error ->
                    _estado.update { it.copy(cargando = false, mensajeError = posicion.mensaje) }

                is Resultado.Exito -> {
                    val nombre = _estado.value.nombre.trim().ifBlank { NOMBRE_POR_DEFECTO }
                    val registro = Dispositivo(
                        uidUsuario = uidUsuario,
                        nombre = nombre,
                        latitud = posicion.valor.latitud,
                        longitud = posicion.valor.longitud,
                        precisionMetros = posicion.valor.precisionMetros
                    )
                    when (val guardado = dispositivos.registrar(registro)) {
                        is Resultado.Error ->
                            _estado.update { it.copy(cargando = false, mensajeError = guardado.mensaje) }

                        is Resultado.Exito -> _estado.update {
                            it.copy(
                                cargando = false,
                                mensajeError = null,
                                mensajeExito = "Ubicación registrada correctamente",
                                ubicaciones = listOf(guardado.valor) + it.ubicaciones
                            )
                        }
                    }
                }
            }
        }
    }

    fun eliminar(dispositivo: Dispositivo) {
        viewModelScope.launch {
            when (val eliminado = dispositivos.eliminar(uidUsuario, dispositivo.id)) {
                is Resultado.Error ->
                    _estado.update { it.copy(mensajeError = eliminado.mensaje) }

                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(ubicaciones = estado.ubicaciones.filterNot { it.id == dispositivo.id })
                }
            }
        }
    }

    fun limpiarMensajes() {
        _estado.update { it.copy(mensajeError = null, mensajeExito = null) }
    }

    companion object {
        /** Nombre usado cuando la persona usuaria no identifica el dispositivo. */
        const val NOMBRE_POR_DEFECTO = "Mi dispositivo"

        fun factoria(uidUsuario: String, contexto: Context): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    BuscarDispositivoViewModel(
                        uidUsuario = uidUsuario,
                        ubicaciones = GeolocalizacionService(contexto.applicationContext)
                    )
                }
            }
    }
}
