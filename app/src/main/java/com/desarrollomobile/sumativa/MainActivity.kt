package com.desarrollomobile.sumativa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.desarrollomobile.sumativa.data.firebase.FirebaseFraseService
import com.desarrollomobile.sumativa.navigation.SumativaNavHost
import com.desarrollomobile.sumativa.ui.theme.SumativaTheme
import com.desarrollomobile.sumativa.viewmodel.SesionViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val sesionViewModel: SesionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // La primera ejecución deja el catálogo de frases disponible en la base de
        // datos para todas las personas usuarias de la aplicación.
        lifecycleScope.launch { FirebaseFraseService().sembrarCatalogoSiEstaVacio() }

        setContent {
            SumativaTheme {
                SumativaNavHost(sesionViewModel = sesionViewModel)
            }
        }
    }
}
