package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado

/** Coordenadas entregadas por el proveedor de geolocalización del dispositivo. */
data class Coordenadas(
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Float
)

/** Acceso a la geolocalización del dispositivo, usado por la view BuscarDispositivo. */
interface UbicacionService {

    /** Indica si la app tiene concedido el permiso de ubicación. */
    fun tienePermisoDeUbicacion(): Boolean

    suspend fun ubicacionActual(): Resultado<Coordenadas>
}
