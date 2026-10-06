package com.desarrollomobile.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.viewmodel.LoginViewModel

/**
 * View de inicio de sesión. Las credenciales se validan contra Firebase
 * Authentication y, al autenticarse, el perfil recuperado desde Realtime Database
 * viaja al menú principal.
 */
@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onNavegarARegistro: () -> Unit,
    onNavegarARecuperar: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.usuarioAutenticado) {
        estado.usuarioAutenticado?.let { usuario ->
            viewModel.consumirUsuarioAutenticado()
            onLoginExitoso(usuario)
        }
    }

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
                text = "Sumativa",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Inicia sesión para continuar",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::onCorreoCambia,
                label = { Text("Correo electrónico") },
                placeholder = { Text("Ingresa tu correo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Campo de correo electrónico" }
            )

            OutlinedTextField(
                value = estado.clave,
                onValueChange = viewModel::onClaveCambia,
                label = { Text("Contraseña") },
                placeholder = { Text("Ingresa tu contraseña") },
                singleLine = true,
                visualTransformation = if (estado.mostrarClave) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    TextButton(onClick = viewModel::onMostrarClaveCambia) {
                        Text(if (estado.mostrarClave) "Ocultar" else "Mostrar")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Campo de contraseña" }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = estado.recordarCorreo,
                    onCheckedChange = viewModel::onRecordarCorreoCambia
                )
                Text("Recordar mi correo")
            }

            Button(
                onClick = viewModel::iniciarSesion,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Iniciar sesión")
                }
            }

            estado.mensajeError?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            TextButton(onClick = onNavegarARecuperar) {
                Text("¿Olvidaste tu contraseña?")
            }

            TextButton(onClick = onNavegarARegistro) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}
