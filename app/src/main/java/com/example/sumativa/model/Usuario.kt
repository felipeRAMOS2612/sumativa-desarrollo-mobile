package com.example.sumativa.model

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

data class Usuario(
    val nombreCompleto: String,
    val correo: String,
    val password: String,
    val tipoDiscapacidadAuditiva: String,
    val preferenciaComunicacion: PreferenciaComunicacion,
    val aceptaTerminos: Boolean
)
