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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.model.PreferenciaComunicacion
import com.desarrollomobile.sumativa.model.etiqueta
import com.desarrollomobile.sumativa.viewmodel.RegistroViewModel

private val TIPOS_DE_DISCAPACIDAD = listOf(
    "Hipoacusia leve",
    "Hipoacusia moderada",
    "Hipoacusia severa",
    "Sordera prelocutiva",
    "Sordera poslocutiva"
)

/**
 * View de registro de usuario. Crea la cuenta en Firebase Authentication y guarda el
 * perfil de accesibilidad en Realtime Database. La tabla inferior muestra en vivo los
 * usuarios ya registrados en la base de datos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onNavegarALogin: () -> Unit,
    viewModel: RegistroViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var menuTiposAbierto by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Cuéntanos cómo prefieres comunicarte para adaptar la aplicación a ti",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.nombreCompleto,
                onValueChange = viewModel::onNombreCambia,
                label = { Text("Nombre completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::onCorreoCambia,
                label = { Text("Correo electrónico") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.clave,
                onValueChange = viewModel::onClaveCambia,
                label = { Text("Contraseña") },
                supportingText = { Text("Mínimo 6 caracteres") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.confirmacion,
                onValueChange = viewModel::onConfirmacionCambia,
                label = { Text("Confirmar contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = menuTiposAbierto,
                onExpandedChange = { menuTiposAbierto = !menuTiposAbierto }
            ) {
                OutlinedTextField(
                    value = estado.tipoDiscapacidadAuditiva,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de discapacidad auditiva") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuTiposAbierto) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuTiposAbierto,
                    onDismissRequest = { menuTiposAbierto = false }
                ) {
                    TIPOS_DE_DISCAPACIDAD.forEach { tipo ->
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(tipo) },
                            onClick = {
                                viewModel.onTipoDiscapacidadCambia(tipo)
                                menuTiposAbierto = false
                            }
                        )
                    }
                }
            }

            Text("Preferencia de comunicación", fontWeight = FontWeight.SemiBold)
            PreferenciaComunicacion.entries.forEach { preferencia ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = estado.preferenciaComunicacion == preferencia,
                        onClick = { viewModel.onPreferenciaCambia(preferencia) }
                    )
                    Text(preferencia.etiqueta())
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = estado.aceptaTerminos,
                    onCheckedChange = viewModel::onAceptaTerminosCambia
                )
                Text("Acepto los términos y condiciones")
            }

            Button(
                onClick = viewModel::registrar,
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Registrarme")
                }
            }

            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            if (estado.registroExitoso) {
                // No se navega de inmediato: la persona usuaria confirma que su cuenta
                // quedó creada y ve su registro reflejado en la tabla de abajo.
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Tu cuenta quedó creada", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Ya puedes verla en la tabla de usuarios registrados.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                viewModel.consumirRegistroExitoso()
                                onRegistroExitoso()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ir a iniciar sesión")
                        }
                    }
                }
            }

            TextButton(onClick = onNavegarALogin) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }

            HorizontalDivider()

            Text("Usuarios registrados en Firebase", fontWeight = FontWeight.SemiBold)
            if (estado.usuariosRegistrados.isEmpty()) {
                Text(
                    text = if (estado.mensajeTabla == null) {
                        "La tabla de usuarios registrados se mostrará cuando crees tu cuenta: " +
                            "leerla requiere una sesión iniciada."
                    } else {
                        "No fue posible leer la tabla de usuarios: ${estado.mensajeTabla}"
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Nombre", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Correo", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                            Text("Discapacidad", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        estado.usuariosRegistrados.forEach { usuario ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text(usuario.nombreCompleto, modifier = Modifier.weight(1f))
                                Text(usuario.correo, modifier = Modifier.weight(1.4f))
                                Text(usuario.tipoDiscapacidadAuditiva, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
