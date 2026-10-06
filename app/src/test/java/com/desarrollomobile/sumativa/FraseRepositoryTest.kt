package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.FraseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FraseRepositoryTest {

    @Test
    fun categorias_incluyeTodasComoPrimeraOpcion() {
        val categorias = FraseRepository.categorias()

        assertEquals(FraseRepository.CATEGORIA_TODAS, categorias.first())
        assertEquals(categorias.distinct().size, categorias.size)
    }

    @Test
    fun filtrarPorCategoria_conTodas_devuelveElCatalogoCompleto() {
        val resultado = FraseRepository.filtrarPorCategoria(FraseRepository.CATEGORIA_TODAS)

        assertEquals(FraseRepository.frases.size, resultado.size)
    }

    @Test
    fun filtrarPorCategoria_conUnaCategoria_devuelveSoloEsaCategoria() {
        val categoria = FraseRepository.frases.first().categoria

        val resultado = FraseRepository.filtrarPorCategoria(categoria)

        assertTrue(resultado.isNotEmpty())
        assertTrue(resultado.all { it.categoria == categoria })
    }

    @Test
    fun agruparPorCategoria_cubreTodasLasFrases() {
        val agrupadas = FraseRepository.agruparPorCategoria()

        assertEquals(FraseRepository.frases.size, agrupadas.values.sumOf { it.size })
    }

    @Test
    fun buscar_ignoraMayusculasYEspacios() {
        val esperada = FraseRepository.frases.first()

        val resultado = FraseRepository.buscar("  ${esperada.texto.uppercase()}  ")

        assertTrue(resultado.contains(esperada))
    }

    @Test
    fun buscar_conTextoVacio_devuelveElCatalogoCompleto() {
        assertEquals(FraseRepository.frases.size, FraseRepository.buscar("   ").size)
    }
}
