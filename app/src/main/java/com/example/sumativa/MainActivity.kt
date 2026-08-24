package com.example.sumativa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sumativa.navigation.SumativaNavHost
import com.example.sumativa.ui.theme.SumativaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SumativaTheme {
                SumativaNavHost()
            }
        }
    }
}
