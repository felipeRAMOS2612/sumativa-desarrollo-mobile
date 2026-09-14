package com.example.sumativa.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sumativa.ui.screens.InicioScreen
import com.example.sumativa.ui.screens.LoginScreen
import com.example.sumativa.ui.screens.RecuperarPasswordScreen
import com.example.sumativa.ui.screens.RegistroScreen

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val INICIO = "inicio"
    const val ARG_CORREO = "correo"
    const val INICIO_CON_CORREO = "$INICIO/{$ARG_CORREO}"

    fun inicioDe(correo: String): String = "$INICIO/${Uri.encode(correo)}"
}

@Composable
fun SumativaNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = { correo ->
                    navController.navigate(Rutas.inicioDe(correo)) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onNavegarARegistro = { navController.navigate(Rutas.REGISTRO) },
                onNavegarARecuperar = { navController.navigate(Rutas.RECUPERAR) }
            )
        }
        composable(
            route = Rutas.INICIO_CON_CORREO,
            arguments = listOf(navArgument(Rutas.ARG_CORREO) { type = NavType.StringType })
        ) { backStackEntry ->
            InicioScreen(
                correoUsuario = backStackEntry.arguments?.getString(Rutas.ARG_CORREO).orEmpty(),
                onCerrarSesion = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
    }
}
