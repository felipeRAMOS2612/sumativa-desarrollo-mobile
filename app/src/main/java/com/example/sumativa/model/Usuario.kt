package com.example.sumativa.model

enum class PreferenciaComunicacion {
    LENGUA_DE_SENAS,
    TEXTO_ESCRITO,
    LECTURA_LABIAL
}

data class Usuario(
    val nombreCompleto: String,
    val correo: String,
    val password: String,
    val tipoDiscapacidadAuditiva: String,
    val preferenciaComunicacion: PreferenciaComunicacion,
    val aceptaTerminos: Boolean
)
