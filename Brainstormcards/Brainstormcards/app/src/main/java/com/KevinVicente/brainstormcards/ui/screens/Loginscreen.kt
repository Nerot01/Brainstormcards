package com.KevinVicente.brainstormcards.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.data.DataManager
import android.view.SoundEffectConstants
import com.KevinVicente.brainstormcards.ui.screens.rememberSoundPlayer // Importar helper de sonido

private val TextColor = Color.Black
private val TextFieldContainerColor = Color(0xFFEFEFEF)
private val ButtonColor = Color(0xFFC4E0F9)

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    val isButtonEnabled = username.isNotBlank()
    val playSound = rememberSoundPlayer()

    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Fondo PNG expandido
        Image(
            painter = painterResource(id = R.drawable.login), // 💡 Asumo 'login' es el nombre del PNG
            contentDescription = "Fondo de Login",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Botón de Configuración (Bajado un poco más)
        IconButton(
            onClick = {
                playSound(SoundEffectConstants.CLICK)
                onNavigateToSettings()
            },
            // 💡 CRÍTICO: Bajar el padding superior
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 16.dp)
        ) {
            Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = TextColor, modifier = Modifier.size(35.dp))
        }

        // 3. Controles Centrales
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .align(Alignment.TopCenter)
                .padding(top = 280.dp), // Posicionamiento vertical bajo el logo
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            // Texto: ¡Bienvenido a Brainstorm Cards! (Centrado)
            Text(
                text = "¡Bienvenido a Brainstorm Cards!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            // Texto: Ingrese su nombre para continuar: (Centrado arriba del TextField)
            Text(
                text = "Ingrese su nombre para continuar:",
                style = MaterialTheme.typography.bodyLarge,
                color = TextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Campo de Texto (Letras Negras)
            TextField(
                value = username,
                onValueChange = { username = it },
                placeholder = { Text("Nombre de Usuario", color = Color.Gray) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                textStyle = TextStyle(color = TextColor, fontSize = 16.sp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = TextFieldContainerColor,
                    unfocusedContainerColor = TextFieldContainerColor,
                    disabledContainerColor = TextFieldContainerColor,
                    cursorColor = TextColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Botón INICIAR JUEGO
            Button(
                onClick = {
                    playSound(SoundEffectConstants.CLICK)
                    DataManager.guardarUsuarioActual(username)
                    onLoginSuccess(username)
                },
                enabled = isButtonEnabled,
                modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonColor)
            ) {
                Text("INICIAR JUEGO", color = TextColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}