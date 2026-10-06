package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.FraseService
import com.desarrollomobile.sumativa.data.service.MensajeService
import com.desarrollomobile.sumativa.model.FraseRapida
import com.desarrollomobile.sumativa.model.Mensaje
import com.desarrollomobile.sumativa.viewmodel.EscribirViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify

/**
 * Pruebas unitarias del CRUD de mensajes de la view Escribir. Validan que un borrador
 * vacío nunca llegue a la base de datos y que las altas, ediciones y bajas se
 * reflejen en el estado que consume la interfaz.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EscribirViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val mensajes: MensajeService = mock()
    private val frases: FraseService = mock()

    private val uid = "uid-001"

    private val mensajeGuardado = Mensaje(
        id = "msg-1",
        uidUsuario = uid,
        texto = "Necesito ayuda, por favor",
        categoria = "Emergencia",
        fechaCreacion = 1_700_000_000_000
    )

    private fun crearViewModel(
        existentes: List<Mensaje> = emptyList(),
        catalogo: List<FraseRapida> = emptyList()
    ): EscribirViewModel {
        mensajes.stub {
            onBlocking { listar(uid) }.thenReturn(Resultado.Exito(existentes))
        }
        frases.stub {
            onBlocking { listar() }.thenReturn(Resultado.Exito(catalogo))
        }
        return EscribirViewModel(uid, mensajes, frases)
    }

    @Test
    fun guardar_conBorradorVacio_noLlamaAlServicio() = runTest {
        val viewModel = crearViewModel()
        viewModel.onBorradorCambia("    ")

        viewModel.guardar()

        assertEquals("Escribe un mensaje antes de guardarlo", viewModel.estado.value.mensajeError)
        verify(mensajes, never()).crear(any())
    }

    @Test
    fun guardar_conTextoValido_creaElMensajeYLoMuestraEnElTablero() = runTest {
        mensajes.stub {
            onBlocking { crear(any()) }.thenReturn(Resultado.Exito(mensajeGuardado))
        }
        val viewModel = crearViewModel()
        viewModel.onBorradorCambia("  Necesito ayuda, por favor  ")
        viewModel.onCategoriaCambia("Emergencia")

        viewModel.guardar()

        val capturado = argumentCaptor<Mensaje>()
        verify(mensajes).crear(capturado.capture())
        assertEquals("Necesito ayuda, por favor", capturado.firstValue.texto)
        assertEquals("Emergencia", capturado.firstValue.categoria)
        assertEquals(uid, capturado.firstValue.uidUsuario)

        val estado = viewModel.estado.value
        assertEquals("Necesito ayuda, por favor", estado.mensajeEnTablero)
        assertTrue(estado.mensajes.contains(mensajeGuardado))
        assertEquals("", estado.borrador)
        assertNull(estado.mensajeError)
    }

    @Test
    fun guardar_cuandoElServicioFalla_conservaElBorrador() = runTest {
        mensajes.stub {
            onBlocking { crear(any()) }.thenReturn(Resultado.Error("Sin conexión"))
        }
        val viewModel = crearViewModel()
        viewModel.onBorradorCambia("Hola")

        viewModel.guardar()

        assertEquals("Sin conexión", viewModel.estado.value.mensajeError)
        assertEquals("Hola", viewModel.estado.value.borrador)
    }

    @Test
    fun editar_cargaElMensajeEnElFormularioYGuardarLoActualiza() = runTest {
        mensajes.stub {
            onBlocking { actualizar(any()) }.thenReturn(Resultado.Exito(Unit))
        }
        val viewModel = crearViewModel(existentes = listOf(mensajeGuardado))
        viewModel.cargarMensajes()

        viewModel.editar(mensajeGuardado)
        assertEquals(mensajeGuardado.id, viewModel.estado.value.idEnEdicion)
        assertEquals(mensajeGuardado.texto, viewModel.estado.value.borrador)

        viewModel.onBorradorCambia("Necesito un intérprete")
        viewModel.guardar()

        val capturado = argumentCaptor<Mensaje>()
        verify(mensajes).actualizar(capturado.capture())
        assertEquals("Necesito un intérprete", capturado.firstValue.texto)
        assertEquals(mensajeGuardado.id, capturado.firstValue.id)
        assertNull(viewModel.estado.value.idEnEdicion)
        verify(mensajes, never()).crear(any())
    }

    @Test
    fun eliminar_quitaElMensajeDeLaLista() = runTest {
        mensajes.stub {
            onBlocking { eliminar(eq(uid), eq(mensajeGuardado.id)) }.thenReturn(Resultado.Exito(Unit))
        }
        val viewModel = crearViewModel(existentes = listOf(mensajeGuardado))
        viewModel.cargarMensajes()
        assertEquals(1, viewModel.estado.value.mensajes.size)

        viewModel.eliminar(mensajeGuardado)

        assertTrue(viewModel.estado.value.mensajes.isEmpty())
        verify(mensajes).eliminar(uid, mensajeGuardado.id)
    }

    @Test
    fun cargarMensajes_cuandoLaLecturaFalla_informaElError() = runTest {
        mensajes.stub {
            onBlocking { listar(uid) }.thenReturn(Resultado.Error("Sin conexión"))
        }
        frases.stub {
            onBlocking { listar() }.thenReturn(Resultado.Exito(emptyList()))
        }
        val viewModel = EscribirViewModel(uid, mensajes, frases)

        viewModel.cargarMensajes()

        assertEquals("Sin conexión", viewModel.estado.value.mensajeError)
    }
}
