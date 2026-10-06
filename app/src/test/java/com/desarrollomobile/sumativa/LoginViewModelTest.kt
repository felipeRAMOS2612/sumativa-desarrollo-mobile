package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.viewmodel.LoginViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify

/**
 * Pruebas unitarias del flujo de autenticación de la view Login. El servicio de
 * Firebase se reemplaza por un doble de prueba creado con Mockito, de modo que las
 * pruebas no dependen de la red ni de una cuenta real.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val autenticacion: AutenticacionService = mock()
    private val usuarios: UsuarioService = mock()

    private val usuarioDePrueba = Usuario(
        uid = "uid-001",
        nombreCompleto = "María Fernández",
        correo = "maria.fernandez@correo.com",
        tipoDiscapacidadAuditiva = "Hipoacusia leve",
        aceptaTerminos = true
    )

    private fun crearViewModel() = LoginViewModel(autenticacion, usuarios)

    @Test
    fun iniciarSesion_conCamposVacios_noLlamaAlServicioYMuestraError() = runTest {
        val viewModel = crearViewModel()

        viewModel.iniciarSesion()

        assertEquals("Ingresa tu correo y tu contraseña", viewModel.estado.value.mensajeError)
        verify(autenticacion, never()).iniciarSesion(any(), any())
    }

    @Test
    fun iniciarSesion_conCredencialesValidas_exponeElPerfilAutenticado() = runTest {
        autenticacion.stub {
            onBlocking { iniciarSesion(usuarioDePrueba.correo, "clave123") }
                .thenReturn(Resultado.Exito(usuarioDePrueba.uid))
        }
        usuarios.stub {
            onBlocking { obtenerPerfil(usuarioDePrueba.uid) }
                .thenReturn(Resultado.Exito(usuarioDePrueba))
        }
        val viewModel = crearViewModel()
        viewModel.onCorreoCambia(usuarioDePrueba.correo)
        viewModel.onClaveCambia("clave123")

        viewModel.iniciarSesion()

        val estado = viewModel.estado.value
        assertNotNull(estado.usuarioAutenticado)
        assertEquals(usuarioDePrueba.uid, estado.usuarioAutenticado?.uid)
        assertNull(estado.mensajeError)
        assertFalse(estado.cargando)
    }

    @Test
    fun iniciarSesion_conCredencialesInvalidas_muestraElMensajeDelServicio() = runTest {
        autenticacion.stub {
            onBlocking { iniciarSesion(any(), any()) }
                .thenReturn(Resultado.Error("Correo o contraseña incorrectos"))
        }
        val viewModel = crearViewModel()
        viewModel.onCorreoCambia("desconocido@correo.com")
        viewModel.onClaveCambia("incorrecta")

        viewModel.iniciarSesion()

        assertEquals("Correo o contraseña incorrectos", viewModel.estado.value.mensajeError)
        assertNull(viewModel.estado.value.usuarioAutenticado)
    }

    @Test
    fun iniciarSesion_cuandoNoExisteElPerfil_construyeUnoConElCorreoAutenticado() = runTest {
        autenticacion.stub {
            onBlocking { iniciarSesion(any(), any()) }.thenReturn(Resultado.Exito("uid-sin-perfil"))
        }
        usuarios.stub {
            onBlocking { obtenerPerfil("uid-sin-perfil") }.thenReturn(Resultado.Exito(null))
        }
        val viewModel = crearViewModel()
        viewModel.onCorreoCambia("nuevo@correo.com")
        viewModel.onClaveCambia("clave123")

        viewModel.iniciarSesion()

        val autenticado = viewModel.estado.value.usuarioAutenticado
        assertNotNull(autenticado)
        assertEquals("uid-sin-perfil", autenticado?.uid)
        assertEquals("nuevo@correo.com", autenticado?.correo)
    }

    @Test
    fun onMostrarClaveCambia_alternaLaVisibilidadDeLaContrasena() {
        val viewModel = crearViewModel()

        assertFalse(viewModel.estado.value.mostrarClave)
        viewModel.onMostrarClaveCambia()

        assertEquals(true, viewModel.estado.value.mostrarClave)
    }
}
