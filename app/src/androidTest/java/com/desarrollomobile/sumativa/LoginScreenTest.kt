package com.desarrollomobile.sumativa

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.AutenticacionService
import com.desarrollomobile.sumativa.data.service.UsuarioService
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.ui.screens.LoginScreen
import com.desarrollomobile.sumativa.ui.theme.SumativaTheme
import com.desarrollomobile.sumativa.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas instrumentadas de la view Login ejecutadas sobre el dispositivo con
 * Compose Testing (sobre Espresso). Los servicios de Firebase se sustituyen por
 * dobles en memoria para que la prueba sea determinista y no consuma la red.
 */
class LoginScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private val usuarioDePrueba = Usuario(
        uid = "uid-001",
        nombreCompleto = "María Fernández",
        correo = "maria.fernandez@correo.com",
        tipoDiscapacidadAuditiva = "Hipoacusia leve"
    )

    /** Doble de prueba que acepta una única combinación de credenciales. */
    private class AutenticacionFalsa(private val uid: String) : AutenticacionService {
        override suspend fun registrar(correo: String, clave: String) = Resultado.Exito(uid)

        override suspend fun iniciarSesion(correo: String, clave: String): Resultado<String> =
            if (correo == "maria.fernandez@correo.com" && clave == "clave123") {
                Resultado.Exito(uid)
            } else {
                Resultado.Error("Correo o contraseña incorrectos")
            }

        override suspend fun enviarCorreoDeRecuperacion(correo: String) = Resultado.Exito(Unit)

        override fun cerrarSesion() = Unit

        override fun uidActual(): String = uid
    }

    private class UsuariosFalsos(private val usuario: Usuario) : UsuarioService {
        override suspend fun guardarPerfil(usuario: Usuario) = Resultado.Exito(Unit)
        override suspend fun obtenerPerfil(uid: String) = Resultado.Exito(usuario)
        override suspend fun listarUsuarios() = Resultado.Exito(listOf(usuario))
        override suspend fun actualizarPerfil(usuario: Usuario) = Resultado.Exito(Unit)
        override suspend fun eliminarPerfil(uid: String) = Resultado.Exito(Unit)
    }

    private fun montarPantalla(onLoginExitoso: (Usuario) -> Unit = {}) {
        val viewModel = LoginViewModel(
            autenticacion = AutenticacionFalsa(usuarioDePrueba.uid),
            usuarios = UsuariosFalsos(usuarioDePrueba)
        )
        reglaCompose.setContent {
            SumativaTheme {
                LoginScreen(
                    onLoginExitoso = onLoginExitoso,
                    onNavegarARegistro = {},
                    onNavegarARecuperar = {},
                    viewModel = viewModel
                )
            }
        }
    }

    @Test
    fun laPantallaMuestraLosControlesDelFormulario() {
        montarPantalla()

        reglaCompose.onNodeWithContentDescription("Campo de correo electrónico").assertIsDisplayed()
        reglaCompose.onNodeWithContentDescription("Campo de contraseña").assertIsDisplayed()
        reglaCompose.onNodeWithText("Iniciar sesión").assertIsDisplayed()
    }

    @Test
    fun conCamposVacios_muestraElMensajeDeValidacion() {
        montarPantalla()

        reglaCompose.onNodeWithText("Iniciar sesión").performClick()

        reglaCompose.onNodeWithText("Ingresa tu correo y tu contraseña").assertIsDisplayed()
    }

    @Test
    fun conCredencialesIncorrectas_muestraElErrorDeFirebase() {
        montarPantalla()

        reglaCompose.onNodeWithContentDescription("Campo de correo electrónico")
            .performTextInput("desconocido@correo.com")
        reglaCompose.onNodeWithContentDescription("Campo de contraseña")
            .performTextInput("incorrecta")
        reglaCompose.onNodeWithText("Iniciar sesión").performClick()

        reglaCompose.waitForIdle()
        reglaCompose.onNodeWithText("Correo o contraseña incorrectos").assertIsDisplayed()
    }

    @Test
    fun conCredencialesValidas_navegaEntregandoElPerfil() {
        var autenticado: Usuario? = null
        montarPantalla(onLoginExitoso = { autenticado = it })

        reglaCompose.onNodeWithContentDescription("Campo de correo electrónico")
            .performTextInput("maria.fernandez@correo.com")
        reglaCompose.onNodeWithContentDescription("Campo de contraseña")
            .performTextInput("clave123")
        reglaCompose.onNodeWithText("Iniciar sesión").performClick()

        reglaCompose.waitForIdle()
        assertEquals(usuarioDePrueba.uid, autenticado?.uid)
    }

    @Test
    fun elBotonMostrar_revelaLaContrasena() {
        montarPantalla()

        reglaCompose.onNodeWithContentDescription("Campo de contraseña")
            .performTextInput("clave123")
        reglaCompose.onNodeWithText("Mostrar").performClick()

        reglaCompose.onNodeWithText("clave123").assertIsDisplayed()
        reglaCompose.onNodeWithText("Ocultar").assertIsDisplayed()
    }
}
