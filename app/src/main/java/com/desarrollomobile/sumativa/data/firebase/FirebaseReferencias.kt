package com.desarrollomobile.sumativa.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * Punto único de configuración de la conexión con Firebase. Centraliza la URL de la
 * Realtime Database y la definición de los nodos para que los servicios no repitan
 * rutas sueltas por el código.
 */
object FirebaseReferencias {

    const val URL_BASE_DE_DATOS = "https://sumativa-desarrolloapp-default-rtdb.firebaseio.com/"

    const val NODO_USUARIOS = "usuarios"
    const val NODO_MENSAJES = "mensajes"
    const val NODO_DISPOSITIVOS = "dispositivos"
    const val NODO_FRASES = "frases"

    val autenticacion: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val baseDeDatos: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(URL_BASE_DE_DATOS).apply {
            // Mantiene disponible la última copia conocida cuando el dispositivo
            // pierde la conexión a internet.
            setPersistenceEnabled(true)
        }
    }

    fun usuarios(): DatabaseReference = baseDeDatos.getReference(NODO_USUARIOS)

    fun mensajesDe(uidUsuario: String): DatabaseReference =
        baseDeDatos.getReference(NODO_MENSAJES).child(uidUsuario)

    fun dispositivosDe(uidUsuario: String): DatabaseReference =
        baseDeDatos.getReference(NODO_DISPOSITIVOS).child(uidUsuario)

    fun frases(): DatabaseReference = baseDeDatos.getReference(NODO_FRASES)
}
