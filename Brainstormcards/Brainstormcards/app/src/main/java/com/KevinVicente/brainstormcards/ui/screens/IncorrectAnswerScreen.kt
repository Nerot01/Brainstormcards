package com.KevinVicente.brainstormcards.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.util.Constants

private val CardContainerColor = Color(0xFFEFEFEF)
private val NextButtonColor = Color(0xFFC4E0F9)

@Composable
fun IncorrectAnswerScreen(
    correctAnswer: String,
    currentScore: Int,
    totalQuestions: Int,
    currentQuestionIndex: Int,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val failures = (currentQuestionIndex + 1) - currentScore

    // Efecto para reproducir el sonido de respuesta incorrecta
    LaunchedEffect(Unit) {
        val playSound = DataManager.leerConfiguracionBooleana(Constants.KEY_SOUND_ON, true)
        if (playSound) {
            val mediaPlayer = MediaPlayer.create(context, R.raw.incorrect_answer)
            mediaPlayer.setOnCompletionListener { mp -> mp.release() }
            mediaPlayer.start()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.juego),
            contentDescription = "Fondo de Juego",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .align(Alignment.Center)
                .padding(vertical = 24.dp),
            colors = CardDefaults.cardColors(containerColor = CardContainerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Cancel, contentDescription = "Incorrecto", tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "¡Incorrecto!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "La respuesta correcta era:",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = correctAnswer,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- Estadísticas ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = "Estadísticas", tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Pregunta: ${currentQuestionIndex + 1}/$totalQuestions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text("Aciertos: $currentScore", style = MaterialTheme.typography.titleMedium, color = Color(0xFF4CAF50))
                Text("Fallos: $failures", style = MaterialTheme.typography.titleMedium, color = Color.Red)

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(0.9f).height(55.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NextButtonColor)
                ) {
                    val buttonText = if (currentQuestionIndex < totalQuestions - 1) "SIGUIENTE" else "VER RESULTADOS"
                    Text(buttonText, color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
