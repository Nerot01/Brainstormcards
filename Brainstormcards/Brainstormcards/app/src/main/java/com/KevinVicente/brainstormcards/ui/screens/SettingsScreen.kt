package com.KevinVicente.brainstormcards.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.util.Constants

// Colores
private val BackgroundCardColor = Color(0xFFEFEFEF)
private val TitleButtonColor = Color(0xFFC4E0F9)
private val ButtonColor = Color(0xFFC4E0F9)
private val DangerColor = Color(0xFFD32F2F)

// Componente Helper para las Opciones de Configuración
@Composable
fun OptionItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val playSound = rememberSoundPlayer()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
        Switch(
            checked = checked,
            onCheckedChange = {
                playSound(SoundEffectConstants.CLICK)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFC4E0F9),
                uncheckedThumbColor = Color.White,
                checkedTrackColor = Color.Blue.copy(alpha = 0.5f)
            )
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {

    var isSoundOn by remember {
        mutableStateOf(DataManager.leerConfiguracionBooleana(Constants.KEY_SOUND_ON, true))
    }

    var showConfirmDialog by remember { mutableStateOf(false) }

    val playSound = rememberSoundPlayer()

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.juego),
            contentDescription = "Fondo de Configuración",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Título "CONFIGURACIÓN"
        Button(
            onClick = { /* No hay acción */ },
            enabled = false,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 150.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TitleButtonColor, disabledContainerColor = TitleButtonColor),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CONFIGURACIÓN", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { /* Vacío */ },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = {
                            playSound(SoundEffectConstants.CLICK)
                            onBack()
                        }, modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.Black)
                        }
                    }
                )
            }
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    colors = CardDefaults.cardColors(containerColor = BackgroundCardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {

                        OptionItem(label = "Activar Sonido", checked = isSoundOn, onCheckedChange = { isSoundOn = it })

                        Text("Reiniciar progreso",
                            modifier = Modifier.clickable {
                                playSound(SoundEffectConstants.CLICK)
                                showConfirmDialog = true
                            },
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = {
                                    playSound(SoundEffectConstants.CLICK)
                                    DataManager.guardarConfiguracion(isSoundOn)
                                    onBack()
                                },
                                modifier = Modifier.weight(1f).height(45.dp).padding(end = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ButtonColor)
                            ) { Text("GUARDAR", color = Color.Black, fontWeight = FontWeight.Bold) }

                            Button(
                                onClick = {
                                    playSound(SoundEffectConstants.CLICK)
                                    onBack()
                                },
                                modifier = Modifier.weight(1f).height(45.dp).padding(start = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ButtonColor)
                            ) { Text("VOLVER", color = Color.Black, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = "Advertencia", tint = DangerColor) },
                title = { Text("¿Reiniciar Progreso?") },
                text = { Text("Esto eliminará todo el historial de partidas guardadas.") },
                confirmButton = {
                    Button(
                        onClick = {
                            DataManager.limpiarHistorialDePartidas()
                            showConfirmDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerColor)
                    ) { Text("REINICIAR", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) { Text("Cancelar") }
                }
            )
        }
    }
}