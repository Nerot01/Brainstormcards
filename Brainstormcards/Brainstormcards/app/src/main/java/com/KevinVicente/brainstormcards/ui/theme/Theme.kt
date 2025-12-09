package com.KevinVicente.brainstormcards.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Definición de tu paleta de colores personalizada
val PinkPrimary = Color(0xFFFF99CC)
val YellowAccent = Color(0xFFFFCC33)
val LightBlueButton = Color(0xFFC4E0F9)

// Esquema de Color Único (Light Mode Forzado)
private val LightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    secondary = YellowAccent,
    tertiary = LightBlueButton,
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
)

@Composable
fun BrainstromCardsTheme(
    content: @Composable () -> Unit
) {
    // Forzamos el esquema de color claro
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}