package com.example.sumativa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sumativa.data.FraseRepository
import com.example.sumativa.data.UsuarioRepository
import com.example.sumativa.model.FraseRapida
import com.example.sumativa.model.PreferenciaComunicacion
import com.example.sumativa.model.etiqueta

private const val MENSAJE_INICIAL = "Escribe o elige una frase para mostrarla aquí"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    correoUsuario: String,
    onCerrarSesion: () -> Unit
) {
    val usuario = remember(correoUsuario) { UsuarioRepository.buscarPorCorreo(correoUsuario) }

    var mensajeEnPantalla by remember { mutableStateOf(MENSAJE_INICIAL) }
    var borrador by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf(FraseRepository.CATEGORIA_TODAS) }
    var menuCategoriasAbierto by remember { mutableStateOf(false) }
    var modoActivo by remember {
        mutableStateOf(usuario?.preferenciaComunicacion ?: PreferenciaComunicacion.TEXTO_ESCRITO)
    }
    var textoGrande by remember { mutableStateOf(true) }
    var altoContraste by remember { mutableStateOf(false) }
    var avisoVibracion by remember { mutableStateOf(false) }

    val categorias = remember { FraseRepository.categorias() }
    val frasesVisibles = FraseRepository.filtrarPorCategoria(categoriaSeleccionada)

    val publicar: (String) -> Unit = { texto ->
        val limpio = texto.trim()
        if (limpio.isNotEmpty()) {
            mensajeEnPantalla = limpio
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio") },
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
            SaludoUsuario(
                nombre = usuario?.nombreCompleto ?: "Invitado",
                correo = correoUsuario,
                tipoDiscapacidad = usuario?.tipoDiscapacidadAuditiva ?: "No informado"
            )

            TableroMensaje(
                mensaje = mensajeEnPantalla,
                textoGrande = textoGrande,
                altoContraste = altoContraste
            )

            Text("Escribe tu mensaje", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = borrador,
                onValueChange = { borrador = it },
                label = { Text("Mensaje") },
                placeholder = { Text("Escribe lo que quieres comunicar") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        publicar(borrador)
                        borrador = ""
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Mostrar mensaje")
                }
                OutlinedButton(
                    onClick = { borrador = "" },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Limpiar")
                }
            }

            Text("Frases rápidas", style = MaterialTheme.typography.titleMedium)

            ExposedDropdownMenuBox(
                expanded = menuCategoriasAbierto,
                onExpandedChange = { menuCategoriasAbierto = !menuCategoriasAbierto }
            ) {
                OutlinedTextField(
                    value = categoriaSeleccionada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoriasAbierto) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                DropdownMenu(
                    expanded = menuCategoriasAbierto,
                    onDismissRequest = { menuCategoriasAbierto = false },
                    modifier = Modifier.exposedDropdownSize()
                ) {
                    categorias.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                categoriaSeleccionada = categoria
                                menuCategoriasAbierto = false
                            }
                        )
                    }
                }
            }

            GrillaDeFrases(
                frases = frasesVisibles,
                onFraseSeleccionada = { publicar(it.texto) }
            )

            Text("Modo de comunicación", style = MaterialTheme.typography.titleMedium)

            PreferenciaComunicacion.entries.forEach { preferencia ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = modoActivo == preferencia,
                        onClick = { modoActivo = preferencia }
                    )
                    Text(preferencia.etiqueta())
                }
            }

            Text("Opciones de accesibilidad", style = MaterialTheme.typography.titleMedium)

            OpcionAccesibilidad("Texto grande en el tablero", textoGrande) { textoGrande = it }
            OpcionAccesibilidad("Alto contraste", altoContraste) { altoContraste = it }
            OpcionAccesibilidad("Aviso por vibración", avisoVibracion) { avisoVibracion = it }
        }
    }
}

@Composable
private fun SaludoUsuario(nombre: String, correo: String, tipoDiscapacidad: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Hola, $nombre", style = MaterialTheme.typography.headlineSmall)
            Text(correo, style = MaterialTheme.typography.bodyMedium)
            Text("Tipo de discapacidad auditiva: $tipoDiscapacidad", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun TableroMensaje(mensaje: String, textoGrande: Boolean, altoContraste: Boolean) {
    val colores = if (altoContraste) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.surface
        )
    } else {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }

    Card(colors = colores, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = mensaje,
            fontSize = if (textoGrande) 32.sp else 20.sp,
            lineHeight = if (textoGrande) 40.sp else 28.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}

@Composable
private fun GrillaDeFrases(frases: List<FraseRapida>, onFraseSeleccionada: (FraseRapida) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        frases.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { frase ->
                    OutlinedButton(
                        onClick = { onFraseSeleccionada(frase) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(frase.texto, textAlign = TextAlign.Center)
                    }
                }
                if (fila.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun OpcionAccesibilidad(etiqueta: String, activa: Boolean, onCambio: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = activa, onCheckedChange = onCambio)
        Text(etiqueta)
    }
}
