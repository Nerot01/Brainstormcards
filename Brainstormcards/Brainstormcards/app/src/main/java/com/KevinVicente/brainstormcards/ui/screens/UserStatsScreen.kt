package com.KevinVicente.brainstormcards.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

// Colores
private val CardContainerColor = Color(0xFFEFEFEF)
private val ButtonColor = Color(0xFFC4E0F9)
private val TitleButtonColor = Color(0xFFC4E0F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserStatsScreen(
    onNavigateToMenu: () -> Unit,
    onViewTotalStats: () -> Unit,
    onSettings: () -> Unit,
    onResetGame: () -> Unit // Usado para volver al menú y "reiniciar"
) {

    val lastGameRecord = remember {
        val currentUser = DataManager.obtenerUsuarioActual()
        DataManager.obtenerTodasLasPartidas().lastOrNull { it.nombre == currentUser }
    }

    val category = lastGameRecord?.categoria ?: "N/A"
    val dificultad = lastGameRecord?.dificultad ?: "N/A"
    val aciertos = lastGameRecord?.puntaje ?: 0
    val total = lastGameRecord?.totalPreguntas ?: 10
    val fallos = total - aciertos

    val playSound = rememberSoundPlayer()

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.juego),
            contentDescription = "Fondo de Estadísticas",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { playSound(SoundEffectConstants.CLICK); onSettings() }) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = Color.Black, modifier = Modifier.size(35.dp))
            }
        }

        // Columna principal para centrar el título y la tarjeta
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título con estilo de botón
            Button(
                onClick = { /* No-op */ },
                enabled = false,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TitleButtonColor,
                    disabledContainerColor = TitleButtonColor
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Estadistica de la Partida",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Tarjeta de estadísticas
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f),
                colors = CardDefaults.cardColors(containerColor = CardContainerColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Contenido de la tarjeta
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Categoría: $category", style = MaterialTheme.typography.titleMedium)
                        Text("Dificultad: $dificultad", style = MaterialTheme.typography.titleMedium)
                        Text("Aciertos: $aciertos de $total", style = MaterialTheme.typography.titleMedium, color = Color(0xFF4CAF50))
                        Text("Fallos: $fallos", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botones de acción
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { playSound(SoundEffectConstants.CLICK); onNavigateToMenu() },
                            modifier = Modifier.fillMaxWidth(0.8f).height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ButtonColor)
                        ) {
                            Text("VOLVER", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        
                        TextButton(
                            onClick = { playSound(SoundEffectConstants.CLICK); onViewTotalStats() }
                        ) {
                            Text("VER PROGRESO TOTAL", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
