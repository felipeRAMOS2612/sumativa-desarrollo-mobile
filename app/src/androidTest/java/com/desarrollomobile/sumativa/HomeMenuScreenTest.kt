package com.desarrollomobile.sumativa

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.desarrollomobile.sumativa.model.PreferenciaComunicacion
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.ui.screens.HomeMenuScreen
import com.desarrollomobile.sumativa.ui.theme.SumativaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas instrumentadas del menú principal. Verifican que las cuatro vías de
 * comunicación estén accesibles y que cada tarjeta navegue a su módulo.
 */
class HomeMenuScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private val usuario = Usuario(
        uid = "uid-001",
        nombreCompleto = "Carlos Ramírez",
        correo = "carlos.ramirez@correo.com",
        tipoDiscapacidadAuditiva = "Hipoacusia moderada",
        preferenciaComunicacion = PreferenciaComunicacion.LECTURA_LABIAL
    )

    @Test
    fun muestraElSaludoYLosDatosDeAccesibilidadDelUsuario() {
        reglaCompose.setContent {
            SumativaTheme {
                HomeMenuScreen(usuario, {}, {}, {}, {}, {})
            }
        }

        reglaCompose.onNodeWithText("Hola, Carlos Ramírez").assertIsDisplayed()
        reglaCompose.onNodeWithText("Preferencia de comunicación: Lectura labial").assertIsDisplayed()
        reglaCompose.onNodeWithText("Tipo de discapacidad auditiva: Hipoacusia moderada")
            .assertIsDisplayed()
    }

    @Test
    fun ofreceLosCuatroModulosDeComunicacion() {
        reglaCompose.setContent {
            SumativaTheme {
                HomeMenuScreen(usuario, {}, {}, {}, {}, {})
            }
        }

        listOf("Escribir", "Hablar", "Buscar dispositivo", "Tablero de frases").forEach { modulo ->
            reglaCompose.onNodeWithContentDescription("Abrir $modulo").assertIsDisplayed()
        }
    }

    @Test
    fun alPulsarUnaTarjeta_abreElModuloCorrespondiente() {
        var abrioEscribir = false
        var abrioHablar = false
        var abrioBuscar = false
        reglaCompose.setContent {
            SumativaTheme {
                HomeMenuScreen(
                    usuario = usuario,
                    onAbrirEscribir = { abrioEscribir = true },
                    onAbrirHablar = { abrioHablar = true },
                    onAbrirBuscarDispositivo = { abrioBuscar = true },
                    onAbrirTablero = {},
                    onCerrarSesion = {}
                )
            }
        }

        reglaCompose.onNodeWithContentDescription("Abrir Escribir").performClick()
        reglaCompose.onNodeWithContentDescription("Abrir Hablar").performClick()
        reglaCompose.onNodeWithContentDescription("Abrir Buscar dispositivo").performClick()

        assertTrue(abrioEscribir)
        assertTrue(abrioHablar)
        assertTrue(abrioBuscar)
    }

    @Test
    fun elBotonDeCerrarSesion_notificaALaNavegacion() {
        var cerro = false
        reglaCompose.setContent {
            SumativaTheme {
                HomeMenuScreen(usuario, {}, {}, {}, {}, onCerrarSesion = { cerro = true })
            }
        }

        reglaCompose.onNodeWithText("Cerrar sesión").performClick()

        assertTrue(cerro)
    }
}
