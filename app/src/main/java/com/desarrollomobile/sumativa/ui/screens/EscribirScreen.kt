package com.desarrollomobile.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.model.Mensaje
import com.desarrollomobile.sumativa.provider.MensajeDestacadoProvider
import com.desarrollomobile.sumativa.viewmodel.TABLERO_VACIO
import com.desarrollomobile.sumativa.widget.MensajeWidgetProvider
import com.desarrollomobile.sumativa.viewmodel.EscribirViewModel

private val CATEGORIAS_DE_MENSAJE = listOf(
    Mensaje.CATEGORIA_POR_DEFECTO,
    "Emergencia",
    "Trámites",
    "Presentación",
    "Cortesía"
)

/**
 * View Escribir. Resuelve el CRUD completo de mensajes sobre Firebase Realtime
 * Database: la persona usuaria redacta, guarda, edita, marca como favorito y elimina
 * los mensajes que utiliza para comunicarse, y los proyecta en un tablero de gran
 * tamaño para que su interlocutor los lea.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscribirScreen(
    uidUsuario: String,
    onVolver: () -> Unit,
    viewModel: EscribirViewModel = viewModel(factory = EscribirViewModel.factoria(uidUsuario))
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var menuCategoriasAbierto by remember { mutableStateOf(false) }

    LaunchedEffect(uidUsuario) {
        viewModel.cargarMensajes()
        viewModel.cargarFrases()
    }

    // Cada mensaje publicado en el tablero viaja al content provider y desde ahí al
    // widget de la pantalla de inicio.
    LaunchedEffect(estado.mensajeEnTablero) {
        if (estado.mensajeEnTablero != TABLERO_VACIO) {
            MensajeDestacadoProvider.publicarMensaje(contexto, estado.mensajeEnTablero)
            MensajeWidgetProvider.refrescar(contexto)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escribir") },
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
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp)
                    .semantics { contentDescription = "Tablero de mensajes" }
            ) {
                Text(
                    text = estado.mensajeEnTablero,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }

            OutlinedTextField(
                value = estado.borrador,
                onValueChange = viewModel::onBorradorCambia,
                label = { Text("Tu mensaje") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Campo de redacción del mensaje" }
            )

            ExposedDropdownMenuBox(
                expanded = menuCategoriasAbierto,
                onExpandedChange = { menuCategoriasAbierto = !menuCategoriasAbierto }
            ) {
                OutlinedTextField(
                    value = estado.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(menuCategoriasAbierto)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuCategoriasAbierto,
                    onDismissRequest = { menuCategoriasAbierto = false }
                ) {
                    CATEGORIAS_DE_MENSAJE.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                viewModel.onCategoriaCambia(categoria)
                                menuCategoriasAbierto = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = viewModel::guardar,
                    enabled = !estado.cargando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (estado.idEnEdicion == null) "Guardar" else "Actualizar")
                }
                OutlinedButton(
                    onClick = viewModel::cancelarEdicion,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (estado.idEnEdicion == null) "Limpiar" else "Cancelar")
                }
            }

            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            if (estado.frases.isNotEmpty()) {
                Text("Frases rápidas", fontWeight = FontWeight.SemiBold)
                estado.frases.chunked(2).forEach { fila ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        fila.forEach { frase ->
                            OutlinedButton(
                                onClick = { viewModel.seleccionarFrase(frase) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(frase.texto, textAlign = TextAlign.Center)
                            }
                        }
                        if (fila.size == 1) {
                            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Mis mensajes guardados (${estado.mensajes.size})",
                fontWeight = FontWeight.SemiBold
            )
            if (estado.mensajes.isEmpty()) {
                Text(
                    text = "Todavía no has guardado mensajes en tu cuenta",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            estado.mensajes.forEach { mensaje ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(mensaje.texto, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = mensaje.categoria,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { viewModel.mostrarEnTablero(mensaje) }) {
                                Text("Mostrar")
                            }
                            TextButton(onClick = { viewModel.editar(mensaje) }) {
                                Text("Editar")
                            }
                            TextButton(onClick = { viewModel.alternarFavorito(mensaje) }) {
                                Text(if (mensaje.favorito) "Quitar favorito" else "Favorito")
                            }
                            TextButton(onClick = { viewModel.eliminar(mensaje) }) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}
