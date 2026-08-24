package com.example.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sumativa.data.UsuarioRepository

@Composable
fun RecuperarPasswordScreen(
    onNavegarALogin: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var mensajeEstado by remember { mutableStateOf<String?>(null) }
    var esExito by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Recuperar contraseña",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Ingresa tu correo registrado y te enviaremos instrucciones para restablecer tu contraseña.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                placeholder = { Text("Ingresa tu correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (UsuarioRepository.existeCorreo(correo)) {
                        esExito = true
                        mensajeEstado = "Hemos enviado las instrucciones a tu correo"
                    } else {
                        esExito = false
                        mensajeEstado = "No encontramos una cuenta con este correo"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar instrucciones")
            }

            mensajeEstado?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = if (esExito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            TextButton(onClick = onNavegarALogin) {
                Text("Volver a iniciar sesión")
            }
        }
    }
}
