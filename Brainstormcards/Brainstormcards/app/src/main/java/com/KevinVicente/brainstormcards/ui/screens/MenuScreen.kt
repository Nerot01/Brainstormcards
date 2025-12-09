package com.KevinVicente.brainstormcards.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle // Usamos Shuffle para Dificultad
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.util.Constants

// Colores basados en el PNG
private val TextColor = Color.Black
private val LightBlueButton = Color(0xFFC4E0F9)
private val ExitButtonColor = Color(0xFFEFEFEF)
private val DisplayBackgroundColor = Color.White.copy(alpha = 0.8f)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    onStartGame: (String, String) -> Unit,
    onViewGlobalStats: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit,
    onViewUserStats: () -> Unit // Mantener por consistencia en MainActivity
) {
    var selectedCategory by remember { mutableStateOf(Constants.CATEGORIAS.first()) }
    var selectedDifficulty by remember { mutableStateOf(Constants.DIFICULTADES.first()) }
    val currentUser = DataManager.obtenerUsuarioActual() ?: "Invitado"

    val playSound = rememberSoundPlayer()

    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Fondo PNG: menu (Ahora solo degradado/logo)
        Image(
            painter = painterResource(id = R.drawable.login),
            contentDescription = "Fondo del Menú",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Iconos Superiores (Ajuste de Posición)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 16.dp), // 💡 BAJADO: Aumentamos el padding superior
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { playSound(SoundEffectConstants.CLICK); onSettings() }) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = TextColor, modifier = Modifier.size(35.dp))
            }
            IconButton(onClick = { playSound(SoundEffectConstants.CLICK); onViewGlobalStats() }) {
                Icon(Icons.Default.BarChart, contentDescription = "Estadísticas Globales", tint = TextColor, modifier = Modifier.size(35.dp))
            }
        }

        // 3. Controles Centrales (Alineados al Centro de la Pantalla)
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .align(Alignment.Center)
                .padding(top = 70.dp), // BAJAMOS todo el bloque para darle más aire.
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp) // Espacio general
        ) {

            // --- Fila 1: Bienvenida y Usuario ---
            FieldRow(label = "Bienvenido:", icon = Icons.Default.Person) {
                // Campo de texto NO editable para el nombre de usuario
                TextFieldDisplay(text = currentUser)
            }

            // --- Fila 2: Categoría ---
            SelectorRow(
                label = "Categoría:",
                options = Constants.CATEGORIAS,
                value = selectedCategory,
                onValueChange = { selectedCategory = it; playSound(SoundEffectConstants.CLICK) }
            )

            // --- Fila 3: Dificultad ---
            SelectorRow(
                label = "Dificultad:",
                options = Constants.DIFICULTADES,
                value = selectedDifficulty,
                onValueChange = { selectedDifficulty = it; playSound(SoundEffectConstants.CLICK) }
            )

            Spacer(modifier = Modifier.height(30.dp)) // Espacio antes de los botones de acción

            // 4. Botones de Acción (Movidos ligeramente arriba)
            Button(
                onClick = { playSound(SoundEffectConstants.CLICK); onStartGame(selectedCategory, selectedDifficulty) },
                modifier = Modifier.fillMaxWidth(0.7f).height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LightBlueButton)
            ) {
                Text("JUGAR", color = TextColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }

            Button(
                onClick = { playSound(SoundEffectConstants.CLICK); onLogout() },
                modifier = Modifier.fillMaxWidth(0.7f).height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ExitButtonColor)
            ) {
                Text("SALIR", color = TextColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ----------------------------------------------------
// COMPONENTES HELPER (Generan las filas alineadas)
// ----------------------------------------------------

/** Fila que alinea Icono, Etiqueta y el Campo de Selección/Display */
@Composable
fun FieldRow(label: String, icon: ImageVector, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start // Ajustamos a Start
    ) {
        // Columna para el Ícono y la Etiqueta (20% del espacio)
        Row(
            modifier = Modifier.width(130.dp), // Ancho fijo para alinear las etiquetas
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = TextColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = TextColor, fontWeight = FontWeight.SemiBold)
        }

        // Contenido (ocupa el resto del espacio)
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
            content()
        }
    }
}

// Componente para campos NO editables (Bienvenido)
@Composable
fun TextFieldDisplay(text: String) {
    Card(
        modifier = Modifier.width(180.dp).height(56.dp), // 💡 AUMENTADO A 56dp
        colors = CardDefaults.cardColors(containerColor = DisplayBackgroundColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), // Aumentamos padding para centrar
            contentAlignment = Alignment.CenterStart
        ) {
            Text(text, color = TextColor, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// Componente para la Fila Selectora (Categoría/Dificultad)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorRow(
    label: String,
    options: List<String>,
    value: String,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    FieldRow(label = label, icon = if (label.contains("Categoría")) Icons.Default.Folder else Icons.Default.Shuffle) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.width(180.dp) // Ancho fijo para que se alinee con el TextFieldDisplay
        ) {
            OutlinedTextField(
                readOnly = true,
                value = value,
                onValueChange = { },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().height(56.dp).fillMaxWidth(), // 💡 AUMENTADO A 56dp
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DisplayBackgroundColor,
                    unfocusedContainerColor = DisplayBackgroundColor,
                    disabledTrailingIconColor = TextColor,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}