package com.desarrollomobile.sumativa

import android.content.ContentValues
import androidx.test.core.app.ApplicationProvider
import com.desarrollomobile.sumativa.provider.MensajeDestacadoProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pruebas del content provider ejecutadas con Robolectric, que levanta el marco de
 * Android dentro de la JVM. Verifican el contrato que consume el widget de la
 * pantalla de inicio sin necesidad de un dispositivo ni de un emulador.
 */
@RunWith(RobolectricTestRunner::class)
// Robolectric simula hasta la API 35; el proyecto compila contra la 37.
@Config(sdk = [35])
class MensajeDestacadoProviderTest {

    private val contexto = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Before
    fun limpiarEstadoPrevio() {
        contexto.contentResolver.delete(MensajeDestacadoProvider.URI_MENSAJE, null, null)
    }

    @Test
    fun query_sinMensajePublicado_devuelveElTextoPorDefecto() {
        val texto = MensajeDestacadoProvider.leerMensaje(contexto)

        assertEquals(MensajeDestacadoProvider.TEXTO_POR_DEFECTO, texto)
    }

    @Test
    fun insert_publicaElMensajeYLoDevuelveEnLaSiguienteConsulta() {
        MensajeDestacadoProvider.publicarMensaje(contexto, "Necesito un intérprete")

        assertEquals("Necesito un intérprete", MensajeDestacadoProvider.leerMensaje(contexto))
    }

    @Test
    fun insert_devuelveLaUriDelRecurso() {
        val valores = ContentValues().apply {
            put(MensajeDestacadoProvider.COLUMNA_TEXTO, "Hola")
        }

        val uri = contexto.contentResolver.insert(MensajeDestacadoProvider.URI_MENSAJE, valores)

        assertEquals(MensajeDestacadoProvider.URI_MENSAJE, uri)
    }

    @Test
    fun query_exponeLasColumnasQueConsumeElWidget() {
        MensajeDestacadoProvider.publicarMensaje(contexto, "Gracias por tu paciencia")

        val cursor = contexto.contentResolver.query(
            MensajeDestacadoProvider.URI_MENSAJE,
            null,
            null,
            null,
            null
        )

        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.moveToFirst())
            assertTrue(it.getColumnIndex(MensajeDestacadoProvider.COLUMNA_TEXTO) >= 0)
            assertTrue(it.getColumnIndex(MensajeDestacadoProvider.COLUMNA_ACTUALIZADO) >= 0)
            val marca = it.getLong(it.getColumnIndex(MensajeDestacadoProvider.COLUMNA_ACTUALIZADO))
            assertTrue("La marca de tiempo debe quedar registrada", marca > 0L)
        }
    }

    @Test
    fun delete_restauraElTextoPorDefecto() {
        MensajeDestacadoProvider.publicarMensaje(contexto, "Llama a una ambulancia")

        contexto.contentResolver.delete(MensajeDestacadoProvider.URI_MENSAJE, null, null)

        assertEquals(
            MensajeDestacadoProvider.TEXTO_POR_DEFECTO,
            MensajeDestacadoProvider.leerMensaje(contexto)
        )
    }

    @Test
    fun getType_devuelveElTipoMimeDelRecurso() {
        val tipo = contexto.contentResolver.getType(MensajeDestacadoProvider.URI_MENSAJE)

        assertEquals(
            "vnd.android.cursor.item/vnd.${MensajeDestacadoProvider.AUTORIDAD}." +
                MensajeDestacadoProvider.RUTA_MENSAJE,
            tipo
        )
    }
}
