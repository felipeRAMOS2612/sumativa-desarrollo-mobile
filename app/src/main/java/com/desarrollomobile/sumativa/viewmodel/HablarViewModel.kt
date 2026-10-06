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

data class EstadoHablar(
    val texto: String = "",
    val frases: List<FraseRapida> = emptyList(),
    val frasesVisibles: List<FraseRapida> = emptyList(),
    val categorias: List<String> = listOf(FraseRepository.CATEGORIA_TODAS),
    val categoria: String = FraseRepository.CATEGORIA_TODAS,
    val historial: List<Mensaje> = emptyList(),
    val velocidad: Float = 1.0f,
    val tono: Float = 1.0f,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

/**
 * Lógica de la view Hablar. Prepara el texto que la síntesis de voz del dispositivo
 * reproduce y registra en Firebase el historial de lo que se dijo, de modo que la
 * persona usuaria pueda reutilizar sus frases más frecuentes.
 */
class HablarViewModel(
    private val uidUsuario: String,
    private val frases: FraseService = FirebaseFraseService(),
    private val mensajes: MensajeService = FirebaseMensajeService()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoHablar())
    val estado: StateFlow<EstadoHablar> = _estado.asStateFlow()

    fun onTextoCambia(valor: String) {
        _estado.update { it.copy(texto = valor, mensajeError = null) }
    }

    fun onVelocidadCambia(valor: Float) {
        _estado.update { it.copy(velocidad = valor) }
    }

    fun onTonoCambia(valor: Float) {
        _estado.update { it.copy(tono = valor) }
    }

    fun cargarFrases() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            // Ante un fallo de red se trabaja con el catálogo local para que la
            // persona usuaria conserve sus frases de emergencia sin conexión.
            val (catalogo, error) = when (val listado = frases.listar()) {
                is Resultado.Exito -> listado.valor to null
                is Resultado.Error -> FraseRepository.frases to listado.mensaje
            }
            _estado.update { estado ->
                estado.copy(
                    cargando = false,
                    frases = catalogo,
                    frasesVisibles = FraseRepository.filtrarPorCategoria(catalogo, estado.categoria),
                    categorias = FraseRepository.categoriasDe(catalogo),
                    mensajeError = error
                )
            }
        }
    }

    fun onCategoriaCambia(valor: String) {
        _estado.update { estado ->
            estado.copy(
                categoria = valor,
                frasesVisibles = FraseRepository.filtrarPorCategoria(estado.frases, valor)
            )
        }
    }

    fun seleccionarFrase(frase: FraseRapida) {
        _estado.update { it.copy(texto = frase.texto) }
    }

    fun limpiar() {
        _estado.update { it.copy(texto = "") }
    }

    /** Guarda en Firebase la frase que se acaba de reproducir en voz alta. */
    fun registrarReproduccion() {
        val texto = _estado.value.texto.trim()
        if (texto.isEmpty()) return

        viewModelScope.launch {
            val nuevo = Mensaje(
                uidUsuario = uidUsuario,
                texto = texto,
                categoria = CATEGORIA_HISTORIAL
            )
            when (val creado = mensajes.crear(nuevo)) {
                is Resultado.Error ->
                    _estado.update { it.copy(mensajeError = creado.mensaje) }

                is Resultado.Exito -> _estado.update {
                    it.copy(historial = listOf(creado.valor) + it.historial)
                }
            }
        }
    }

    fun cargarHistorial() {
        viewModelScope.launch {
            when (val listado = mensajes.listar(uidUsuario)) {
                is Resultado.Exito -> _estado.update { estado ->
                    estado.copy(
                        historial = listado.valor.filter { it.categoria == CATEGORIA_HISTORIAL }
                    )
                }

                is Resultado.Error -> _estado.update { it.copy(mensajeError = listado.mensaje) }
            }
        }
    }

    companion object {
        /** Categoría con la que se etiqueta el historial de frases reproducidas. */
        const val CATEGORIA_HISTORIAL = "Hablar"

        fun factoria(uidUsuario: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { HablarViewModel(uidUsuario) }
        }
    }
}
