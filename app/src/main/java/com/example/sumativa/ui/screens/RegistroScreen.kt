package com.example.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sumativa.data.UsuarioRepository
import com.example.sumativa.model.PreferenciaComunicacion
import com.example.sumativa.model.Usuario

private val TIPOS_DISCAPACIDAD_AUDITIVA = listOf(
    "Hipoacusia leve",
    "Hipoacusia moderada",
    "Hipoacusia severa",
    "Sordera total (cofosis)",
    "Sordera prelocutiva",
    "Sordera poslocutiva"
)

private fun etiquetaPreferencia(preferencia: PreferenciaComunicacion): String = when (preferencia) {
    PreferenciaComunicacion.LENGUA_DE_SENAS -> "Lengua de señas"
    PreferenciaComunicacion.TEXTO_ESCRITO -> "Texto escrito"
    PreferenciaComunicacion.LECTURA_LABIAL -> "Lectura labial"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onNavegarALogin: () -> Unit
) {
    var nombreCompleto by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var tipoDiscapacidadExpandido by remember { mutableStateOf(false) }
    var tipoDiscapacidadSeleccionado by remember { mutableStateOf(TIPOS_DISCAPACIDAD_AUDITIVA.first()) }
    var preferenciaSeleccionada by remember { mutableStateOf(PreferenciaComunicacion.LENGUA_DE_SENAS) }
    var aceptaTerminos by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    // Lista reactiva: se actualiza automáticamente al agregar un usuario nuevo.
    val usuariosRegistrados = remember { UsuarioRepository.usuarios }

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
                text = "Crear cuenta",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = nombreCompleto,
                onValueChange = { nombreCompleto = it },
                label = { Text("Nombre completo") },
                placeholder = { Text("Ingresa tu nombre completo") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                placeholder = { Text("Ingresa tu correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                placeholder = { Text("Crea una contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmarPassword,
                onValueChange = { confirmarPassword = it },
                label = { Text("Confirmar contraseña") },
                placeholder = { Text("Repite tu contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = tipoDiscapacidadExpandido,
                onExpandedChange = { tipoDiscapacidadExpandido = it }
            ) {
                OutlinedTextField(
                    value = tipoDiscapacidadSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de discapacidad auditiva") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoDiscapacidadExpandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                DropdownMenu(
                    expanded = tipoDiscapacidadExpandido,
                    onDismissRequest = { tipoDiscapacidadExpandido = false },
                    modifier = Modifier.exposedDropdownSize()
                ) {
                    TIPOS_DISCAPACIDAD_AUDITIVA.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo) },
                            onClick = {
                                tipoDiscapacidadSeleccionado = tipo
                                tipoDiscapacidadExpandido = false
                            }
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "Preferencia de comunicación",
                    style = MaterialTheme.typography.titleSmall
                )
                PreferenciaComunicacion.entries.forEach { preferencia ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = preferenciaSeleccionada == preferencia,
                            onClick = { preferenciaSeleccionada = preferencia }
                        )
                        Text(etiquetaPreferencia(preferencia))
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = aceptaTerminos,
                    onCheckedChange = { aceptaTerminos = it }
                )
                Text("Acepto los términos y condiciones")
            }

            Button(
                onClick = {
                    when {
                        nombreCompleto.isBlank() || correo.isBlank() || password.isBlank() || confirmarPassword.isBlank() -> {
                            mensajeError = "Completa todos los campos"
                            mensajeExito = null
                        }
                        password != confirmarPassword -> {
                            mensajeError = "Las contraseñas no coinciden"
                            mensajeExito = null
                        }
                        UsuarioRepository.existeCorreo(correo) -> {
                            mensajeError = "Ya existe una cuenta con este correo"
                            mensajeExito = null
                        }
                        !aceptaTerminos -> {
                            mensajeError = "Debes aceptar los términos y condiciones"
                            mensajeExito = null
                        }
                        else -> {
                            UsuarioRepository.agregarUsuario(
                                Usuario(
                                    nombreCompleto = nombreCompleto,
                                    correo = correo,
                                    password = password,
                                    tipoDiscapacidadAuditiva = tipoDiscapacidadSeleccionado,
                                    preferenciaComunicacion = preferenciaSeleccionada,
                                    aceptaTerminos = aceptaTerminos
                                )
                            )
                            mensajeError = null
                            mensajeExito = "Cuenta creada correctamente"
                            onRegistroExitoso()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrarse")
            }

            mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }
            mensajeExito?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.primary)
            }

            TextButton(onClick = onNavegarALogin) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }

            HorizontalDivider()

            Text(
                text = "Usuarios registrados",
                style = MaterialTheme.typography.titleMedium
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Nombre", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                Text("Correo", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                Text("Tipo de discapacidad", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            }
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                items(usuariosRegistrados) { usuario ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(usuario.nombreCompleto, modifier = Modifier.weight(1f))
                        Text(usuario.correo, modifier = Modifier.weight(1f))
                        Text(usuario.tipoDiscapacidadAuditiva, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
