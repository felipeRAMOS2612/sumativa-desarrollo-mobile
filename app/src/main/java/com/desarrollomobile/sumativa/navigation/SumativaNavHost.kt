package com.desarrollomobile.sumativa.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.ui.screens.BuscarDispositivoScreen
import com.desarrollomobile.sumativa.ui.screens.EscribirScreen
import com.desarrollomobile.sumativa.ui.screens.HablarScreen
import com.desarrollomobile.sumativa.ui.screens.HomeMenuScreen
import com.desarrollomobile.sumativa.ui.screens.InicioScreen
import com.desarrollomobile.sumativa.ui.screens.LoginScreen
import com.desarrollomobile.sumativa.ui.screens.RecuperarPasswordScreen
import com.desarrollomobile.sumativa.ui.screens.RegistroScreen
import com.desarrollomobile.sumativa.viewmodel.SesionViewModel

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val HOME_MENU = "homeMenu"
    const val ESCRIBIR = "escribir"
    const val HABLAR = "hablar"
    const val BUSCAR_DISPOSITIVO = "buscarDispositivo"
    const val INICIO = "inicio"
}

/**
 * Grafo de navegación de la aplicación. El perfil autenticado vive en
 * [SesionViewModel], de modo que las views posteriores al login comparten los datos
 * de accesibilidad sin volver a consultarlos en Firebase.
 */
@Composable
fun SumativaNavHost(
    navController: NavHostController = rememberNavController(),
    sesionViewModel: SesionViewModel
) {
    val usuarioActual by sesionViewModel.usuarioActual.collectAsStateWithLifecycle()
    val restaurandoSesion by sesionViewModel.restaurandoSesion.collectAsStateWithLifecycle()

    // Mientras se consulta si Firebase mantiene una sesion abierta no se compone el
    // grafo, para no mostrar el Login y saltar de inmediato al menu.
    if (restaurandoSesion) {
        PantallaDeCarga()
        return
    }

    // El destino inicial se decide una sola vez, cuando ya se sabe si hay sesion.
    val destinoInicial = if (usuarioActual != null) Rutas.HOME_MENU else Rutas.LOGIN

    val volverAlLogin: () -> Unit = {
        sesionViewModel.cerrarSesion()
        navController.navigate(Rutas.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = destinoInicial) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = { usuario ->
                    sesionViewModel.abrirSesion(usuario)
                    navController.navigate(Rutas.HOME_MENU) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onNavegarARegistro = { navController.navigate(Rutas.REGISTRO) },
                onNavegarARecuperar = { navController.navigate(Rutas.RECUPERAR) }
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(
                onRegistroExitoso = { navController.popBackStack(Rutas.LOGIN, inclusive = false) },
                onNavegarALogin = { navController.popBackStack(Rutas.LOGIN, inclusive = false) }
            )
        }

        composable(Rutas.RECUPERAR) {
            RecuperarPasswordScreen(
                onNavegarALogin = { navController.popBackStack(Rutas.LOGIN, inclusive = false) }
            )
        }

        composable(Rutas.HOME_MENU) {
            ConSesionActiva(usuarioActual, volverAlLogin) { usuario ->
                HomeMenuScreen(
                    usuario = usuario,
                    onAbrirEscribir = { navController.navigate(Rutas.ESCRIBIR) },
                    onAbrirHablar = { navController.navigate(Rutas.HABLAR) },
                    onAbrirBuscarDispositivo = { navController.navigate(Rutas.BUSCAR_DISPOSITIVO) },
                    onAbrirTablero = { navController.navigate(Rutas.INICIO) },
                    onCerrarSesion = volverAlLogin
                )
            }
        }

        composable(Rutas.ESCRIBIR) {
            ConSesionActiva(usuarioActual, volverAlLogin) { usuario ->
                EscribirScreen(
                    uidUsuario = usuario.uid,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.HABLAR) {
            ConSesionActiva(usuarioActual, volverAlLogin) { usuario ->
                HablarScreen(
                    uidUsuario = usuario.uid,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.BUSCAR_DISPOSITIVO) {
            ConSesionActiva(usuarioActual, volverAlLogin) { usuario ->
                BuscarDispositivoScreen(
                    uidUsuario = usuario.uid,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.INICIO) {
            ConSesionActiva(usuarioActual, volverAlLogin) { usuario ->
                InicioScreen(
                    usuario = usuario,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}

/** Indicador mostrado mientras se restaura la sesion guardada por Firebase. */
@Composable
private fun PantallaDeCarga() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Protege las views que exigen autenticación: si la sesión se perdió, devuelve a la
 * persona usuaria al Login en lugar de dibujar una pantalla sin datos.
 */
@Composable
private fun ConSesionActiva(
    usuario: Usuario?,
    alPerderLaSesion: () -> Unit,
    contenido: @Composable (Usuario) -> Unit
) {
    if (usuario == null) {
        androidx.compose.runtime.LaunchedEffect(Unit) { alPerderLaSesion() }
    } else {
        contenido(usuario)
    }
}
