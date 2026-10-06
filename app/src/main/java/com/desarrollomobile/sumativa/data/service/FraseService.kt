package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.model.FraseRapida

/** Lectura del catálogo compartido de frases rápidas, alojado en `/frases`. */
interface FraseService {

    suspend fun listar(): Resultado<List<FraseRapida>>

    /** Carga el catálogo base la primera vez que se usa la base de datos. */
    suspend fun sembrarCatalogoSiEstaVacio(): Resultado<Int>
}
