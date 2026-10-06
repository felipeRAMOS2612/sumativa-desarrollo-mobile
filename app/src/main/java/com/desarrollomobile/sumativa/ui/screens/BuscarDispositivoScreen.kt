package com.desarrollomobile.sumativa.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.viewmodel.BuscarDispositivoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val FORMATO_DE_FECHA = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("es", "CL"))

/**
 * View BuscarDispositivo. Obtiene por geolocalización la posición actual del teléfono
 * y la registra en Firebase, de modo que quede un historial consultable de dónde
 * estuvo el dispositivo. Solicita el permiso de ubicación en tiempo de ejecución.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarDispositivoScreen(
    uidUsuario: String,
    onVolver: () -> Unit,
    viewModel: BuscarDispositivoViewModel = viewModel(
        factory = BuscarDispositivoViewModel.factoria(uidUsuario, LocalContext.current)
    )
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val solicitarPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { concedidos ->
        if (concedidos.values.any { it }) {
            viewModel.buscarYRegistrar()
        }
    }

    LaunchedEffect(uidUsuario) { viewModel.cargarUbicaciones() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar dispositivo") },
                navigationIcon = {
                    TextButton(onClick = onVolver) { Text("Volver") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Registra dónde está tu teléfono para poder encontrarlo después",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = viewModel::onNombreCambia,
                label = { Text("Nombre del dispositivo") },
                placeholder = { Text(BuscarDispositivoViewModel.NOMBRE_POR_DEFECTO) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Nombre del dispositivo" }
            )

            Button(
                onClick = {
                    solicitarPermiso.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Buscar mi dispositivo")
                }
            }

            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }
            estado.mensajeExito?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider()

            Text(
                text = "Ubicaciones registradas (${estado.ubicaciones.size})",
                fontWeight = FontWeight.SemiBold
            )
            if (estado.ubicaciones.isEmpty()) {
                Text(
                    text = "Todavía no has registrado la ubicación de ningún dispositivo",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            estado.ubicaciones.forEach { dispositivo ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(dispositivo.nombre, fontWeight = FontWeight.SemiBold)
                        Text("Coordenadas: ${dispositivo.coordenadasLegibles()}")
                        Text("Precisión: ${dispositivo.precisionMetros.toInt()} metros")
                        Text(
                            text = "Registrado el ${FORMATO_DE_FECHA.format(Date(dispositivo.fechaRegistro))}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row {
                            TextButton(onClick = { viewModel.eliminar(dispositivo) }) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}
