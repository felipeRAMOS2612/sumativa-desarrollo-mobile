package com.example.sumativa.data

import com.example.sumativa.model.FraseRapida

/**
 * Catálogo de frases rápidas. Es de solo lectura: las operaciones de consulta
 * se resuelven con funciones de colecciones de Kotlin sobre la lista base.
 */
object FraseRepository {

    const val CATEGORIA_TODAS = "Todas"

    val frases: List<FraseRapida> = listOf(
        FraseRapida("Hola, tengo discapacidad auditiva", "Presentación"),
        FraseRapida("¿Puedes escribirme, por favor?", "Presentación"),
        FraseRapida("Háblame de frente para leer tus labios", "Presentación"),
        FraseRapida("Necesito ayuda, por favor", "Emergencia"),
        FraseRapida("Llama a una ambulancia", "Emergencia"),
        FraseRapida("Avisa a mi contacto de emergencia", "Emergencia"),
        FraseRapida("¿Cuánto cuesta?", "Trámites"),
        FraseRapida("Necesito un intérprete de lengua de señas", "Trámites"),
        FraseRapida("¿Me puedes repetir más despacio?", "Trámites"),
        FraseRapida("Gracias por tu paciencia", "Cortesía"),
        FraseRapida("Con permiso", "Cortesía"),
        FraseRapida("Disculpa, no te escuché", "Cortesía")
    )

    /** Categorías disponibles, ordenadas y precedidas por la opción "Todas". */
    fun categorias(): List<String> =
        listOf(CATEGORIA_TODAS) + frases.map { it.categoria }.distinct().sorted()

    fun filtrarPorCategoria(categoria: String): List<FraseRapida> =
        if (categoria == CATEGORIA_TODAS) frases else frases.filter { it.categoria == categoria }

    fun agruparPorCategoria(): Map<String, List<FraseRapida>> =
        frases.groupBy { it.categoria }

    fun buscar(texto: String): List<FraseRapida> {
        val termino = texto.trim()
        if (termino.isEmpty()) return frases
        return frases.filter { it.texto.contains(termino, ignoreCase = true) }
    }
}
