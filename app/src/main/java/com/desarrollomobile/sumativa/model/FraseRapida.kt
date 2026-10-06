package com.desarrollomobile.sumativa.model

/**
 * Frase predefinida que el usuario puede mostrar en pantalla o reproducir en voz alta
 * para comunicarse sin tener que escribirla por completo.
 */
data class FraseRapida(
    val id: String = "",
    val texto: String = "",
    val categoria: String = ""
)
