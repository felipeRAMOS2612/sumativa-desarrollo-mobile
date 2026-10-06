package com.desarrollomobile.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.viewmodel.RecuperarPasswordViewModel

/**
 * View de recuperación de contraseña. Firebase Authentication envía al correo
 * indicado el enlace para definir una contraseña nueva.
 */
@Composable
fun RecuperarPasswordScreen(
    onNavegarALogin: () -> Unit,
    viewModel: RecuperarPasswordViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Ingresa el correo con el que te registraste y te enviaremos las instrucciones",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::onCorreoCambia,
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::enviarInstrucciones,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Enviar instrucciones")
                }
            }

            estado.mensaje?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = if (estado.esExito) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }

            TextButton(onClick = onNavegarALogin) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}
