package com.desarrollomobile.sumativa.model

enum class PreferenciaComunicacion {
    LENGUA_DE_SENAS,
    TEXTO_ESCRITO,
    LECTURA_LABIAL
}

/** Etiqueta legible de la preferencia, usada en las vistas de Registro e Inicio. */
fun PreferenciaComunicacion.etiqueta(): String = when (this) {
    PreferenciaComunicacion.LENGUA_DE_SENAS -> "Lengua de señas"
    PreferenciaComunicacion.TEXTO_ESCRITO -> "Texto escrito"
    PreferenciaComunicacion.LECTURA_LABIAL -> "Lectura labial"
}

/**
 * Perfil de la persona usuaria almacenado en el nodo `/usuarios/{uid}` de Firebase
 * Realtime Database. La contraseña no forma parte del modelo: su custodia es
 * responsabilidad exclusiva de Firebase Authentication.
 *
 * Todas las propiedades declaran un valor por defecto porque Firebase necesita un
 * constructor sin argumentos para deserializar el nodo.
 */
data class Usuario(
    val uid: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val tipoDiscapacidadAuditiva: String = "",
    val preferenciaComunicacion: PreferenciaComunicacion = PreferenciaComunicacion.TEXTO_ESCRITO,
    val aceptaTerminos: Boolean = false
)
