package com.KevinVicente.brainstormcards.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.model.Question

// Colores
private val ConfirmButtonColor = Color(0xFFC4E0F9)
private val CardContainerColor = Color(0xFFEFEFEF)
private val CorrectColor = Color(0xFF4CAF50) // Verde
private val IncorrectColor = Color(0xFFF44336) // Rojo
private val UnselectedColor = Color(0xFFEFEFEF) // Gris claro
private val TextColor = Color.Black
private val HighlightColor = Color(0xFF007AFF) // Azul para resaltar

@Composable
private fun InfoChip(text: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.7f), shape = MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextColor, modifier = Modifier.size(16.dp))
        Text(text = text, color = TextColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

@Composable
fun GameScreen(
    preguntas: List<Question>, // Lista completa de preguntas para la categoría/dificultad
    categoria: String,
    dificultad: String,
    onGameEnd: (Int) -> Unit,
    onCorrectAnswer: (datoCurioso: String, currentScore: Int, totalQuestions: Int, questionIndex: Int) -> Unit,
    onIncorrectAnswer: (correctAnswer: String, currentScore: Int, totalQuestions: Int, questionIndex: Int) -> Unit,
    onSettings: () -> Unit
) {
    // FIX: Se crea una lista de juego estable con 10 preguntas aleatorias una sola vez.
    val gameQuestions = rememberSaveable(preguntas) {
        preguntas.shuffled().take(10)
    }

    val totalPreguntas = gameQuestions.size

    var currentQuestionIndex by rememberSaveable { mutableStateOf(0) } // Índice de la pregunta actual (de 0 a 9)
    var score by rememberSaveable { mutableStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<String?>(null) }
    var isConfirmed by rememberSaveable { mutableStateOf(false) }
    var isReturning by rememberSaveable { mutableStateOf(false) }

    val playSound = rememberSoundPlayer()

    if (gameQuestions.isEmpty() || currentQuestionIndex >= totalPreguntas) {
        LaunchedEffect(Unit) { onGameEnd(score) }
        return
    }

    val currentQuestion = gameQuestions[currentQuestionIndex]
    val shuffledOptions = remember(currentQuestionIndex) { currentQuestion.opciones.shuffled() }

    val advanceQuestion: () -> Unit = {
        if (currentQuestionIndex < totalPreguntas - 1) {
            currentQuestionIndex++
            selectedOption = null
            isConfirmed = false
        } else {
            onGameEnd(score)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && isReturning) {
                advanceQuestion()
                isReturning = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val handleConfirmation: () -> Unit = handleConfirmation@{
        if (selectedOption == null || isConfirmed) {
            return@handleConfirmation
        }
        isConfirmed = true
        isReturning = true
        playSound(SoundEffectConstants.CLICK)

        if (selectedOption == currentQuestion.respuestaCorrecta) {
            score++
            onCorrectAnswer(
                currentQuestion.datoCurioso,
                score,
                totalPreguntas,
                currentQuestionIndex
            )
        } else {
            onIncorrectAnswer(
                currentQuestion.respuestaCorrecta,
                score,
                totalPreguntas,
                currentQuestionIndex
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.juego),
            contentDescription = "Fondo de Juego",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Row(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoChip(text = "Categoría: $categoria", icon = Icons.Default.Folder)
            InfoChip(text = "Dificultad: $dificultad", icon = Icons.Default.Adjust)
        }

        Card(
            modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.Center).padding(vertical = 24.dp),
            colors = CardDefaults.cardColors(containerColor = CardContainerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pregunta ${currentQuestionIndex + 1} de $totalPreguntas", style = MaterialTheme.typography.bodyLarge)
                    Text("Aciertos: $score/$totalPreguntas", style = MaterialTheme.typography.bodyLarge)
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray.copy(alpha = 0.5f), thickness = 1.dp)

                Text(
                    text = currentQuestion.pregunta,
                    modifier = Modifier.fillMaxWidth().height(84.dp).verticalScroll(rememberScrollState()),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    shuffledOptions.forEachIndexed { index, option ->
                        val prefix = "${'A' + index}) "
                        val isSelected = selectedOption == option
                        val border = if (isSelected) BorderStroke(2.dp, HighlightColor) else null
                        val color = if (isSelected) UnselectedColor.copy(alpha = 0.8f) else UnselectedColor

                        Button(
                            onClick = { if (!isConfirmed) { playSound(SoundEffectConstants.CLICK); selectedOption = option } },
                            enabled = !isConfirmed,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            border = border,
                            colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = color),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(prefix, color = TextColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(option, color = TextColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { handleConfirmation() },
                    enabled = selectedOption != null && !isConfirmed,
                    modifier = Modifier.fillMaxWidth(0.8f).height(45.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ConfirmButtonColor)
                ) {
                    Text("CONFIRMAR", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}
