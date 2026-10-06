package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.PreferenciaComunicacion
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.viewmodel.RegistroViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify

/**
 * Pruebas unitarias de las validaciones y del alta de usuarios de la view Registro.
 * Verifican que el perfil solo llegue a la base de datos cuando el formulario es
 * válido y que el uid entregado por Firebase Authentication se propague al perfil.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val autenticacion: AutenticacionService = mock()
    private val usuarios: UsuarioService = mock()

    private fun crearViewModelConFormularioValido(): RegistroViewModel {
        usuarios.stub {
            onBlocking { listarUsuarios() }.thenReturn(Resultado.Exito(emptyList()))
            onBlocking { guardarPerfil(any()) }.thenReturn(Resultado.Exito(Unit))
        }
        return RegistroViewModel(autenticacion, usuarios).apply {
            onNombreCambia("Carlos Ramírez")
            onCorreoCambia("carlos.ramirez@correo.com")
            onClaveCambia("clave123")
            onConfirmacionCambia("clave123")
            onTipoDiscapacidadCambia("Hipoacusia moderada")
            onPreferenciaCambia(PreferenciaComunicacion.TEXTO_ESCRITO)
            onAceptaTerminosCambia(true)
        }
    }

    @Test
    fun registrar_conCamposVacios_noLlamaAFirebase() = runTest {
        val viewModel = RegistroViewModel(autenticacion, usuarios)

        viewModel.registrar()

        assertEquals(
            "Completa todos los campos del formulario",
            viewModel.estado.value.mensajeError
        )
        verify(autenticacion, never()).registrar(any(), any())
    }

    @Test
    fun registrar_conContrasenasDistintas_informaElErrorYNoRegistra() = runTest {
        val viewModel = crearViewModelConFormularioValido()
        viewModel.onConfirmacionCambia("otra-clave")

        viewModel.registrar()

        assertEquals("Las contraseñas no coinciden", viewModel.estado.value.mensajeError)
        verify(autenticacion, never()).registrar(any(), any())
    }

    @Test
    fun registrar_sinAceptarTerminos_informaElErrorYNoRegistra() = runTest {
        val viewModel = crearViewModelConFormularioValido()
        viewModel.onAceptaTerminosCambia(false)

        viewModel.registrar()

        assertEquals(
            "Debes aceptar los términos y condiciones",
            viewModel.estado.value.mensajeError
        )
        verify(autenticacion, never()).registrar(any(), any())
    }

    @Test
    fun registrar_conFormularioValido_guardaElPerfilConElUidDeFirebase() = runTest {
        autenticacion.stub {
            onBlocking { registrar("carlos.ramirez@correo.com", "clave123") }
                .thenReturn(Resultado.Exito("uid-nuevo"))
        }
        val viewModel = crearViewModelConFormularioValido()

        viewModel.registrar()

        val capturado = argumentCaptor<Usuario>()
        verify(usuarios).guardarPerfil(capturado.capture())
        val perfil = capturado.firstValue
        assertEquals("uid-nuevo", perfil.uid)
        assertEquals("carlos.ramirez@correo.com", perfil.correo)
        assertEquals("Carlos Ramírez", perfil.nombreCompleto)
        assertTrue(perfil.aceptaTerminos)
        assertTrue(viewModel.estado.value.registroExitoso)
    }

    @Test
    fun registrar_cuandoFirebaseRechazaLaCuenta_noGuardaElPerfil() = runTest {
        autenticacion.stub {
            onBlocking { registrar(any(), any()) }
                .thenReturn(Resultado.Error("El correo ingresado ya está registrado"))
        }
        val viewModel = crearViewModelConFormularioValido()

        viewModel.registrar()

        assertEquals(
            "El correo ingresado ya está registrado",
            viewModel.estado.value.mensajeError
        )
        assertFalse(viewModel.estado.value.registroExitoso)
        verify(usuarios, never()).guardarPerfil(any())
    }

    @Test
    fun alCrearElViewModel_noSeConsultaLaTablaDeUsuarios() = runTest {
        RegistroViewModel(autenticacion, usuarios)

        // La pantalla de Registro se abre sin sesion iniciada: leer la tabla en ese
        // momento provoca un error de permisos y expone datos de otras personas
        // cuando el SDK responde desde su cache local.
        verify(usuarios, never()).listarUsuarios()
    }

    @Test
    fun cargarUsuarios_sinSesion_noContaminaElMensajeDelFormulario() = runTest {
        usuarios.stub {
            onBlocking { listarUsuarios() }.thenReturn(Resultado.Error("Permission denied"))
        }
        val viewModel = RegistroViewModel(autenticacion, usuarios)

        viewModel.cargarUsuarios()

        val estado = viewModel.estado.value
        assertNull(estado.mensajeError)
        assertEquals("Permission denied", estado.mensajeTabla)
        assertTrue(estado.usuariosRegistrados.isEmpty())
    }

    @Test
    fun cargarUsuarios_exponeLaTablaDeUsuariosRegistrados() = runTest {
        val registrados = listOf(
            Usuario(uid = "uid-1", nombreCompleto = "Ana", correo = "ana@correo.com"),
            Usuario(uid = "uid-2", nombreCompleto = "Beto", correo = "beto@correo.com")
        )
        usuarios.stub {
            onBlocking { listarUsuarios() }.thenReturn(Resultado.Exito(registrados))
        }
        val viewModel = RegistroViewModel(autenticacion, usuarios)

        viewModel.cargarUsuarios()

        assertEquals(registrados, viewModel.estado.value.usuariosRegistrados)
    }
}
