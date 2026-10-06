package com.desarrollomobile.sumativa.data.firebase

import com.desarrollomobile.sumativa.data.FraseRepository
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.FraseService
import com.desarrollomobile.sumativa.model.FraseRapida
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

/**
 * Catálogo de frases rápidas alojado en el nodo `/frases` de Realtime Database.
 * La primera ejecución siembra el nodo con el catálogo local; si la lectura falla
 * por falta de conexión, la app sigue operando con ese mismo catálogo local.
 */
class FirebaseFraseService(
    private val referencia: DatabaseReference = FirebaseReferencias.frases()
) : FraseService {

    override suspend fun listar(): Resultado<List<FraseRapida>> = try {
        val snapshot = referencia.get().await()
        val frases = snapshot.children.mapNotNull { it.getValue(FraseRapida::class.java) }
        Resultado.Exito(frases.ifEmpty { FraseRepository.frases })
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al leer el catálogo de frases", error)
    }

    override suspend fun sembrarCatalogoSiEstaVacio(): Resultado<Int> = try {
        val snapshot = referencia.get().await()
        if (snapshot.hasChildren()) {
            Resultado.Exito(0)
        } else {
            val catalogo = FraseRepository.frases.associateBy { it.id }
            referencia.setValue(catalogo).await()
            Resultado.Exito(catalogo.size)
        }
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al sembrar el catálogo de frases", error)
    }
}
