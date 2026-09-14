package com.example.sumativa

import com.example.sumativa.data.UsuarioRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsuarioRepositoryTest {

    @Test
    fun buscarPorCorreo_encuentraAlUsuarioIgnorandoMayusculas() {
        val esperado = UsuarioRepository.usuarios.first()

        val encontrado = UsuarioRepository.buscarPorCorreo(esperado.correo.uppercase())

        assertEquals(esperado, encontrado)
    }

    @Test
    fun buscarPorCorreo_conCorreoDesconocido_devuelveNulo() {
        assertNull(UsuarioRepository.buscarPorCorreo("nadie@correo.com"))
    }
}
