package com.example.sumativa.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sumativa.ui.screens.InicioScreen
import com.example.sumativa.ui.screens.LoginScreen
import com.example.sumativa.ui.screens.RecuperarPasswordScreen
import com.example.sumativa.ui.screens.RegistroScreen

// Rutas de navegación de la app.
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val INICIO = "inicio"
}

@Composable
fun SumativaNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onNavegarARegistro = { navController.navigate(Rutas.REGISTRO) },
                onNavegarARecuperar = { navController.navigate(Rutas.RECUPERAR) }
            )
        }
        composable(Rutas.INICIO) {
            InicioScreen()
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
