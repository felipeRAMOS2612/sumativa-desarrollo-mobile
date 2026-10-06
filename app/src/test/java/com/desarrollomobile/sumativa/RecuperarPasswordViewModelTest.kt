package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.viewmodel.RecuperarPasswordViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify

/**
 * Pruebas unitarias de la view Recuperar contraseña. A diferencia de la entrega
 * anterior, el restablecimiento ya no es una simulación: delega en el envío de correo
 * de Firebase Authentication, por lo que las pruebas verifican que la llamada ocurra
 * solo con un correo válido.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarPasswordViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val autenticacion: AutenticacionService = mock()

    @Test
    fun enviarInstrucciones_conCorreoVacio_noLlamaAFirebase() = runTest {
        val viewModel = RecuperarPasswordViewModel(autenticacion)

        viewModel.enviarInstrucciones()

        assertEquals("Ingresa tu correo electrónico", viewModel.estado.value.mensaje)
        assertFalse(viewModel.estado.value.esExito)
        verify(autenticacion, never()).enviarCorreoDeRecuperacion(any())
    }

    @Test
    fun enviarInstrucciones_conCorreoSinFormatoValido_noLlamaAFirebase() = runTest {
        val viewModel = RecuperarPasswordViewModel(autenticacion)
        viewModel.onCorreoCambia("correo-sin-arroba")

        viewModel.enviarInstrucciones()

        assertEquals("Ingresa un correo electrónico válido", viewModel.estado.value.mensaje)
        verify(autenticacion, never()).enviarCorreoDeRecuperacion(any())
    }

    @Test
    fun enviarInstrucciones_conCorreoRegistrado_confirmaElEnvio() = runTest {
        autenticacion.stub {
            onBlocking { enviarCorreoDeRecuperacion("maria.fernandez@correo.com") }
                .thenReturn(Resultado.Exito(Unit))
        }
        val viewModel = RecuperarPasswordViewModel(autenticacion)
        viewModel.onCorreoCambia("maria.fernandez@correo.com")

        viewModel.enviarInstrucciones()

        assertTrue(viewModel.estado.value.esExito)
        assertEquals(
            "Te enviamos un correo con las instrucciones para restablecer tu contraseña",
            viewModel.estado.value.mensaje
        )
    }

    @Test
    fun enviarInstrucciones_conCorreoDesconocido_muestraElMensajeDelServicio() = runTest {
        autenticacion.stub {
            onBlocking { enviarCorreoDeRecuperacion(any()) }
                .thenReturn(Resultado.Error("No existe una cuenta registrada con ese correo"))
        }
        val viewModel = RecuperarPasswordViewModel(autenticacion)
        viewModel.onCorreoCambia("nadie@correo.com")

        viewModel.enviarInstrucciones()

        assertFalse(viewModel.estado.value.esExito)
        assertEquals(
            "No existe una cuenta registrada con ese correo",
            viewModel.estado.value.mensaje
        )
    }
}
