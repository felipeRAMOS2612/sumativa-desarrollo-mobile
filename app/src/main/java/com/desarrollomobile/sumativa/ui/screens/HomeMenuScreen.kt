package com.desarrollomobile.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.desarrollomobile.sumativa.model.Usuario
import com.desarrollomobile.sumativa.model.etiqueta

/** Opción del menú principal: un destino de la app con su descripción accesible. */
private data class OpcionDeMenu(
    val titulo: String,
    val descripcion: String,
    val alAbrir: () -> Unit
)

/**
 * View HomeMenú: punto de entrada posterior al login. Presenta en tarjetas grandes
 * los tres módulos de comunicación de la app y el tablero de mensajes heredado de la
 * entrega anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeMenuScreen(
    usuario: Usuario,
    onAbrirEscribir: () -> Unit,
    onAbrirHablar: () -> Unit,
    onAbrirBuscarDispositivo: () -> Unit,
    onAbrirTablero: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val opciones = listOf(
        OpcionDeMenu(
            titulo = "Escribir",
            descripcion = "Redacta un mensaje, guárdalo en tu cuenta y muéstralo en pantalla grande",
            alAbrir = onAbrirEscribir
        ),
        OpcionDeMenu(
            titulo = "Hablar",
            descripcion = "Convierte tu texto en voz para que la otra persona te escuche",
            alAbrir = onAbrirHablar
        ),
        OpcionDeMenu(
            titulo = "Buscar dispositivo",
            descripcion = "Registra la ubicación actual de tu teléfono y consúltala después",
            alAbrir = onAbrirBuscarDispositivo
        ),
        OpcionDeMenu(
            titulo = "Tablero de frases",
            descripcion = "Frases rápidas por categoría y opciones de accesibilidad",
            alAbrir = onAbrirTablero
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Menú principal") },
                actions = {
                    TextButton(onClick = onCerrarSesion) {
                        Text("Cerrar sesión")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Hola, ${usuario.nombreCompleto.ifBlank { usuario.correo }}",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Preferencia de comunicación: ${usuario.preferenciaComunicacion.etiqueta()}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (usuario.tipoDiscapacidadAuditiva.isNotBlank()) {
                Text(
                    text = "Tipo de discapacidad auditiva: ${usuario.tipoDiscapacidadAuditiva}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            opciones.forEach { opcion ->
                Card(
                    onClick = opcion.alAbrir,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Abrir ${opcion.titulo}" }
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = opcion.titulo,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = opcion.descripcion,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
