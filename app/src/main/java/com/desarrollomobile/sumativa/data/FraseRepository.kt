package com.desarrollomobile.sumativa.data

import com.desarrollomobile.sumativa.model.FraseRapida

/**
 * Catálogo local de frases rápidas. Cumple dos funciones: es la semilla con la que
 * se puebla el nodo `/frases` de Firebase la primera vez que se usa la base de datos,
 * y es el respaldo que la app muestra cuando no hay conexión a internet.
 *
 * Las operaciones de consulta se resuelven con funciones de colecciones de Kotlin
 * sobre la lista base.
 */
object FraseRepository {

    const val CATEGORIA_TODAS = "Todas"

    val frases: List<FraseRapida> = listOf(
        FraseRapida("f01", "Hola, tengo discapacidad auditiva", "Presentación"),
        FraseRapida("f02", "¿Puedes escribirme, por favor?", "Presentación"),
        FraseRapida("f03", "Háblame de frente para leer tus labios", "Presentación"),
        FraseRapida("f04", "Necesito ayuda, por favor", "Emergencia"),
        FraseRapida("f05", "Llama a una ambulancia", "Emergencia"),
        FraseRapida("f06", "Avisa a mi contacto de emergencia", "Emergencia"),
        FraseRapida("f07", "¿Cuánto cuesta?", "Trámites"),
        FraseRapida("f08", "Necesito un intérprete de lengua de señas", "Trámites"),
        FraseRapida("f09", "¿Me puedes repetir más despacio?", "Trámites"),
        FraseRapida("f10", "Gracias por tu paciencia", "Cortesía"),
        FraseRapida("f11", "Con permiso", "Cortesía"),
        FraseRapida("f12", "Disculpa, no te escuché", "Cortesía")
    )

    /** Categorías disponibles, ordenadas y precedidas por la opción "Todas". */
    fun categorias(): List<String> =
        listOf(CATEGORIA_TODAS) + frases.map { it.categoria }.distinct().sorted()

    /** Categorías presentes en la lista recibida, precedidas por la opción "Todas". */
    fun categoriasDe(frases: List<FraseRapida>): List<String> =
        listOf(CATEGORIA_TODAS) + frases.map { it.categoria }.distinct().sorted()

    fun filtrarPorCategoria(categoria: String): List<FraseRapida> =
        filtrarPorCategoria(frases, categoria)

    fun filtrarPorCategoria(frases: List<FraseRapida>, categoria: String): List<FraseRapida> =
        if (categoria == CATEGORIA_TODAS) frases else frases.filter { it.categoria == categoria }

    fun agruparPorCategoria(): Map<String, List<FraseRapida>> =
        frases.groupBy { it.categoria }

    fun buscar(texto: String): List<FraseRapida> {
        val termino = texto.trim()
        if (termino.isEmpty()) return frases
        return frases.filter { it.texto.contains(termino, ignoreCase = true) }
    }
}
