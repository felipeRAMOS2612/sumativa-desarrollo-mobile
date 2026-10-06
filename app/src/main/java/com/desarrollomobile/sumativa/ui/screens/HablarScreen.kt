package com.desarrollomobile.sumativa.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.desarrollomobile.sumativa.viewmodel.HablarViewModel
import java.util.Locale

/**
 * View Hablar. Usa el motor de síntesis de voz del dispositivo (TextToSpeech) para
 * que el texto escrito por la persona con discapacidad auditiva se reproduzca en voz
 * alta y su interlocutor pueda escucharlo. Cada reproducción queda registrada en
 * Firebase como historial reutilizable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HablarScreen(
    uidUsuario: String,
    onVolver: () -> Unit,
    viewModel: HablarViewModel = viewModel(factory = HablarViewModel.factoria(uidUsuario))
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var menuCategoriasAbierto by remember { mutableStateOf(false) }
    var estadoMotorDeVoz by remember { mutableStateOf(EstadoMotorDeVoz.PREPARANDO) }
    var vozEnEspanolDisponible by remember { mutableStateOf(true) }

    // El motor de voz se crea junto con la pantalla y se libera al abandonarla,
    // para no dejar el servicio del sistema tomado en segundo plano.
    val motorDeVoz = remember {
        val contenedor = arrayOfNulls<TextToSpeech>(1)
        contenedor[0] = TextToSpeech(contexto) { resultado ->
            if (resultado != TextToSpeech.SUCCESS) {
                // Sin motor de voz instalado o configurado la view no puede hablar:
                // se informa en pantalla en lugar de dejar el botón inerte.
                estadoMotorDeVoz = EstadoMotorDeVoz.NO_DISPONIBLE
                return@TextToSpeech
            }
            val idioma = contenedor[0]?.setLanguage(Locale("es", "CL"))
            vozEnEspanolDisponible = idioma != TextToSpeech.LANG_MISSING_DATA &&
                idioma != TextToSpeech.LANG_NOT_SUPPORTED
            estadoMotorDeVoz = EstadoMotorDeVoz.LISTO
        }
        requireNotNull(contenedor[0])
    }
    val motorListo = estadoMotorDeVoz == EstadoMotorDeVoz.LISTO

    DisposableEffect(Unit) {
        onDispose {
            motorDeVoz.stop()
            motorDeVoz.shutdown()
        }
    }

    LaunchedEffect(uidUsuario) {
        viewModel.cargarFrases()
        viewModel.cargarHistorial()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hablar") },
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
                text = "Escribe lo que quieres decir y la aplicación lo dirá en voz alta",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.texto,
                onValueChange = viewModel::onTextoCambia,
                label = { Text("Texto a reproducir") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Campo de texto para reproducir en voz alta" }
            )

            Text("Velocidad de la voz: ${"%.1f".format(estado.velocidad)}")
            Slider(
                value = estado.velocidad,
                onValueChange = viewModel::onVelocidadCambia,
                valueRange = 0.5f..1.5f
            )

            Text("Tono de la voz: ${"%.1f".format(estado.tono)}")
            Slider(
                value = estado.tono,
                onValueChange = viewModel::onTonoCambia,
                valueRange = 0.5f..1.5f
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        motorDeVoz.setSpeechRate(estado.velocidad)
                        motorDeVoz.setPitch(estado.tono)
                        motorDeVoz.speak(
                            estado.texto,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            ID_REPRODUCCION
                        )
                        viewModel.registrarReproduccion()
                    },
                    enabled = motorListo && estado.texto.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reproducir")
                }
                OutlinedButton(
                    onClick = {
                        motorDeVoz.stop()
                        viewModel.limpiar()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Limpiar")
                }
            }

            when (estadoMotorDeVoz) {
                EstadoMotorDeVoz.PREPARANDO -> Text(
                    text = "Preparando el motor de voz del dispositivo…",
                    style = MaterialTheme.typography.bodySmall
                )

                EstadoMotorDeVoz.NO_DISPONIBLE -> Text(
                    text = "Este dispositivo no tiene un motor de síntesis de voz configurado. " +
                        "Actívalo en Ajustes › Accesibilidad › Salida de texto a voz y vuelve a " +
                        "entrar a esta pantalla.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                EstadoMotorDeVoz.LISTO -> if (!vozEnEspanolDisponible) {
                    Text(
                        text = "El dispositivo no tiene instalada la voz en español; " +
                            "se usará la voz predeterminada del sistema.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            HorizontalDivider()

            ExposedDropdownMenuBox(
                expanded = menuCategoriasAbierto,
                onExpandedChange = { menuCategoriasAbierto = !menuCategoriasAbierto }
            ) {
                OutlinedTextField(
                    value = estado.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría de frases") },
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
                    estado.categorias.forEach { categoria ->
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

            estado.frasesVisibles.chunked(2).forEach { fila ->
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

            if (estado.historial.isNotEmpty()) {
                HorizontalDivider()
                Text("Lo que dijiste antes", fontWeight = FontWeight.SemiBold)
                estado.historial.take(10).forEach { mensaje ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = mensaje.texto,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

private const val ID_REPRODUCCION = "sumativa-hablar"

/** Disponibilidad del motor de sintesis de voz del dispositivo. */
private enum class EstadoMotorDeVoz { PREPARANDO, LISTO, NO_DISPONIBLE }
