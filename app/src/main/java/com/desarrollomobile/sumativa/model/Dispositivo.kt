package com.desarrollomobile.sumativa.model

import java.util.Locale

/**
 * Posición conocida de un dispositivo de la persona usuaria, persistida en el nodo
 * `/dispositivos/{uid}/{id}` de Firebase Realtime Database. Alimenta la view
 * BuscarDispositivo, que registra la última ubicación obtenida por geolocalización.
 */
data class Dispositivo(
    val id: String = "",
    val uidUsuario: String = "",
    val nombre: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val precisionMetros: Float = 0f,
    val fechaRegistro: Long = 0L
) {
    /** Coordenadas en el formato corto que se muestra en la tarjeta de la view. */
    fun coordenadasLegibles(): String = String.format(Locale.US, "%.5f, %.5f", latitud, longitud)
}
