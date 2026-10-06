package com.desarrollomobile.sumativa.data.firebase

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.Coordenadas
import com.desarrollomobile.sumativa.data.service.UbicacionService
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

/**
 * Geolocalización resuelta con el proveedor fusionado de Google Play Services.
 * Pide una lectura puntual de alta precisión en lugar de suscribirse a
 * actualizaciones continuas, porque la view solo necesita la posición del momento
 * en que la persona usuaria pulsa "Buscar mi dispositivo".
 */
class GeolocalizacionService(private val contexto: Context) : UbicacionService {

    private val proveedor by lazy {
        LocationServices.getFusedLocationProviderClient(contexto)
    }

    override fun tienePermisoDeUbicacion(): Boolean {
        val fina = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val gruesa = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fina || gruesa
    }

    @SuppressLint("MissingPermission")
    override suspend fun ubicacionActual(): Resultado<Coordenadas> {
        if (!tienePermisoDeUbicacion()) {
            return Resultado.Error("La app no tiene permiso para acceder a la ubicación")
        }
        return try {
            val ubicacion = proveedor.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).await()
            if (ubicacion == null) {
                Resultado.Error("No se pudo obtener la ubicación. Revisa el GPS del dispositivo.")
            } else {
                Resultado.Exito(
                    Coordenadas(
                        latitud = ubicacion.latitude,
                        longitud = ubicacion.longitude,
                        precisionMetros = ubicacion.accuracy
                    )
                )
            }
        } catch (error: Exception) {
            Resultado.Error(error.message ?: "Error al obtener la ubicación", error)
        }
    }
}
